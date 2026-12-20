package com.github.chainoftrustlab.acapy.admin;

import com.github.chainoftrustlab.acapy.dto.Connection;
import com.github.chainoftrustlab.acapy.http.Query;
import com.github.chainoftrustlab.acapy.http.RestClient;
import com.github.chainoftrustlab.acapy.support.Json;
import java.util.List;

public final class Connections {
    private final RestClient rest;

    Connections(RestClient rest) {
        this.rest = rest;
    }

    public List<Connection> get() {
        return get(Query.of());
    }

    public List<Connection> withTheirPublicDid(String theirPublicDid) {
        return get(Query.of("their_public_did", theirPublicDid));
    }

    public List<Connection> withAlias(String alias) {
        return get(Query.of("alias", alias));
    }

    public void delete(String connectionId) {
        rest.delete("/connections/%s".formatted(connectionId));
    }

    private List<Connection> get(String query) {
        var response = rest.get("/connections%s".formatted(query));
        return Json.list(response.path("results"), Connection.class);
    }
}
