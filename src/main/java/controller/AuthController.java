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
        return Map.of("message","Udalo sie zarejestrować");
    }
    @PostMapping("/login")
    public Map<String, String> login(@Valid @RequestBody LoginRequest request){
        String token = authService.loginUser(request.email(), request.password());
        return Map.of("token", token);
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
    public Map<String, String> getCurrentUser(@AuthenticationPrincipal User user){
        if (user == null){
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Brak autoryzacji");
        }
        return Map.of(
                "email", user.getEmail(),
                "nickname", user.getNickname(),
                "role", user.getRole().name()
        );
    }
}
