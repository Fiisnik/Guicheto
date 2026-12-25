package io.github.fiisnik.guicheto.platform.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.test.context.ConfigDataApplicationContextInitializer;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.security.oauth2.jwt.JwtDecoder;

class JwtConfigurationTest {

    private static final String VALID_SECRET = "x".repeat(32);

    private final ApplicationContextRunner application = new ApplicationContextRunner()
            .withInitializer(new ConfigDataApplicationContextInitializer())
            .withBean(Clock.class, Clock::systemUTC)
            .withUserConfiguration(JwtConfiguration.class);

    @Test
    void thirty_two_bytes_are_enough() {
        application
                .withPropertyValues("GUICHETO_JWT_SECRET=" + VALID_SECRET)
                .run(context -> assertThat(context).hasSingleBean(JwtDecoder.class));
    }

    @Test
    void the_application_does_not_start_without_a_secret() {
        application.run(
                context -> assertThat(context).getFailure().rootCause().hasMessageContaining("GUICHETO_JWT_SECRET"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "too-short", "xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx"})
    void the_application_does_not_start_with_a_short_secret(String secret) {
        application
                .withPropertyValues("GUICHETO_JWT_SECRET=" + secret)
                .run(context -> assertThat(context)
                        .getFailure()
                        .rootCause()
                        .hasMessage("GUICHETO_JWT_SECRET must be at least 32 bytes long."));
    }

    @Test
    void a_lifetime_of_one_minute_is_accepted() {
        application
                .withPropertyValues("GUICHETO_JWT_SECRET=" + VALID_SECRET, "guicheto.jwt.lifetime=1m")
                .run(context -> assertThat(context).hasNotFailed());
    }

    @ParameterizedTest
    @ValueSource(strings = {"0s", "-1h", "12", "59s"})
    void a_lifetime_under_one_minute_is_refused(String lifetime) {
        application
                .withPropertyValues("GUICHETO_JWT_SECRET=" + VALID_SECRET, "guicheto.jwt.lifetime=" + lifetime)
                .run(context -> assertThat(context)
                        .getFailure()
                        .rootCause()
                        .hasMessage(
                                "GUICHETO_JWT_LIFETIME must be at least one minute, with its unit: 12h for example."));
    }
}
