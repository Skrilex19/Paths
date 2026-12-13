package model;
import jakarta.persistence.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

@Entity
@Table(name = "users")
public class User implements UserDetails {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Long id;

    @Column(nullable = false, unique = true, length = 255)
    private String email;

    @Column(nullable = false, length = 255)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @Column(nullable = false, unique = true, length = 50)
    private String nickname;

    @Column(name = "two_factor_enabled", columnDefinition = "boolean default false")
    private Boolean twoFactorEnabled = false;

    @Column(name = "email_Verified", columnDefinition = "boolean default true")
    private Boolean emailVerified = true;

    public User(){

    }
    public User(Long id, String email, String password, Role role){
        this.id = id;
        this.email = email;
        this.password = password;
        this.role = role;
    }
    public Long getId(){
        return id;
    }
    public void setEmail(String email){
        this.email = email;
    }
    public String getEmail(){
        return email;
    }
    public void setPassword(String password){
        this.password = password;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    public String getPassword(){
        return password;
    }

    @Override
    public String getUsername() {
        return email;
    }

    public void setRole(Role role){
        this.role = role;
    }
    public Role getRole(){
        return role;
    }

    public void setNickname(String nickname){
        this.nickname = nickname;
    }
    public String getNickname(){
        return nickname;
    }

    public boolean isTwoFactorEnabled(){
        return Boolean.TRUE.equals(twoFactorEnabled);
    }
    public void setTwoFactorEnabled(boolean twoFactorEnabled){
        this.twoFactorEnabled = twoFactorEnabled;
    }

    public boolean isEmailVerified(){
        return emailVerified == null || emailVerified;
    }
    public void setEmailVerified(boolean emailVerified){
        this.emailVerified = emailVerified;
    }

}
