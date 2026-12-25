package io.github.fiisnik.guicheto.technique.securite;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;

@Configuration(proxyBeanMethods = false)
class ConfigurationSecurite {

    private static final String[] ADRESSES_PUBLIQUES = {
        "/actuator/health", "/v3/api-docs/**", "/swagger-ui.html", "/swagger-ui/**"
    };

    @Bean
    SecurityFilterChain accesApi(HttpSecurity http) {
        return http.authorizeHttpRequests(acces -> acces.requestMatchers(ADRESSES_PUBLIQUES)
                        .permitAll()
                        .anyRequest()
                        .authenticated())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // Aucun cookie de session : le navigateur n'envoie rien tout seul, donc pas de CSRF possible.
                .csrf(AbstractHttpConfigurer::disable)
                .exceptionHandling(
                        erreurs -> erreurs.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
                .build();
    }
}
