package io.github.fiisnik.guicheto.shops.application;

import io.github.fiisnik.guicheto.shops.application.port.MerchantAccountRepository;
import io.github.fiisnik.guicheto.shops.application.port.PasswordVerifier;
import io.github.fiisnik.guicheto.shops.application.port.TokenIssuer;
import io.github.fiisnik.guicheto.shops.domain.Email;
import io.github.fiisnik.guicheto.shops.domain.LoginRefusedException;
import io.github.fiisnik.guicheto.shops.domain.Password;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

// No @Transactional: hashing is slow and must not hold a database connection.
@Service
@RequiredArgsConstructor
public class LogIn {

    private final MerchantAccountRepository accounts;
    private final PasswordVerifier passwordVerifier;
    private final TokenIssuer tokenIssuer;

    public AccessToken execute(Email email, Password password) {
        var account = accounts.findByEmail(email);
        if (account.isEmpty()) {
            // Same work as for a real account: the response time does not reveal whether the email exists.
            passwordVerifier.simulate(password);
            throw new LoginRefusedException();
        }
        if (!passwordVerifier.matches(password, account.get().getPasswordHash())) {
            throw new LoginRefusedException();
        }
        return tokenIssuer.issue(account.get());
    }
}
