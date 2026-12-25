package io.github.fiisnik.guicheto.platform;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("guicheto.jwt")
public record JwtProperties(String issuer, Duration lifetime) {

    public static final String SHOP_CLAIM = "shop_id";

    private static final Duration MIN_LIFETIME = Duration.ofMinutes(1);

    public JwtProperties {
        // Without a unit, Spring reads milliseconds: "12" would only issue expired tokens.
        if (lifetime.compareTo(MIN_LIFETIME) < 0) {
            throw new IllegalArgumentException(
                    "GUICHETO_JWT_LIFETIME must be at least one minute, with its unit: 12h for example.");
        }
    }
}
