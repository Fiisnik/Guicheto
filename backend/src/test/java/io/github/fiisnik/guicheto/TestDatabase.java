package io.github.fiisnik.guicheto;

import java.util.UUID;
import org.flywaydb.core.Flyway;
import org.springframework.boot.test.context.TestComponent;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;

@TestComponent
public class TestDatabase {

    private final JdbcTemplate owner;
    private final PasswordEncoder passwordEncoder;

    TestDatabase(Flyway flyway, PasswordEncoder passwordEncoder) {
        this.owner = new JdbcTemplate(flyway.getConfiguration().getDataSource());
        this.passwordEncoder = passwordEncoder;
    }

    public UUID createShop() {
        var id = UUID.randomUUID();
        createShop(id, "shop-" + id);
        return id;
    }

    public void createShop(UUID id, String slug) {
        owner.update("""
                INSERT INTO shops.shop
                    (id, slug, name, time_zone, primary_color, secondary_color, opening_hours, created_at)
                VALUES (?, ?, 'Made-up shop', 'Europe/Brussels', '#112233', '#aabbcc', '{}', now())
                """, id, slug);
    }

    public UUID createAccount(UUID shopId, String email, String password) {
        return createAccountWithHash(shopId, email, passwordEncoder.encode(password));
    }

    public UUID createAccountWithHash(UUID shopId, String email, String passwordHash) {
        var id = UUID.randomUUID();
        owner.update("""
                INSERT INTO shops.merchant_account (id, shop_id, email, password_hash, created_at)
                VALUES (?, ?, ?, ?, now())
                """, id, shopId, email, passwordHash);
        return id;
    }
}
