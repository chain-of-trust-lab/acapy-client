package com.github.chainoftrustlab.acapy.dto;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.MissingNode;
import com.github.chainoftrustlab.acapy.support.Json;

import static com.github.chainoftrustlab.acapy.support.Json.orEmpty;

/// A W3C credential record in a holder's wallet (POST /credentials/w3c). The credential itself stays JSON: JSON-LD
/// allows one item or a list in many places, and the checks read it as it is.
public record W3cRecord(
        String recordId,
        JsonNode credValue
) {
    public W3cRecord {
        recordId = orEmpty(recordId);
        credValue = credValue == null ? MissingNode.getInstance() : credValue;
    }

    public String issuerId() {
        return Json.idOf(credValue.path("issuer"));
    }

    public JsonNode subject() {
        return credValue.path("credentialSubject");
    }
}
