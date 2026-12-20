package com.github.chainoftrustlab.acapy.admin;

import com.github.chainoftrustlab.acapy.testing.StubAcaPy;
import com.github.chainoftrustlab.acapy.testing.StubAcaPy.Reply;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import static com.github.chainoftrustlab.acapy.support.Json.obj;
import static org.assertj.core.api.BDDAssertions.then;

@DisplayName("UT. PresentProofTest.")
class PresentProofTest {
    private static final String RECORDS = "/present-proof-2.0/records";

    private StubAcaPy acapy;
    private PresentProof target;

    @BeforeEach
    void setup() {
        acapy = new StubAcaPy();
        target = acapy.admin("build").presentProof();
    }

    @AfterEach
    void close() {
        acapy.close();
    }

    @DisplayName("T1. WHEN records, THEN filters by the parameters that are not null and reads the records")
    @ParameterizedTest(name = "{displayName}. {index}. {0}")
    @MethodSource
    void test1(String name, String state, Map<String, String> expected) {
        // given
        acapy.on("build", "GET", RECORDS, Reply.ok("{\"results\": [{\"pres_ex_id\": \"p1\", \"state\": \"request-received\"}]}"));

        // when
        var actual = target.records("prover", "c1", state);

        // then
        then(actual).extracting(r -> r.presExId()).containsExactly("p1");
        then(acapy.call("build", "GET", RECORDS).query()).isEqualTo(expected);
    }

    private static Stream<Arguments> test1() {
        return Stream.of(
                Arguments.of("in a state", "request-received", Map.of("role", "prover", "connection_id", "c1", "state", "request-received")),
                Arguments.of("in any state", null, Map.of("role", "prover", "connection_id", "c1"))
        );
    }

    @DisplayName("T2. WHEN sendPresentation, THEN posts the presentation to the record")
    @Test
    void test2() {
        // given
        var path = "%s/p1/send-presentation".formatted(RECORDS);
        acapy.on("build", "POST", path, Reply.ok("{}"));
        var presentation = obj("dif", obj("issuer_id", "did:sov:DidBuild"));

        // when
        target.sendPresentation("p1", presentation);

        // then
        then(acapy.call("build", "POST", path).body()).isEqualTo(presentation.toString());
    }

    @DisplayName("T3. WHEN sendRequest, THEN posts the request and returns its exchange record")
    @Test
    void test3() {
        // given
        acapy.on("build", "POST", "/present-proof-2.0/send-request", Reply.ok("{\"pres_ex_id\": \"p2\", \"state\": \"request-sent\"}"));
        var request = obj("connection_id", "c1");

        // when
        var actual = target.sendRequest(request);

        // then
        then(actual.presExId()).isEqualTo("p2");
        then(acapy.call("build", "POST", "/present-proof-2.0/send-request").body()).isEqualTo(request.toString());
    }

    @DisplayName("T4. WHEN record, verifyPresentation and delete, THEN call the record's endpoints")
    @Test
    void test4() {
        // given
        acapy.on("build", "GET", "%s/p1".formatted(RECORDS), Reply.ok("{\"pres_ex_id\": \"p1\", \"state\": \"presentation-received\"}"));
        acapy.on("build", "POST", "%s/p1/verify-presentation".formatted(RECORDS), Reply.ok("{\"pres_ex_id\": \"p1\", \"verified\": \"true\"}"));
        acapy.on("build", "DELETE", "%s/p1".formatted(RECORDS), Reply.ok("{}"));

        // when
        var received = target.record("p1");
        var verified = target.verifyPresentation("p1");
        target.delete("p1");

        // then
        then(received.state()).isEqualTo("presentation-received");
        then(verified.verified()).isEqualTo("true");
        then(acapy.call("build", "POST", "%s/p1/verify-presentation".formatted(RECORDS)).body()).isEqualTo("{}");
        acapy.call("build", "DELETE", "%s/p1".formatted(RECORDS));
    }
}
