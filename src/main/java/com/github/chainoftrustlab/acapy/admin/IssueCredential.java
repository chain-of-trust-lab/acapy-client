package com.github.chainoftrustlab.acapy.admin;

import com.fasterxml.jackson.databind.node.ObjectNode;
import com.github.chainoftrustlab.acapy.dto.CredExRecord;
import com.github.chainoftrustlab.acapy.http.Query;
import com.github.chainoftrustlab.acapy.http.RestClient;
import com.github.chainoftrustlab.acapy.support.Json;
import java.util.List;

import static com.github.chainoftrustlab.acapy.support.Json.obj;

public final class IssueCredential {
    private final RestClient rest;

    IssueCredential(RestClient rest) {
        this.rest = rest;
    }

    public CredExRecord sendOffer(ObjectNode offer) {
        var response = rest.post("/issue-credential-2.0/send-offer", offer);
        return Json.MAPPER.convertValue(response, CredExRecord.class);
    }

    public List<CredExRecord> records(String connectionId, String role, String threadId) {
        var query = Query.of(
                "connection_id", connectionId,
                "role", role,
                "thread_id", threadId
        );
        var response = rest.get("/issue-credential-2.0/records%s".formatted(query));
        return Json.list(response.path("results"), CredExRecord.Wrapped.class)
                .stream()
                .map(CredExRecord.Wrapped::credExRecord)
                .toList();
    }

    public CredExRecord record(String credExId) {
        var response = rest.get("/issue-credential-2.0/records/%s".formatted(credExId));
        return Json.MAPPER
                .convertValue(response, CredExRecord.Wrapped.class)
                .credExRecord();
    }

    public void sendRequest(String credExId) {
        rest.post("/issue-credential-2.0/records/%s/send-request".formatted(credExId), obj());
    }

    public void store(String credExId) {
        rest.post("/issue-credential-2.0/records/%s/store".formatted(credExId), obj());
    }
}
