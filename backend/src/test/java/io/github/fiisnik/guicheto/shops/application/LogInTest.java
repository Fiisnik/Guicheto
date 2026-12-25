package io.github.fiisnik.guicheto.shops.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import io.github.fiisnik.guicheto.shared.ShopId;
import io.github.fiisnik.guicheto.shops.application.port.MerchantAccountRepository;
import io.github.fiisnik.guicheto.shops.application.port.PasswordVerifier;
import io.github.fiisnik.guicheto.shops.application.port.TokenIssuer;
import io.github.fiisnik.guicheto.shops.domain.Email;
import io.github.fiisnik.guicheto.shops.domain.LoginRefusedException;
import io.github.fiisnik.guicheto.shops.domain.MerchantAccount;
import io.github.fiisnik.guicheto.shops.domain.MerchantAccountId;
import io.github.fiisnik.guicheto.shops.domain.Password;
import io.github.fiisnik.guicheto.shops.domain.PasswordHash;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LogInTest {

    private static final Email EMAIL = new Email("lea@bakery.example");
    private static final Password PASSWORD = new Password("apple-tart");
    private static final MerchantAccount ACCOUNT = new MerchantAccount(
            new MerchantAccountId(UUID.randomUUID()),
            new ShopId(UUID.randomUUID()),
            EMAIL,
            new PasswordHash("{bcrypt}fingerprint"));

    @Mock
    private MerchantAccountRepository accounts;

    @Mock
    private PasswordVerifier passwordVerifier;

    @Mock
    private TokenIssuer tokenIssuer;

    @InjectMocks
    private LogIn logIn;

    @Test
    void the_right_password_gives_a_token_for_this_account() {
        var token = new AccessToken("token", Instant.EPOCH);
        when(accounts.findByEmail(EMAIL)).thenReturn(Optional.of(ACCOUNT));
        when(passwordVerifier.matches(PASSWORD, ACCOUNT.getPasswordHash())).thenReturn(true);
        when(tokenIssuer.issue(ACCOUNT)).thenReturn(token);

        assertThat(logIn.execute(EMAIL, PASSWORD)).isEqualTo(token);
    }

    @Test
    void a_wrong_password_is_refused_without_a_token() {
        when(accounts.findByEmail(EMAIL)).thenReturn(Optional.of(ACCOUNT));
        when(passwordVerifier.matches(PASSWORD, ACCOUNT.getPasswordHash())).thenReturn(false);

        assertThatExceptionOfType(LoginRefusedException.class).isThrownBy(() -> logIn.execute(EMAIL, PASSWORD));
        verifyNoInteractions(tokenIssuer);
    }

    @Test
    void an_unknown_email_is_refused_after_the_same_work() {
        when(accounts.findByEmail(EMAIL)).thenReturn(Optional.empty());

        assertThatExceptionOfType(LoginRefusedException.class).isThrownBy(() -> logIn.execute(EMAIL, PASSWORD));
        verify(passwordVerifier).simulate(PASSWORD);
        verifyNoInteractions(tokenIssuer);
    }
}
