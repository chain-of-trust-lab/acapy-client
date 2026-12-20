package com.github.chainoftrustlab.acapy.dto;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.MissingNode;

import static com.github.chainoftrustlab.acapy.support.Json.orEmpty;

/// A present-proof v2 exchange record, with a DIF presentation request and presentation.
///
/// @param verified "true" once ACA-Py verified the presentation, "false" if it did not, "" before
public record PresExRecord(
        String presExId,
        String state,
        String errorMsg,
        String verified,
        String createdAt,
        JsonNode byFormat
) implements Recorded {
    public PresExRecord {
        presExId = orEmpty(presExId);
        state = orEmpty(state);
        verified = orEmpty(verified);
        createdAt = orEmpty(createdAt);
        byFormat = byFormat == null ? MissingNode.getInstance() : byFormat;
    }

    public String rejection() {
        return errorMsg == null ? "no reason given" : errorMsg;
    }

    public JsonNode request() {
        return byFormat.path("pres_request").path("dif");
    }

    public JsonNode presentation() {
        return byFormat.path("pres").path("dif");
    }
}
