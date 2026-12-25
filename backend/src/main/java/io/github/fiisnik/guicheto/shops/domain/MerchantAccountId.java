package io.github.fiisnik.guicheto.shops.domain;

import java.util.Objects;
import java.util.UUID;

public record MerchantAccountId(UUID value) {

    public MerchantAccountId {
        Objects.requireNonNull(value);
    }
}
