package service;

import model.User;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import repository.UserRepository;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService){
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }
    public void registerUser(String email, String rawPassword, String nickname){

        if(userRepository.existsByEmail(email)){
            throw new IllegalArgumentException("Konto z podanym adresem e-mail już istnieje");
        }
        if(userRepository.existsByNickname(nickname)){
            throw new IllegalArgumentException("Konto z podaną nazwa uzytkownika już istnieje");
        }
        String encodedPassword = passwordEncoder.encode(rawPassword);

        User user = new User();
        user.setEmail(email);
        user.setNickname(nickname);
        user.setPassword(encodedPassword);
        user.setRole(model.Role.USER);

        userRepository.save(user);
    }

    public String loginUser(String email, String rawPassword){
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono użytkownika o podanym adresie email"));

        if (!passwordEncoder.matches(rawPassword, user.getPassword())) {
            throw new IllegalArgumentException("Błędne hasło");
        }
        return jwtService.generateToken(user.getEmail());
    }
    public String refreshToken(String email){
        return jwtService.generateToken(email);
    }
}
