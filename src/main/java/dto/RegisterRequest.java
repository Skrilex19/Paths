package dto;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;


public record RegisterRequest(
        @NotBlank(message = "E-mail nie może być pusty")
        @Email(message = "Podaj poprawny format adresu e-mail")
        String email,

        @NotBlank(message = "Hasło jest wymagane")
        @Size(min = 8, message = "Hasło musi mieć co najmniej 8 znaków")
        String password,

        @NotBlank(message = "Nazwa użytkownika jest wymagana")
        String nickname
) {}
