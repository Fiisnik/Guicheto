package io.github.fiisnik.guicheto.shops.infrastructure.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

record LogInRequest(
        @NotBlank(message = "The email is required.") @Size(max = 254, message = "The email is too long.")
        String email,

        @NotBlank(message = "The password is required.") String password) {

    @Override
    public String toString() {
        return "LogInRequest[***]";
    }
}
