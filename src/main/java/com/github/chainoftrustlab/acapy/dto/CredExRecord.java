package com.github.chainoftrustlab.acapy.dto;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.MissingNode;

import static com.github.chainoftrustlab.acapy.support.Json.orEmpty;

/// An issue-credential v2 exchange record. Send-offer answers with the record itself; the records endpoints wrap each
/// one in {"cred_ex_record": ...}, which {@link Wrapped} reads.
public record CredExRecord(
        String credExId,
        String threadId,
        String state,
        String errorMsg,
        String createdAt,
        JsonNode byFormat
) implements Recorded {
    public static final CredExRecord NONE = new CredExRecord(null, null, null, null, null, null);

    public CredExRecord {
        credExId = orEmpty(credExId);
        threadId = orEmpty(threadId);
        state = orEmpty(state);
        createdAt = orEmpty(createdAt);
        byFormat = byFormat == null ? MissingNode.getInstance() : byFormat;
    }

    public String rejection() {
        return errorMsg == null ? "no reason given" : errorMsg;
    }

    public boolean offers(String format) {
        return byFormat.path("cred_offer").has(format);
    }

    public JsonNode issued() {
        return byFormat.path("cred_issue").path("ld_proof");
    }

    public record Wrapped(CredExRecord credExRecord) {
        public Wrapped {
            credExRecord = credExRecord == null ? NONE : credExRecord;
        }
    }
}
