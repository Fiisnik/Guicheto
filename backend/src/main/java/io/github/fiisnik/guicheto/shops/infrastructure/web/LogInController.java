package io.github.fiisnik.guicheto.shops.infrastructure.web;

import io.github.fiisnik.guicheto.shops.application.LogIn;
import io.github.fiisnik.guicheto.shops.domain.Email;
import io.github.fiisnik.guicheto.shops.domain.Password;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
class LogInController {

    private final LogIn logIn;

    @PostMapping("/api/merchant/login")
    LogInResponse logIn(@Valid @RequestBody LogInRequest request) {
        var token = logIn.execute(new Email(request.email()), new Password(request.password()));
        return new LogInResponse(token.value(), token.expiresAt());
    }
}
