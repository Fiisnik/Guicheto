package io.github.fiisnik.guicheto.shops.infrastructure.security;

import io.github.fiisnik.guicheto.platform.JwtProperties;
import io.github.fiisnik.guicheto.shops.application.AccessToken;
import io.github.fiisnik.guicheto.shops.application.port.TokenIssuer;
import io.github.fiisnik.guicheto.shops.domain.MerchantAccount;
import java.time.Clock;
import java.time.temporal.ChronoUnit;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
class JwtTokenIssuer implements TokenIssuer {

    private final JwtEncoder jwtEncoder;
    private final JwtProperties properties;
    private final Clock clock;

    @Override
    public AccessToken issue(MerchantAccount account) {
        // A JWT counts in seconds: otherwise the announced expiry would differ from the one in the token.
        var issuedAt = clock.instant().truncatedTo(ChronoUnit.SECONDS);
        var expiresAt = issuedAt.plus(properties.lifetime());
        var claims = JwtClaimsSet.builder()
                .issuer(properties.issuer())
                .subject(account.getId().value().toString())
                .claim(JwtProperties.SHOP_CLAIM, account.getShopId().value().toString())
                .issuedAt(issuedAt)
                .expiresAt(expiresAt)
                .build();
        var header = JwsHeader.with(MacAlgorithm.HS256).type("JWT").build();
        var token = jwtEncoder.encode(JwtEncoderParameters.from(header, claims));
        return new AccessToken(token.getTokenValue(), expiresAt);
    }
}
