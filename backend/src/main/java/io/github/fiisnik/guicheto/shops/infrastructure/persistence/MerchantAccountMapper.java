package io.github.fiisnik.guicheto.shops.infrastructure.persistence;

import io.github.fiisnik.guicheto.shared.ShopId;
import io.github.fiisnik.guicheto.shops.domain.Email;
import io.github.fiisnik.guicheto.shops.domain.MerchantAccount;
import io.github.fiisnik.guicheto.shops.domain.MerchantAccountId;
import io.github.fiisnik.guicheto.shops.domain.PasswordHash;

final class MerchantAccountMapper {

    private MerchantAccountMapper() {}

    static MerchantAccount toDomain(MerchantAccountEntity entity) {
        return new MerchantAccount(
                new MerchantAccountId(entity.getId()),
                new ShopId(entity.getShopId()),
                new Email(entity.getEmail()),
                new PasswordHash(entity.getPasswordHash()));
    }
}
