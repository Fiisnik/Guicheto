package io.github.fiisnik.guicheto.shops.infrastructure.persistence;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.repository.Repository;

interface SpringDataMerchantAccounts extends Repository<MerchantAccountEntity, UUID> {

    Optional<MerchantAccountEntity> findByEmail(String email);
}
