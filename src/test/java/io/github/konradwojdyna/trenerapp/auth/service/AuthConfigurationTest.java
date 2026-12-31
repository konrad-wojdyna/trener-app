package io.github.konradwojdyna.trenerapp.auth.service;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;

class AuthConfigurationTest {

    private final PasswordEncoder encoder = new AuthConfiguration().passwordEncoder();

    @Test
    void hashesWithArgon2idAndOwaspParameters() {
        String hash = encoder.encode("correct-password");

        assertThat(hash).startsWith("$argon2id$v=19$m=19456,t=2,p=1$");
    }

    @Test
    void matchesOnlyTheOriginalPassword() {
        String hash = encoder.encode("correct-password");

        assertThat(encoder.matches("correct-password", hash)).isTrue();
        assertThat(encoder.matches("wrong-password", hash)).isFalse();
    }

    @Test
    void samePasswordGivesDifferentHashesBecauseOfSalt() {
        assertThat(encoder.encode("correct-password")).isNotEqualTo(encoder.encode("correct-password"));
    }
}
