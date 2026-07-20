package dev.transitairquality.domain.valueobject;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class AnonymizerTest {

    @Test
    void anonymizesDeterministically() {
        String first = Anonymizer.anonymizeIdentifier("34 ABC 123", "dev-salt");
        String second = Anonymizer.anonymizeIdentifier("34 abc 123", "dev-salt");
        assertThat(first).isEqualTo(second).startsWith("anon_");
    }

    @Test
    void differentSaltProducesDifferentHash() {
        String a = Anonymizer.anonymizeIdentifier("VEH-1", "salt-a");
        String b = Anonymizer.anonymizeIdentifier("VEH-1", "salt-b");
        assertThat(a).isNotEqualTo(b);
    }

    @Test
    void checksumIsStable() {
        byte[] payload = "hello".getBytes();
        assertThat(Anonymizer.checksumSha256(payload))
                .isEqualTo(Anonymizer.checksumSha256(payload))
                .hasSize(64);
    }
}
