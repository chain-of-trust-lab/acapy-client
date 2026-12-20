package com.github.chainoftrustlab.acapy.testing;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.github.chainoftrustlab.acapy.support.Json;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/// Reads the test fixtures under src/test/resources/data of the project that runs the tests.
public final class Data {
    private Data() {}

    public static <T> T read(String path, Class<T> type) {
        try {
            return Json.MAPPER.readValue(url(path), type);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static ObjectNode json(String path) {
        try {
            return (ObjectNode) Json.MAPPER.readTree(url(path));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static String text(String path) {
        try (InputStream in = url(path).openStream()) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static <T> T parse(String json, Class<T> type) {
        try {
            return Json.MAPPER.readValue(json, type);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static JsonNode parse(String json) {
        return parse(json, JsonNode.class);
    }

    private static URL url(String path) {
        var url = Thread
                .currentThread()
                .getContextClassLoader()
                .getResource("data/%s".formatted(path));
        if (url == null) throw new IllegalArgumentException("no fixture data/%s".formatted(path));

        return url;
    }
}
