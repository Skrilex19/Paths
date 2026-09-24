package dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(
        @NotBlank(message = "E-mail nie może być pusty")
        String email,

        @NotBlank(message = "Hasło jest wymagane")
        String password
        ){ }
