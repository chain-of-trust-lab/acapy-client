package com.github.chainoftrustlab.acapy.testing;

import com.github.chainoftrustlab.acapy.Did;
import com.github.chainoftrustlab.acapy.admin.AgentAdmin;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

/// A scripted HTTP server for the agents and other APIs of a test. Every host <name>.test:<port> reaches it, so the test
/// resources need a hosts file that maps each name to 127.0.0.1, read through the jdk.net.hosts.file system property.
/// Each call is told apart by the host's first label, which is the agent's name.
public final class StubAcaPy implements AutoCloseable {
    private static final String API_KEY = "x-api-key";
    private static final String CONTENT_TYPE = "content-type";

    public record Call(
            String agent,
            String method,
            String path,
            Map<String, String> query,
            Map<String, String> headers,
            String body
    ) {
        public String apiKey() {
            return headers.get(API_KEY);
        }

        public String contentType() {
            return headers.get(CONTENT_TYPE);
        }

        /// a header by its name in lower case
        public String header(String name) {
            return headers.get(name);
        }
    }

    public record Reply(int status, byte[] body) {
        public static Reply ok(String json) {
            return status(200, json);
        }

        public static Reply status(int status, String json) {
            return new Reply(status, json.getBytes(StandardCharsets.UTF_8));
        }

        public static Reply bytes(byte[] body) {
            return new Reply(200, body);
        }
    }

    private final HttpServer server;
    private final Map<String, Function<Call, Reply>> scripts = new ConcurrentHashMap<>();
    private final List<Call> calls = new ArrayList<>();

    public StubAcaPy() {
        try {
            server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        server.createContext("/", this::handle);
        server.start();
    }

    public AgentAdmin admin(String agent) {
        return new AgentAdmin(agent, domain(), "key-%s".formatted(agent));
    }

    public String domain() {
        return "test:%d".formatted(server.getAddress().getPort());
    }

    public String host(String agent) {
        return "%s.%s".formatted(agent, domain());
    }

    public String baseUrl(String agent) {
        return "http://%s".formatted(host(agent));
    }

    /// scripts GET /connections of the agent: one active connection per DID, filtered by their_public_did when asked
    public StubAcaPy connected(String agent, Map<Did, String> connectionIdsByTheirDid) {
        return on(agent, "GET", "/connections", call -> {
            var theirDid = call.query().get("their_public_did");
            var connections = connectionIdsByTheirDid
                    .entrySet()
                    .stream()
                    .filter(e -> theirDid == null || e.getKey().matches(theirDid))
                    .map(e -> "{\"connection_id\": \"%s\", \"state\": \"active\", \"their_did\": \"%s\", \"created_at\": \"1\"}"
                            .formatted(e.getValue(), e.getKey().sov()))
                    .toList();
            return Reply.ok("{\"results\": [%s]}".formatted(String.join(",", connections)));
        });
    }

    public StubAcaPy on(String agent, String method, String path, Reply reply) {
        return on(agent, method, path, _ -> reply);
    }

    public StubAcaPy on(String agent, String method, String path, Function<Call, Reply> reply) {
        scripts.put(key(agent, method, path), reply);
        return this;
    }

    public synchronized List<Call> calls(String agent, String method, String path) {
        return calls
                .stream()
                .filter(c -> c.agent().equals(agent) && c.method().equals(method) && c.path().equals(path))
                .toList();
    }

    public Call call(String agent, String method, String path) {
        var matching = calls(agent, method, path);
        if (matching.size() != 1) throw new AssertionError("expected one %s, got %d".formatted(key(agent, method, path), matching.size()));

        return matching.getFirst();
    }

    @Override
    public void close() {
        server.stop(0);
    }

    private void handle(HttpExchange exchange) throws IOException {
        try (exchange) {
            var headers = new LinkedHashMap<String, String>();
            exchange.getRequestHeaders().forEach((name, values) -> headers.put(name.toLowerCase(), values.getFirst()));
            var call = new Call(
                    headers.get("host").split("\\.")[0],
                    exchange.getRequestMethod(),
                    exchange.getRequestURI().getPath(),
                    query(exchange.getRequestURI().getRawQuery()),
                    headers,
                    new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8)
            );
            synchronized (this) {
                calls.add(call);
            }

            var script = scripts.get(key(call.agent(), call.method(), call.path()));
            var reply = script == null ? Reply.status(404, "{}") : script.apply(call);

            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(reply.status(), reply.body().length == 0 ? -1 : reply.body().length);
            exchange.getResponseBody().write(reply.body());
        }
    }

    private static String key(String agent, String method, String path) {
        return "%s %s %s".formatted(agent, method, path);
    }

    private static Map<String, String> query(String raw) {
        var query = new LinkedHashMap<String, String>();
        if (raw == null) return query;

        for (var pair : raw.split("&")) {
            var parts = pair.split("=", 2);
            query.put(parts[0], URLDecoder.decode(parts[1], StandardCharsets.UTF_8));
        }

        return query;
    }
}
