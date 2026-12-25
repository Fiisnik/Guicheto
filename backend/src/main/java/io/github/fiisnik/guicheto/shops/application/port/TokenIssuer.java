package io.github.fiisnik.guicheto.shops.application.port;

import io.github.fiisnik.guicheto.shops.application.AccessToken;
import io.github.fiisnik.guicheto.shops.domain.MerchantAccount;

public interface TokenIssuer {

    AccessToken issue(MerchantAccount account);
}
