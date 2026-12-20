package com.github.chainoftrustlab.acapy;

/// Agents use did:sov on purpose: ACA-Py 1.6.2 does not support namespaced did:indy. Credentials, presentations and
/// connections hold the full did:sov:<id>, which {@link #sov()} gives.
public record Did(String id) {
    private static final String SOV = "did:sov:";

    public static Did of(String did) {
        return new Did(did.startsWith(SOV) ? did.substring(SOV.length()) : did);
    }

    public String sov() {
        return "%s%s".formatted(SOV, id);
    }

    public boolean matches(String did) {
        return did.equals(id) || did.equals(sov());
    }

    @Override
    public String toString() {
        return id;
    }
}
