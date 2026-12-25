package io.github.fiisnik.guicheto.shops.domain;

import io.github.fiisnik.guicheto.shared.BusinessException;

public class LoginRefusedException extends BusinessException {

    public LoginRefusedException() {
        super(Kind.LOGIN_REFUSED, "Incorrect email or password.");
    }
}
