package io.github.fiisnik.guicheto.shops.domain;

import io.github.fiisnik.guicheto.shared.ShopId;
import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class MerchantAccount {

    @NonNull
    private final MerchantAccountId id;

    @NonNull
    private final ShopId shopId;

    @NonNull
    private final Email email;

    @NonNull
    private final PasswordHash passwordHash;
}
