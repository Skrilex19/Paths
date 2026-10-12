package controller;


import dto.LoginRequest;
import dto.RegisterRequest;
import jakarta.validation.Valid;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import repository.UserRepository;
import service.AuthService;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    public AuthController(AuthService authService){
        this.authService = authService;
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
}
