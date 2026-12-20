package com.github.chainoftrustlab.acapy.admin;

import com.fasterxml.jackson.databind.JsonNode;
import com.github.chainoftrustlab.acapy.AcaPyFail;
import com.github.chainoftrustlab.acapy.http.Query;
import com.github.chainoftrustlab.acapy.http.RestClient;
import java.util.List;
import java.util.Optional;

import static com.github.chainoftrustlab.acapy.support.Json.firstText;
import static com.github.chainoftrustlab.acapy.support.Json.hasValue;
import static com.github.chainoftrustlab.acapy.support.Json.obj;
import static com.github.chainoftrustlab.acapy.support.Json.texts;

public final class CredentialDefinitions {
    private static final String NOT_ON_LEDGER = "but not on ledger";
    private static final String NOT_IN_WALLET = "but not in wallet";

    private final RestClient rest;

    CredentialDefinitions(RestClient rest) {
        this.rest = rest;
    }

    public String post(String schemaId, String tag, boolean supportRevocation) {
        var body = obj(
                "schema_id", schemaId,
                "tag", tag,
                "support_revocation", supportRevocation
        );
        var sent = rest.call("POST", "/credential-definitions", body);

        if (!sent.ok()) {
            if (sent.text().contains(NOT_ON_LEDGER)) throw AcaPyFail.ofCredDefFromPreviousLedger(rest.name());
            if (sent.text().contains(NOT_IN_WALLET)) throw AcaPyFail.ofCredDefKeyNotInWallet(rest.name());
            throw AcaPyFail.ofCredDefFailed(sent.status(), sent.text());
        }

        var credDefId = firstText(sent.json(), "/credential_definition_id", "/sent/credential_definition_id");
        if (credDefId.isEmpty()) throw AcaPyFail.ofNoCredDefId(sent.text());
        return credDefId;
    }

    public List<String> created(String schemaId, String issuerDid) {
        var query = Query.of("schema_id", schemaId, "issuer_did", issuerDid);
        var response = rest.get("/credential-definitions/created%s".formatted(query));
        return texts(response.path("credential_definition_ids"));
    }

    public Optional<JsonNode> get(String credDefId) {
        var response = rest.tryGet("/credential-definitions/%s".formatted(credDefId));

        if (!response.ok()) return Optional.empty();

        var credDef = response.json().path("credential_definition");
        return hasValue(credDef) ? Optional.of(credDef) : Optional.empty();
    }
}
