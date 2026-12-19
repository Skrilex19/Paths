package service;

import model.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import repository.*;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final VerificationCodeRepository verificationCodeRepository;
    private final EmailService emailService;
    private final SecureRandom secureRandom = new SecureRandom();
    private final ReportRepository reportRepository;
    private final VoteRepository voteRepository;
    private final ForumThreadRepository forumThreadRepository;
    private final ForumMessageRepository forumMessageRepository;
    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService, VerificationCodeRepository verificationCodeRepository, EmailService emailService, ReportRepository reportRepository, VoteRepository voteRepository, ForumThreadRepository forumThreadRepository, ForumMessageRepository forumMessageRepository){
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.verificationCodeRepository = verificationCodeRepository;
        this.emailService = emailService;
        this.reportRepository = reportRepository;
        this.voteRepository = voteRepository;
        this.forumThreadRepository = forumThreadRepository;
        this.forumMessageRepository = forumMessageRepository;
    }
    @Transactional
    public void registerUser(String email, String rawPassword, String nickname){
        email = normalizeEmail(email);
        if(userRepository.existsByEmail(email)){
            throw new IllegalArgumentException("Konto z podanym adresem e-mail już istnieje");
        }
        if(userRepository.existsByNickname(nickname)){
            throw new IllegalArgumentException("Konto z podaną nazwa uzytkownika już istnieje");
        }
        validatePasswordStrength(rawPassword);
        String encodedPassword = passwordEncoder.encode(rawPassword);

        User user = new User();
        user.setEmail(email);
        user.setNickname(nickname);
        user.setPassword(encodedPassword);
        user.setRole(model.Role.USER);
        user.setTwoFactorEnabled(false);
        user.setEmailVerified(false);

        userRepository.save(user);
        createAndSendCode(user, CodeType.EMAIL_VERIFICATION);
    }

    @Transactional
    public Map<String, Object> loginUser(String email, String rawPassword){
        email = normalizeEmail(email);
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono użytkownika o podanym adresie email"));

        if (!passwordEncoder.matches(rawPassword, user.getPassword())) {
            throw new IllegalArgumentException("Błędne hasło");
        }
        if (!user.isEmailVerified()){
            createAndSendCode(user, CodeType.EMAIL_VERIFICATION);
            return Map.of(
                    "requiresVerification", true,
                    "requires2fa", false,
                    "message", "Konto wymaga weryfikacji e-mail. Wysłano nowy 6-cyfrowy kod."
            );
        }
        if (user.isTwoFactorEnabled()){
            createAndSendCode(user, CodeType.LOGIN_2FA);
            return Map.of(
                    "requires2fa", true,
                    "message", "Wysłano 6-cyfrowy kod weryfikacyjny na email"
            );
        }

        return Map.of(
                "requires2fa", false,
                "token", jwtService.generateToken(user.getEmail())
        );
    }
    public String refreshToken(String email){
        return jwtService.generateToken(email);
    }

    @Transactional
    public String verify2faCode(String email, String code){
        email = normalizeEmail(email);
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono użytkownika"));

        VerificationCode vc = validateCode(user, code, CodeType.LOGIN_2FA);
        vc.setUsed(true);
        verificationCodeRepository.save(vc);

        return jwtService.generateToken(user.getEmail());
    }

    @Transactional
    public void verifyEmail(String email, String code){
        email = normalizeEmail(email);
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono użytkownika"));
        VerificationCode vc = validateCode(user, code, CodeType.EMAIL_VERIFICATION);
        vc.setUsed(true);
        verificationCodeRepository.save(vc);

        user.setEmailVerified(true);
        userRepository.save(user);
    }

    @Transactional
    public void requestPasswordChangeCode(String email, String currentPassword, String newPassword){
        email =normalizeEmail(email);
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono uzytkownika"));

        if (!passwordEncoder.matches(currentPassword, user.getPassword())){
            throw new IllegalArgumentException("Obecne hasło jest nieprawidłowe");
        }
        validatePasswordStrength(newPassword);
        if (passwordEncoder.matches(newPassword, user.getPassword())){
            throw new IllegalArgumentException("Nowe hasło musi być inne niż obecne");
        }
        createAndSendCode(user, CodeType.PASSWORD_CHANGE);
    }

    @Transactional
    public void changePassword(String email, String currentPassword, String newPassword, String code){
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono użytkownika"));

        if (!passwordEncoder.matches(currentPassword, user.getPassword())){
            throw new IllegalArgumentException("Obecne hasło jest nieprawidłowe");
        }
        validatePasswordStrength(newPassword);
        if (passwordEncoder.matches(newPassword, user.getPassword())){
            throw new IllegalArgumentException("Nowe hasło musi być inne niż obecne");
        }
        if (user.isTwoFactorEnabled()){
            VerificationCode vc = validateCode(user, code, CodeType.PASSWORD_CHANGE);
            vc.setUsed(true);
            verificationCodeRepository.save(vc);
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    @Transactional
    public void requestPasswordReset(String email){
        email = normalizeEmail(email);
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono użytkownika"));

        createAndSendCode(user, CodeType.PASSWORD_RESET);
    }

    @Transactional
    public void resetPassword(String email, String code, String newPassword){
        email = normalizeEmail(email);
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono użytkownika"));
        validatePasswordStrength(newPassword);

        VerificationCode vc = validateCode(user, code, CodeType.PASSWORD_RESET);
        vc.setUsed(true);
        verificationCodeRepository.save(vc);

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    @Transactional
    public void requestToggle2faCode(String email){
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono użytkownika"));

        createAndSendCode(user, CodeType.TOGGLE_2FA);
    }

    @Transactional
    public boolean toggleTwoFactor(String email, boolean enabled, String code){
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono użytkownika"));

        VerificationCode vc = validateCode(user, code, CodeType.TOGGLE_2FA);
        vc.setUsed(true);
        verificationCodeRepository.save(vc);

        user.setTwoFactorEnabled(enabled);
        userRepository.save(user);
        return user.isTwoFactorEnabled();
    }

    @Transactional
    public void deleteAccount(String email, String rawPassword){
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono użytkownika"));
        if (rawPassword == null || !passwordEncoder.matches(rawPassword, user.getPassword())){
            throw new IllegalArgumentException("Nieprawidłowe hasło");
        }

        verificationCodeRepository.deleteByUser(user);
        voteRepository.deleteByUser(user);
        forumMessageRepository.deleteByUser(user);

        List<ForumThread> userThreads = forumThreadRepository.findByUser(user);
        for (ForumThread thread : userThreads){
            forumMessageRepository.deleteByThreadId(thread.getId());
            forumThreadRepository.delete(thread);
        }

        List<Report> userReports = reportRepository.findByUserEmailOrderByCreatedAtDesc(email);
        for (Report report : userReports) {
            List<ForumThread> linkedThreads = forumThreadRepository.findByReportIdOrderByCreatedAtDesc(report.getId());
            for (ForumThread thread : linkedThreads){
                thread.setReport(null);
                forumThreadRepository.save(thread);
            }
            voteRepository.deleteByReportId(report.getId());
            reportRepository.delete(report);
        }

        userRepository.delete(user);
    }

    private void createAndSendCode(User user, CodeType type){
        verificationCodeRepository.deleteByUserAndType(user,type);

        String code = String.format("%06d", secureRandom.nextInt(1_000_000));
        VerificationCode vc = new VerificationCode();
        vc.setUser(user);
        vc.setCode(code);
        vc.setType(type);
        vc.setExpiresAt(LocalDateTime.now().plusMinutes(10));
        vc.setUsed(false);

        verificationCodeRepository.save(vc);
        emailService.sendVerificationCode(user.getEmail(), code, type);
    }

    private VerificationCode validateCode(User user, String rawCode, CodeType type){
        if (rawCode == null || rawCode.isBlank()){
            throw new IllegalArgumentException("Wpisz 6-cyfrowy kod weryfikacyjny");
        }
        VerificationCode vc = verificationCodeRepository
                .findTopByUserAndTypeAndUsedFalseOrderByExpiresAtDesc(user,type)
                .orElseThrow(() -> new IllegalArgumentException("Brak aktywnego kodu. Wyślij nowy kod."));

        if (vc.getExpiresAt().isBefore(LocalDateTime.now())){
            throw new IllegalArgumentException("Kod wygasł. Wyślij nowy kod.");
        }
        if (!vc.getCode().equals(rawCode.trim())){
            throw new IllegalArgumentException("Nieprawidłowy kod weryfikacyjny");
        }
        return vc;
    }

    private void validatePasswordStrength(String password){
        if (password == null || password.length() < 8){
            throw new IllegalArgumentException("Hasło musi mieć co najmniej 8 znaków");
        }
        if (!password.matches(".*[^a-zA-Z0-9].*")){
            throw new IllegalArgumentException("Hasło musi zawierać co najmniej 1 znak specjalny");
        }
    }

    private String normalizeEmail(String email) {
        if (email == null) return "";
        return email.trim().toLowerCase();
    }
}
