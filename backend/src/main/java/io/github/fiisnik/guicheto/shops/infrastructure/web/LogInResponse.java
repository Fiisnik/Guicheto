package io.github.fiisnik.guicheto.shops.infrastructure.web;

import java.time.Instant;

record LogInResponse(String token, Instant expiresAt) {

    @Override
    public String toString() {
        return "LogInResponse[***, expiresAt=" + expiresAt + "]";
    }
}
