package service;

import model.CodeType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {
    private final JavaMailSender mailSender;

    @Value("${spring.mail.username:}")
    private String fromEmail;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendVerificationCode(String toEmail, String code, CodeType type){
        String subject;
        String body;

        switch (type) {
            case LOGIN_2FA -> {
                subject = "Paths - Kod weryfikacyjny logowania (2FA)";
                body = "Cześć!\n\nTwój jednorazowy kod do zalogowania się w aplikacji Paths to:\n\n"
                        + code + "\n\n Kod jest ważny przez 10 minut. \n";
            }
            case EMAIL_VERIFICATION -> {
                subject = "Paths - Aktywacja konta";
                body = "Cześć!\n\nDziękujemy za rejestrację w aplikacji Paths.\n"
                        + "Aby aktywować swoje konto, wpisz poniższy 6-cyfrowy kod: \n\n"
                        + code + "\n\nKod jest ważny przez 10 minut.";
            }
            case PASSWORD_CHANGE -> {
                subject = "Paths - potwierdzenie zmiany hasła";
                body = "Cześć!\n\nAby potwierdzić zmianę hasła na koncie z aktywnym 2FA, wpisz ponizszy kod:\n\n"
                        + code + "\n\nKod jest ważny przez 10 minut.";
            }
            case TOGGLE_2FA -> {
                subject = "Paths - Potwierdzenie Zmiany ustawień 2FA";
                body = "Cześć!\n\nAby potwierdzić zmianę ustawień dwuetapowego logowania (2FA), wpisz poniższy 6-cyfrowy kod:\n\n"
                        + code + "\n\nKod jest ważny przez 10 minut.";
            }
            default -> {
                subject = "Paths - Resetowanie hasła";
                body = "Cześć!\n\n Otrzymaliśmy prośbę o zresetowanie hasła do Twojego konta w aplikacji Paths. \n"
                        + "Twój jednorazowy kod resetujący to:\n\n"
                        + code + "\n\n Kod jest ważny przez 10 minut. \n";
            }
        }
        System.out.println("=== [Email " + type + " ] Do: " + toEmail + " | KOD: " + code + "===");
        if (toEmail == null || toEmail.endsWith(".test") || toEmail.endsWith(".local")
            || toEmail.equalsIgnoreCase("test@test.com") || toEmail.equalsIgnoreCase("test@test")){
            System.out.println("=== [KONTO TESTOWE] Pominięto wysyłkę SMTP do: " + toEmail + " ===");
            return;
        }
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            if (fromEmail != null && !fromEmail.isBlank()){
                message.setFrom(fromEmail);
            }
            message.setTo(toEmail);
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);
        } catch (Exception e){
            System.err.println("Nie udało się wysłać maila SMTP (kod został wypisany powyżej w konsoli): " + e.getMessage());
        }
    }
}
