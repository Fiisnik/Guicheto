package io.github.fiisnik.guicheto.shops.infrastructure.security;

import io.github.fiisnik.guicheto.shops.application.port.PasswordVerifier;
import io.github.fiisnik.guicheto.shops.domain.Password;
import io.github.fiisnik.guicheto.shops.domain.PasswordHash;
import java.util.Objects;
import java.util.UUID;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
final class SpringPasswordVerifier implements PasswordVerifier {

    private final PasswordEncoder passwordEncoder;
    private final PasswordHash decoy;

    SpringPasswordVerifier(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
        this.decoy = new PasswordHash(
                Objects.requireNonNull(passwordEncoder.encode(UUID.randomUUID().toString())));
    }

    @Override
    public boolean matches(Password submitted, PasswordHash expected) {
        return passwordEncoder.matches(submitted.value(), expected.value());
    }

    @Override
    public void simulate(Password submitted) {
        matches(submitted, decoy);
    }
}
