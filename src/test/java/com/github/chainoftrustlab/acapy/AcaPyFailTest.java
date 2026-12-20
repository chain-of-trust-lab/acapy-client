package com.github.chainoftrustlab.acapy;

import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import static org.assertj.core.api.BDDAssertions.then;

@DisplayName("UT. AcaPyFailTest.")
class AcaPyFailTest {

    @DisplayName("T1. WHEN a factory")
    @ParameterizedTest(name = "{displayName}. {index}. {0}")
    @MethodSource
    void test1(String name, AcaPyFail target, AcaPyFail.Kind expectedKind, String expectedMessage) {
        // when, then
        then(target.kind()).isEqualTo(expectedKind);
        then(target).hasMessage(expectedMessage);
    }

    private static Stream<Arguments> test1() {
        return Stream.of(
                Arguments.of("interrupted", AcaPyFail.ofInterrupted(), AcaPyFail.Kind.INTERRUPTED, "interrupted"),
                Arguments.of("unreachable", AcaPyFail.ofUnreachable("build", "GET /status", "refused"), AcaPyFail.Kind.UNREACHABLE,
                        "build: GET /status did not reach the server: refused"),
                Arguments.of("call failed", AcaPyFail.ofCallFailed("build", "GET /status", 401, "{}"), AcaPyFail.Kind.CALL_FAILED,
                        "build: GET /status failed (401): {}"),
                Arguments.of("timeout", AcaPyFail.ofTimeout(15, "ledger"), AcaPyFail.Kind.TIMEOUT, "timed out after 15s waiting for ledger"),
                Arguments.of("credential definition from a previous ledger", AcaPyFail.ofCredDefFromPreviousLedger("organization"),
                        AcaPyFail.Kind.CRED_DEF_FROM_PREVIOUS_LEDGER, "the organization wallet has a credential definition from a previous ledger"),
                Arguments.of("credential definition key not in the wallet", AcaPyFail.ofCredDefKeyNotInWallet("organization"),
                        AcaPyFail.Kind.CRED_DEF_KEY_NOT_IN_WALLET,
                        "the credential definition is on the ledger, but its private key is not in the organization wallet")
        );
    }
}
