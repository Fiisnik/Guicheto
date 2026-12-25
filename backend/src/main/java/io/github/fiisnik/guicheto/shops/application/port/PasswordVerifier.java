package io.github.fiisnik.guicheto.shops.application.port;

import io.github.fiisnik.guicheto.shops.domain.Password;
import io.github.fiisnik.guicheto.shops.domain.PasswordHash;

public interface PasswordVerifier {

    boolean matches(Password submitted, PasswordHash expected);

    void simulate(Password submitted);
}
