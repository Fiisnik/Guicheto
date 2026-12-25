package io.github.fiisnik.guicheto.shops.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class EmailTest {

    @Test
    void case_and_surrounding_spaces_do_not_matter() {
        assertThat(new Email("  Lea@Bakery.EXAMPLE ")).isEqualTo(new Email("lea@bakery.example"));
    }

    @ParameterizedTest
    @ValueSource(
            strings = {"", " ", "lea", "@bakery.example", "lea@", "lea@a@b", "le a@b.example", "lea\u0000@b.example"})
    void a_malformed_address_is_refused(String value) {
        assertThatExceptionOfType(InvalidEmailException.class).isThrownBy(() -> new Email(value));
    }

    @Test
    void an_address_that_is_too_long_is_refused() {
        var domain = "@b.example";
        assertThat(new Email("a".repeat(254 - domain.length()) + domain).value())
                .hasSize(254);
        assertThatExceptionOfType(InvalidEmailException.class)
                .isThrownBy(() -> new Email("a".repeat(255 - domain.length()) + domain));
    }
}
