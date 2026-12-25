package io.github.fiisnik.guicheto.shops.domain;

import java.nio.charset.StandardCharsets;

public record Password(String value) {

    // Past these limits, bcrypt would accept a password that only starts like the right one, or repeats it.
    private static final int MAX_BYTES = 72;
    private static final char NULL_CHARACTER = 0;

    public Password {
        if (value.getBytes(StandardCharsets.UTF_8).length > MAX_BYTES || value.indexOf(NULL_CHARACTER) >= 0) {
            throw new InvalidPasswordException();
        }
    }

    @Override
    public String toString() {
        return "Password[***]";
    }
}
