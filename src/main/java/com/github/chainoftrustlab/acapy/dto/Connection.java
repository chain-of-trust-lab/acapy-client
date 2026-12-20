package com.github.chainoftrustlab.acapy.dto;

import com.github.chainoftrustlab.acapy.Did;
import java.util.Set;

import static com.github.chainoftrustlab.acapy.support.Json.orEmpty;

/// A DID exchange connection record (GET /connections). Both sides know the other's DID in their_did. ACA-Py fills in
/// their_public_did only on the side that requested the connection.
public record Connection(
        String connectionId,
        String state,
        String theirDid,
        String theirPublicDid,
        String createdAt
) implements Recorded {
    public Connection {
        connectionId = orEmpty(connectionId);
        state = orEmpty(state);
        theirDid = orEmpty(theirDid);
        theirPublicDid = orEmpty(theirPublicDid);
        createdAt = orEmpty(createdAt);
    }

    /// the requester sees "completed", the responder "active"
    public boolean active() {
        return state.equals("active") || state.equals("completed");
    }

    public boolean usable() {
        return !Set.of("abandoned", "error").contains(state);
    }

    public boolean isWith(Did did) {
        return did.matches(theirDid);
    }
}
