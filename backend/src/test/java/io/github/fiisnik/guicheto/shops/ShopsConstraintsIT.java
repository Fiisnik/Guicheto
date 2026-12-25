package io.github.fiisnik.guicheto.shops;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.fiisnik.guicheto.TestDatabase;
import io.github.fiisnik.guicheto.TestPostgres;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@SpringBootTest
@Import({TestPostgres.class, TestDatabase.class})
class ShopsConstraintsIT {

    private static final String HASH = "{bcrypt}$2a$10$fingerprint";

    @Autowired
    private TestDatabase database;

    @Test
    void two_shops_cannot_share_a_web_address() {
        var slug = "bakery-" + UUID.randomUUID();
        database.createShop(UUID.randomUUID(), slug);

        assertThatThrownBy(() -> database.createShop(UUID.randomUUID(), slug)).hasMessageContaining("shop_slug_unique");
    }

    @Test
    void an_email_belongs_to_a_single_account_whatever_its_case() {
        var email = UUID.randomUUID() + "@bakery.example";
        database.createAccountWithHash(database.createShop(), email, HASH);
        var otherShop = database.createShop();

        assertThatThrownBy(() -> database.createAccountWithHash(otherShop, email, HASH))
                .hasMessageContaining("merchant_account_email_unique");
        assertThatThrownBy(() -> database.createAccountWithHash(otherShop, "A" + email, HASH))
                .hasMessageContaining("merchant_account_email_lowercase");
    }

    @Test
    void an_account_belongs_to_an_existing_shop() {
        var email = UUID.randomUUID() + "@bakery.example";

        assertThatThrownBy(() -> database.createAccountWithHash(UUID.randomUUID(), email, HASH))
                .hasMessageContaining("merchant_account_shop");
    }

    @Test
    void a_clear_text_password_is_refused() {
        var shopId = database.createShop();
        var email = UUID.randomUUID() + "@bakery.example";

        assertThatThrownBy(() -> database.createAccountWithHash(shopId, email, "apple-tart"))
                .hasMessageContaining("merchant_account_password_hashed");
    }
}
