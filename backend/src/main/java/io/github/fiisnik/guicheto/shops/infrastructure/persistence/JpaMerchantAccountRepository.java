package io.github.fiisnik.guicheto.shops.infrastructure.persistence;

import io.github.fiisnik.guicheto.shops.application.port.MerchantAccountRepository;
import io.github.fiisnik.guicheto.shops.domain.Email;
import io.github.fiisnik.guicheto.shops.domain.MerchantAccount;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
class JpaMerchantAccountRepository implements MerchantAccountRepository {

    private final SpringDataMerchantAccounts accounts;

    @Override
    public Optional<MerchantAccount> findByEmail(Email email) {
        return accounts.findByEmail(email.value()).map(MerchantAccountMapper::toDomain);
    }
}
