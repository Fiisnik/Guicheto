package io.github.fiisnik.guicheto.shops.application.port;

import io.github.fiisnik.guicheto.shops.domain.Email;
import io.github.fiisnik.guicheto.shops.domain.MerchantAccount;
import java.util.Optional;

public interface MerchantAccountRepository {

    // The only read without a shop: this is how the shop is found.
    Optional<MerchantAccount> findByEmail(Email email);
}
