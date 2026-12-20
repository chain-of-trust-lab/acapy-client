package com.github.chainoftrustlab.acapy.dto;

import com.github.chainoftrustlab.acapy.testing.Data;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.BDDAssertions.then;

@DisplayName("UT. PresExRecordTest.")
class PresExRecordTest {

    @DisplayName("T1. GIVEN a record with a DIF request and presentation, WHEN read, THEN request and presentation are the DIF parts")
    @Test
    void test1() {
        // given
        var json = """
                {"pres_ex_id": "p1", "state": "done", "verified": "true", "created_at": "1",
                 "by_format": {"pres_request": {"dif": {"presentation_definition": {"id": "d1"}}},
                               "pres": {"dif": {"type": ["VerifiablePresentation"]}}}}""";

        // when
        var actual = Data.parse(json, PresExRecord.class);

        // then
        then(actual.presExId()).isEqualTo("p1");
        then(actual.verified()).isEqualTo("true");
        then(actual.request().path("presentation_definition").path("id").asText()).isEqualTo("d1");
        then(actual.presentation().path("type").path(0).asText()).isEqualTo("VerifiablePresentation");
    }

    @DisplayName("T2. GIVEN an empty record, WHEN read, THEN every text is \"\", the parts are missing and the rejection has a default")
    @Test
    void test2() {
        // when
        var actual = Data.parse("{}", PresExRecord.class);

        // then
        then(actual.presExId()).isEmpty();
        then(actual.verified()).isEmpty();
        then(actual.request().isMissingNode()).isTrue();
        then(actual.presentation().isMissingNode()).isTrue();
        then(actual.rejection()).isEqualTo("no reason given");
    }

    @DisplayName("T3. GIVEN an abandoned record, WHEN rejection, THEN its error message")
    @Test
    void test3() {
        // given
        var target = Data.parse("{\"state\": \"abandoned\", \"error_msg\": \"role not allowed\"}", PresExRecord.class);

        // when
        var actual = target.rejection();

        // then
        then(actual).isEqualTo("role not allowed");
    }
}
