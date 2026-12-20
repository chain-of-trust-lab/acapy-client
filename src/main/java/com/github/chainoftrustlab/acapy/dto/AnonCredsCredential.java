package com.github.chainoftrustlab.acapy.dto;

import java.util.Map;

import static com.github.chainoftrustlab.acapy.support.Json.orEmpty;

public record AnonCredsCredential(
        String referent,
        Map<String, String> attrs
) {
    public AnonCredsCredential {
        referent = orEmpty(referent);
        attrs = attrs == null ? Map.of() : attrs;
    }

    public String attr(String name) {
        return orEmpty(attrs.get(name));
    }
}
