package controller;


import dto.LoginRequest;
import dto.RegisterRequest;
import jakarta.validation.Valid;
import model.User;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import repository.UserRepository;
import service.AuthService;
import service.JwtService;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final JwtService jwtService;

    public AuthController(AuthService authService, JwtService jwtService){
        this.authService = authService;
        this.jwtService = jwtService;
    }

    @PostMapping("/register")
    public Map<String, String> register(@Valid @RequestBody RegisterRequest request){
        authService.registerUser(request.email(), request.password(), request.nickname());
        return Map.of("message","Konto utworzone, Wpisz 6-cyfrowy kod wysłany na e-mail");
    }
    @PostMapping("/verify-email")
    public Map<String, String> verifyEmail(@RequestBody Map<String, String> body){
        authService.verifyEmail(body.get("email"), body.get("code"));
        return Map.of("message", "Konto zostało zweryfikowane! Możesz sie zalogować.");
    }

    @PostMapping("/login")
    public Map<String, Object> login(@Valid @RequestBody LoginRequest request){
        return authService.loginUser(request.email(), request.password());
    }

    @PostMapping("/verify-2fa")
    public Map<String, String> verify2fa(@RequestBody Map<String, String> body){
        String token = authService.verify2faCode(body.get("email"), body.get("code"));
        return Map.of("token",token);
    }
    @PostMapping("/change-password-code")
    public Map<String, String> requestChangePasswordCode(
            @AuthenticationPrincipal User user,
            @RequestBody Map<String, String> body
    ){
        if (user == null){
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Brak autoryzacji");
        }
        authService.requestPasswordChangeCode(user.getEmail(), body.get("currentPassword"), body.get("newPassword"));
        return Map.of("message", "Wysłano 6-cyfrowy kod potwierdzający zmianę hasła na e-mail");

    }


    @PostMapping("/change-password")
    public Map<String, String> changePassword(
            @AuthenticationPrincipal User user,
            @RequestBody Map<String, String> body
    ){
        if (user == null){
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Brak autoryzacji");
        }
        authService.changePassword(
                user.getEmail(),
                body.get("currentPassword"),
                body.get("newPassword"),
                body.get("code")
        );
        return Map.of("message", "Hasło zostało zmienione pomyślnie");
    }

    @PostMapping("/forgot-password")
    public Map<String, String> forgotPassword(@RequestBody Map<String, String> body){
        authService.requestPasswordReset(body.get("email"));
        return Map.of("message", "Wysłano 6-cyfrowy kod resetujący na e-mail");
    }

    @PostMapping("/reset-password")
    public Map<String, String> resetPassword(@RequestBody Map<String, String> body){
        authService.resetPassword(body.get("email"), body.get("code"), body.get("newPassword"));
        return Map.of("message", "Hasło zostało zresetowane. Możesz sie zalogować.");

    }

    @PostMapping("/toggle-2fa-code")
    public Map<String, String> requestToggle2faCode(@AuthenticationPrincipal User user){
        if (user == null){
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Brak autoryzacji");
        }
        authService.requestToggle2faCode(user.getEmail());
        return Map.of("message", "Wysłano 6-cyfrowy kod potwierdzający na e-mail");
    }

    @PostMapping("/toggle-2fa")
    public Map<String, Object> toggle2fa(
            @AuthenticationPrincipal User user,
            @RequestBody Map<String, Object> body
    ){
        if (user == null){
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Brak autoryzacji");
        }

        boolean enabled = Boolean.TRUE.equals(body.get("enabled"));
        String code = body.get("code") != null ? body.get("code").toString() : null;
        boolean newState = authService.toggleTwoFactor(user.getEmail(), enabled, code);
        return Map.of(
                "twoFactorEnabled", newState,
                "message", newState ? "Włączono 2FA" : "Wyłączono 2FA"
        );
    }

    @PostMapping("/delete-account")
    public Map<String, String> deleteAccount(
            @AuthenticationPrincipal User user,
            @RequestBody Map<String, String> body
    ){
        if (user == null){
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Brak autoryzacji");
        }
        authService.deleteAccount(user.getEmail(), body.get("password"));
        return Map.of("message", "Konto zostało trwale usunięte");
    }

    @PostMapping("/refresh")
    public Map<String, String> refresh (@AuthenticationPrincipal User user){
        if (user == null){
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Brak ważnego tokenu");
        }
        String newToken = authService.refreshToken(user.getEmail());
        return Map.of("token", newToken);
    }

    @PostMapping("/me")
    public Map<String, Object> getCurrentUser(@AuthenticationPrincipal User user){
        if (user == null){
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Brak autoryzacji");
        }
        return Map.of(
                "email", user.getEmail(),
                "nickname", user.getNickname(),
                "role", user.getRole().name(),
                "twoFactorEnabled", user.isTwoFactorEnabled()
        );
    }
}
