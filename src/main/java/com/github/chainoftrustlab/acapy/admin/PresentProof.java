package com.github.chainoftrustlab.acapy.admin;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.github.chainoftrustlab.acapy.dto.PresExRecord;
import com.github.chainoftrustlab.acapy.http.Query;
import com.github.chainoftrustlab.acapy.http.RestClient;
import com.github.chainoftrustlab.acapy.support.Json;
import java.util.List;

import static com.github.chainoftrustlab.acapy.support.Json.obj;

public final class PresentProof {
    private final RestClient rest;

    PresentProof(RestClient rest) {
        this.rest = rest;
    }

    public PresExRecord sendRequest(ObjectNode request) {
        var response = rest.post("/present-proof-2.0/send-request", request);
        return Json.MAPPER.convertValue(response, PresExRecord.class);
    }

    public List<PresExRecord> records(String role, String connectionId, String state) {
        var query = Query.of(
                "role", role,
                "connection_id", connectionId,
                "state", state
        );
        var response = rest.get("/present-proof-2.0/records%s".formatted(query));
        return Json.list(response.path("results"), PresExRecord.class);
    }

    public PresExRecord record(String presExId) {
        var response = rest.get("/present-proof-2.0/records/%s".formatted(presExId));
        return Json.MAPPER.convertValue(response, PresExRecord.class);
    }

    public void sendPresentation(String presExId, JsonNode presentation) {
        rest.post("/present-proof-2.0/records/%s/send-presentation".formatted(presExId), presentation);
    }

    public PresExRecord verifyPresentation(String presExId) {
        var response = rest.post("/present-proof-2.0/records/%s/verify-presentation".formatted(presExId), obj());
        return Json.MAPPER.convertValue(response, PresExRecord.class);
    }

    public void delete(String presExId) {
        rest.delete("/present-proof-2.0/records/%s".formatted(presExId));
    }
}
