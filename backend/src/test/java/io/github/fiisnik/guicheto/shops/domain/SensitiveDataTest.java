package io.github.fiisnik.guicheto.shops.domain;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.fiisnik.guicheto.shared.ShopId;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class SensitiveDataTest {

    @Test
    void no_text_shows_the_email_or_the_password() {
        var email = new Email("lea@bakery.example");
        var submitted = new Password("apple-tart");
        var hash = new PasswordHash("{bcrypt}fingerprint");
        var account = new MerchantAccount(
                new MerchantAccountId(UUID.randomUUID()), new ShopId(UUID.randomUUID()), email, hash);

        assertThat(email + " " + submitted + " " + hash + " " + account)
                .doesNotContain("lea", "bakery", "tart", "fingerprint");
    }
}
