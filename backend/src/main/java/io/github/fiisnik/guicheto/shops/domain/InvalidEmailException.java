package io.github.fiisnik.guicheto.shops.domain;

import io.github.fiisnik.guicheto.shared.BusinessException;

public class InvalidEmailException extends BusinessException {

    public InvalidEmailException() {
        super(Kind.INVALID_REQUEST, "The email address is not valid.");
    }
}
