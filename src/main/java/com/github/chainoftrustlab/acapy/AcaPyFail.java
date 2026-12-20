package com.github.chainoftrustlab.acapy;

/// A failure of an HTTP call or of an ACA-Py admin API answer. {@link #kind()} lets a tool replace the message with one
/// that tells its user what to do, e.g. a credential definition from a previous ledger.
public final class AcaPyFail extends RuntimeException {
    public enum Kind {
        INTERRUPTED,
        UNREACHABLE,
        CALL_FAILED,
        NOT_JSON,
        TIMEOUT,
        NO_SCHEMA_ID,
        CRED_DEF_FROM_PREVIOUS_LEDGER,
        CRED_DEF_KEY_NOT_IN_WALLET,
        CRED_DEF_FAILED,
        NO_CRED_DEF_ID
    }

    private static final String INTERRUPTED = "interrupted";
    private static final String UNREACHABLE = "%s: %s did not reach the server: %s";
    private static final String CALL_FAILED = "%s: %s failed (%d): %s";
    private static final String NOT_JSON = "expected JSON, got: %s";
    private static final String TIMEOUT = "timed out after %ds waiting for %s";

    private static final String NO_SCHEMA_ID = "POST /schemas returned no schema_id: %s";
    private static final String CRED_DEF_FROM_PREVIOUS_LEDGER = "the %s wallet has a credential definition from a previous ledger";
    private static final String CRED_DEF_KEY_NOT_IN_WALLET =
            "the credential definition is on the ledger, but its private key is not in the %s wallet";
    private static final String CRED_DEF_FAILED = "POST /credential-definitions failed (%d): %s";
    private static final String NO_CRED_DEF_ID = "POST /credential-definitions returned no id: %s";

    private final Kind kind;

    private AcaPyFail(Kind kind, String message) {
        super(message);
        this.kind = kind;
    }

    public Kind kind() {
        return kind;
    }

    public static AcaPyFail ofInterrupted() {
        return new AcaPyFail(Kind.INTERRUPTED, INTERRUPTED);
    }

    public static AcaPyFail ofUnreachable(String api, String call, String reason) {
        return new AcaPyFail(Kind.UNREACHABLE, UNREACHABLE.formatted(api, call, reason));
    }

    public static AcaPyFail ofCallFailed(String api, String call, int status, String body) {
        return new AcaPyFail(Kind.CALL_FAILED, CALL_FAILED.formatted(api, call, status, body));
    }

    public static AcaPyFail ofNotJson(String body) {
        return new AcaPyFail(Kind.NOT_JSON, NOT_JSON.formatted(body));
    }

    public static AcaPyFail ofTimeout(int seconds, String what) {
        return new AcaPyFail(Kind.TIMEOUT, TIMEOUT.formatted(seconds, what));
    }

    public static AcaPyFail ofNoSchemaId(Object response) {
        return new AcaPyFail(Kind.NO_SCHEMA_ID, NO_SCHEMA_ID.formatted(response));
    }

    public static AcaPyFail ofCredDefFromPreviousLedger(String agent) {
        return new AcaPyFail(Kind.CRED_DEF_FROM_PREVIOUS_LEDGER, CRED_DEF_FROM_PREVIOUS_LEDGER.formatted(agent));
    }

    public static AcaPyFail ofCredDefKeyNotInWallet(String agent) {
        return new AcaPyFail(Kind.CRED_DEF_KEY_NOT_IN_WALLET, CRED_DEF_KEY_NOT_IN_WALLET.formatted(agent));
    }

    public static AcaPyFail ofCredDefFailed(int status, String body) {
        return new AcaPyFail(Kind.CRED_DEF_FAILED, CRED_DEF_FAILED.formatted(status, body));
    }

    public static AcaPyFail ofNoCredDefId(String body) {
        return new AcaPyFail(Kind.NO_CRED_DEF_ID, NO_CRED_DEF_ID.formatted(body));
    }
}
