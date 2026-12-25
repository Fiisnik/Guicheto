package io.github.fiisnik.guicheto.platform.security;

import jakarta.servlet.DispatcherType;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.resource.web.BearerTokenResolver;
import org.springframework.security.oauth2.server.resource.web.DefaultBearerTokenResolver;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.web.servlet.HandlerExceptionResolver;

@Configuration(proxyBeanMethods = false)
class SecurityConfiguration {

    private static final String[] PUBLIC_PATHS = {
        "/actuator/health", "/v3/api-docs/**", "/swagger-ui.html", "/swagger-ui/**"
    };

    private static final RequestMatcher LOGIN =
            PathPatternRequestMatcher.pathPattern(HttpMethod.POST, "/api/merchant/login");

    @Bean
    PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    @Bean
    SecurityFilterChain apiAccess(
            HttpSecurity http, @Qualifier("handlerExceptionResolver") HandlerExceptionResolver httpErrors) {
        // Missing logins and denied accesses are answered like controller errors, in the same format.
        AuthenticationEntryPoint unauthenticated =
                (request, response, cause) -> httpErrors.resolveException(request, response, null, cause);
        AccessDeniedHandler accessDenied =
                (request, response, cause) -> httpErrors.resolveException(request, response, null, cause);

        return http.authorizeHttpRequests(requests -> requests
                        // Otherwise a failure during a public request would be reported as a missing login.
                        .dispatcherTypeMatchers(DispatcherType.ERROR)
                        .permitAll()
                        .requestMatchers(PUBLIC_PATHS)
                        .permitAll()
                        .requestMatchers(LOGIN)
                        .permitAll()
                        .requestMatchers("/api/merchant/**")
                        .authenticated()
                        .anyRequest()
                        .denyAll())
                .oauth2ResourceServer(server -> server.jwt(Customizer.withDefaults())
                        .bearerTokenResolver(tokenExceptOnLogin())
                        .authenticationEntryPoint(unauthenticated)
                        .accessDeniedHandler(accessDenied))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // No session cookie: the browser sends nothing on its own, so CSRF is not possible.
                .csrf(AbstractHttpConfigurer::disable)
                .exceptionHandling(errors ->
                        errors.authenticationEntryPoint(unauthenticated).accessDeniedHandler(accessDenied))
                .build();
    }

    // An old token still sent by the browser must not prevent a new login.
    private static BearerTokenResolver tokenExceptOnLogin() {
        var header = new DefaultBearerTokenResolver();
        return request -> LOGIN.matches(request) ? null : header.resolve(request);
    }
}
