package controller;


import dto.LoginRequest;
import dto.RegisterRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import repository.UserRepository;
import service.AuthService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    public AuthController(AuthService authService){
        this.authService = authService;
    }

    @PostMapping("/register")
    public String register(@RequestBody RegisterRequest request){
        authService.registerUser(request.email(), request.password());
        // napisać walidacje
        return "udalo sie zarejestrować";
    }
    @PostMapping("/login")
    public String login(@RequestBody LoginRequest request){
        String token = authService.loginUser(request.email(), request.password());
        return token;
    }
}
