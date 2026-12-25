package io.github.fiisnik.guicheto.shops.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class PasswordTest {

    @Test
    void seventy_two_bytes_are_accepted() {
        assertThat(new Password("a".repeat(72)).value()).hasSize(72);
        assertThat(new Password("é".repeat(36)).value()).hasSize(36);
    }

    @Test
    void seventy_three_bytes_are_refused() {
        assertThatExceptionOfType(InvalidPasswordException.class).isThrownBy(() -> new Password("a".repeat(73)));
        assertThatExceptionOfType(InvalidPasswordException.class).isThrownBy(() -> new Password("é".repeat(36) + "a"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"\u0000", "apple-tart\u0000", "apple-tart\u0000apple-tart"})
    void a_null_character_is_refused(String value) {
        assertThatExceptionOfType(InvalidPasswordException.class).isThrownBy(() -> new Password(value));
    }
}
