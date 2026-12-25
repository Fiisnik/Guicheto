package io.github.fiisnik.guicheto.shops.domain;

import io.github.fiisnik.guicheto.shared.BusinessException;

public class InvalidPasswordException extends BusinessException {

    public InvalidPasswordException() {
        super(Kind.INVALID_REQUEST, "The password is too long or contains a forbidden character.");
    }
}
