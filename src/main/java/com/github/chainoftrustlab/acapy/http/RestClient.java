package com.github.chainoftrustlab.acapy.http;

import com.fasterxml.jackson.databind.JsonNode;
import com.github.chainoftrustlab.acapy.AcaPyFail;
import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.time.Duration;
import java.util.Map;

public final class RestClient {
    private static final String CONTENT_TYPE = "Content-Type";
    private static final String ACCEPT = "Accept";
    private static final String APPLICATION_JSON = "application/json";
    /// a call with a body can take long: creating a credential definition takes about a minute
    private static final Duration BODY_TIMEOUT = Duration.ofSeconds(180);

    private final String name;
    private final URI baseUrl;
    private final Map<String, String> headers;
    private final Duration timeout;

    public RestClient(String name, String baseUrl, Map<String, String> headers, Duration timeout) {
        this.name = name;
        this.baseUrl = URI.create(baseUrl);
        this.headers = Map.copyOf(headers);
        this.timeout = timeout;
    }

    public String name() {
        return name;
    }

    public String baseUrl() {
        return baseUrl.toString();
    }

    /// the host of the base URL with its port, if it has one
    public String host() {
        return baseUrl.getAuthority();
    }

    public Response tryGet(String path) {
        return call("GET", path, null);
    }

    public JsonNode get(String path) {
        return expect("GET", path, null).json();
    }

    public JsonNode post(String path, JsonNode body) {
        return expect("POST", path, body).json();
    }

    public JsonNode delete(String path) {
        return expect("DELETE", path, null).json();
    }

    public byte[] getBytes(String path, String accept) {
        var request = request("GET", path, null);
        request.setHeader(ACCEPT, accept);
        var response = check("GET", path, Response.send(request.build()));

        return response.bytes();
    }

    /// the answer whatever its status, for callers that read the body of a failed call
    public Response call(String method, String path, JsonNode body) {
        return Response.send(request(method, path, body).build());
    }

    private Response expect(String method, String path, JsonNode body) {
        return check(method, path, call(method, path, body));
    }

    private Response check(String method, String path, Response response) {
        var call = "%s %s".formatted(method, path.split("\\?", 2)[0]);

        if (!response.reached()) throw AcaPyFail.ofUnreachable(name, call, response.text());

        if (!response.ok()) throw AcaPyFail.ofCallFailed(name, call, response.status(), response.text());

        return response;
    }

    private HttpRequest.Builder request(String method, String path, JsonNode body) {
        var request = HttpRequest
                .newBuilder(URI.create("%s%s".formatted(baseUrl, path)))
                .timeout(body == null ? timeout : BODY_TIMEOUT);
        headers.forEach(request::header);

        if (body == null) {
            request.method(method, BodyPublishers.noBody());
        } else {
            request.header(CONTENT_TYPE, APPLICATION_JSON)
                    .method(method, BodyPublishers.ofString(body.toString()));
        }

        return request;
    }

    @Override
    public String toString() {
        return baseUrl.toString();
    }
}
