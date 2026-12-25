package io.github.fiisnik.guicheto.platform.security;

import io.github.fiisnik.guicheto.platform.JwtProperties;
import io.github.fiisnik.guicheto.shared.ShopId;
import java.util.Objects;
import java.util.UUID;
import org.springframework.core.MethodParameter;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

class CurrentShopResolver implements HandlerMethodArgumentResolver {

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return parameter.getParameterType() == ShopId.class;
    }

    @Override
    public ShopId resolveArgument(
            MethodParameter parameter,
            ModelAndViewContainer mavContainer,
            NativeWebRequest request,
            WebDataBinderFactory binderFactory) {
        if (request.getUserPrincipal() instanceof JwtAuthenticationToken authentication) {
            var shopId = authentication.getToken().getClaimAsString(JwtProperties.SHOP_CLAIM);
            return new ShopId(UUID.fromString(Objects.requireNonNull(shopId)));
        }
        throw new AuthenticationCredentialsNotFoundException("Shop requested without authentication");
    }
}
