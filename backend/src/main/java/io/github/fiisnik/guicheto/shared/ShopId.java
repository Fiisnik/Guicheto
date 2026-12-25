package io.github.fiisnik.guicheto.shared;

import java.util.Objects;
import java.util.UUID;

public record ShopId(UUID value) {

    public ShopId {
        Objects.requireNonNull(value);
    }
}
