package com.github.chainoftrustlab.acapy.http;

import com.fasterxml.jackson.databind.JsonNode;
import com.github.chainoftrustlab.acapy.AcaPyFail;
import com.github.chainoftrustlab.acapy.support.Json;
import java.io.IOException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.StandardCharsets;

public record Response(int status, byte[] bytes) {
    private static final int NO_STATUS = 0;

    /// GitHub answers a raw file with a redirect to its storage
    private static final HttpClient HTTP = HttpClient
            .newBuilder()
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();

    public static Response send(HttpRequest request) {
        try {
            var response = HTTP.send(request, BodyHandlers.ofByteArray());
            return new Response(response.statusCode(), response.body());
        } catch (IOException e) {
            return unreached(e);
        } catch (InterruptedException _) {
            Thread.currentThread().interrupt();
            throw AcaPyFail.ofInterrupted();
        }
    }

    static Response unreached(IOException e) {
        return new Response(NO_STATUS, e.toString().getBytes(StandardCharsets.UTF_8));
    }

    public boolean reached() {
        return status != NO_STATUS;
    }

    public boolean ok() {
        return status / 100 == 2;
    }

    public String text() {
        return new String(bytes, StandardCharsets.UTF_8);
    }

    public JsonNode json() {
        try {
            return Json.MAPPER.readTree(bytes);
        } catch (IOException _) {
            throw AcaPyFail.ofNotJson(text());
        }
    }
}
