package com.github.chainoftrustlab.acapy.admin;

import com.github.chainoftrustlab.acapy.http.RestClient;
import java.time.Duration;
import java.util.Map;

/// The admin API of one ACA-Py agent at http://<name>.<domain>, with one group per path prefix.
public final class AgentAdmin {
    private static final String API_KEY = "X-API-Key";
    private static final Duration TIMEOUT = Duration.ofSeconds(60);

    private final RestClient rest;
    private final Server server;
    private final Wallet wallet;
    private final Ledger ledger;
    private final Schemas schemas;
    private final CredentialDefinitions credentialDefinitions;
    private final Connections connections;
    private final DidExchange didExchange;
    private final IssueCredential issueCredential;
    private final PresentProof presentProof;
    private final Credentials credentials;

    public AgentAdmin(String name, String domain, String apiKey) {
        var baseUrl = "http://%s.%s".formatted(name, domain);
        this.rest = new RestClient(name, baseUrl, Map.of(API_KEY, apiKey), TIMEOUT);
        this.server = new Server(rest);
        this.wallet = new Wallet(rest);
        this.ledger = new Ledger(rest);
        this.schemas = new Schemas(rest);
        this.credentialDefinitions = new CredentialDefinitions(rest);
        this.connections = new Connections(rest);
        this.didExchange = new DidExchange(rest);
        this.issueCredential = new IssueCredential(rest);
        this.presentProof = new PresentProof(rest);
        this.credentials = new Credentials(rest);
    }

    public String name() {
        return rest.name();
    }

    public String host() {
        return rest.host();
    }

    public Server server() {
        return server;
    }

    public Wallet wallet() {
        return wallet;
    }

    public Ledger ledger() {
        return ledger;
    }

    public Schemas schemas() {
        return schemas;
    }

    public CredentialDefinitions credentialDefinitions() {
        return credentialDefinitions;
    }

    public Connections connections() {
        return connections;
    }

    public DidExchange didExchange() {
        return didExchange;
    }

    public IssueCredential issueCredential() {
        return issueCredential;
    }

    public PresentProof presentProof() {
        return presentProof;
    }

    public Credentials credentials() {
        return credentials;
    }

    @Override
    public String toString() {
        return rest.toString();
    }
}
