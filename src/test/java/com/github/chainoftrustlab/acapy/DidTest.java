package com.github.chainoftrustlab.acapy;

import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import static org.assertj.core.api.BDDAssertions.then;

@DisplayName("UT. DidTest.")
class DidTest {
    private static final String ID = "BCtYL1m4BLVLmdMRUnuJyK";
    private static final String SOV = "did:sov:%s".formatted(ID);

    private final Did target = new Did(ID);

    @DisplayName("T1. WHEN sov and toString, THEN did:sov:<id> and the bare id")
    @Test
    void test1() {
        // when, then
        then(target.sov()).isEqualTo(SOV);
        then(target.toString()).isEqualTo(ID);
    }

    @DisplayName("T2. WHEN matches")
    @ParameterizedTest(name = "{displayName}. {index}. {0}")
    @MethodSource
    void test2(String name, String did, boolean expected) {
        // when
        var actual = target.matches(did);

        // then
        then(actual).isEqualTo(expected);
    }

    private static Stream<Arguments> test2() {
        return Stream.of(
                Arguments.of("bare id", ID, true),
                Arguments.of("as did:sov", SOV, true),
                Arguments.of("other method", "did:indy:%s".formatted(ID), false),
                Arguments.of("other id", "did:sov:Abd", false)
        );
    }

    @DisplayName("T3. WHEN of")
    @ParameterizedTest(name = "{displayName}. {index}. {0}")
    @MethodSource
    void test3(String name, String did) {
        // when
        var actual = Did.of(did);

        // then
        then(actual).isEqualTo(target);
    }

    private static Stream<Arguments> test3() {
        return Stream.of(
                Arguments.of("bare, as the wallet API gives it", ID),
                Arguments.of("did:sov, as credentials hold it", SOV)
        );
    }
}
