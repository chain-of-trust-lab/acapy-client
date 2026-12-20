package com.github.chainoftrustlab.acapy.admin;

import com.github.chainoftrustlab.acapy.http.Query;
import com.github.chainoftrustlab.acapy.http.RestClient;

public final class DidExchange {
    private final RestClient rest;

    DidExchange(RestClient rest) {
        this.rest = rest;
    }

    public void createRequest(String theirPublicDid, String alias) {
        var query = Query.of(
                "their_public_did", theirPublicDid,
                "use_public_did", "true",
                "alias", alias
        );
        rest.post("/didexchange/create-request%s".formatted(query), null);
    }
}
