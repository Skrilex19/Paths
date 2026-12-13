package model;


import jakarta.persistence.*;

import java.time.LocalDateTime;


@Entity
@Table(name = "verification_codes")
public class VerificationCode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, length = 6)
    private String code;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CodeType type;

    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;

    @Column(nullable = false)
    private boolean used = false;

    public VerificationCode() {}

    public Long getId() { return id; }

    public User getUser() { return user; }
    public void setUser(User user) {this.user = user;}

    public String getCode() { return code; }
    public void setCode(String code) {this.code = code;}

    public CodeType getType(){ return type;}
    public void setType(CodeType type) {this.type = type;}

    public LocalDateTime getExpiresAt() { return expiresAt; }
    public void setExpiresAt(LocalDateTime expiresAt) { this.expiresAt = expiresAt; }

    public boolean isUsed() {return used;}
    public void setUsed(boolean used) {this.used = used; }



}


