package io.github.konradwojdyna.trenerapp.auth.service;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PasswordPolicyTest {

    @Test
    void acceptsLengthsWithinLimits() {
        assertThat(PasswordPolicy.hasAllowedLength("a".repeat(8))).isTrue();
        assertThat(PasswordPolicy.hasAllowedLength("a".repeat(128))).isTrue();
    }

    @Test
    void rejectsTooShortAndTooLong() {
        assertThat(PasswordPolicy.hasAllowedLength("a".repeat(7))).isFalse();
        assertThat(PasswordPolicy.hasAllowedLength("a".repeat(129))).isFalse();
    }

    @Test
    void countsPolishLettersAndEmojiAsOneCharacter() {
        // "ł" takes 2 bytes in UTF-8, the emoji takes 2 Java chars; each is still one character
        assertThat(PasswordPolicy.hasAllowedLength("ł".repeat(8))).isTrue();
        assertThat(PasswordPolicy.hasAllowedLength("💪".repeat(7))).isFalse();
    }
}
