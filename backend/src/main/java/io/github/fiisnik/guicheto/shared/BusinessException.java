package io.github.fiisnik.guicheto.shared;

import lombok.Getter;

@Getter
public abstract class BusinessException extends RuntimeException {

    public enum Kind {
        INVALID_REQUEST,
        LOGIN_REFUSED
    }

    private final Kind kind;

    protected BusinessException(Kind kind, String message) {
        super(message);
        this.kind = kind;
    }
}
