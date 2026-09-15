package model;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "votes")
public class Vote {

    @Id
    @Column(name = "vote_id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne
    @JoinColumn(name = "report_id", nullable = false)
    private Report report;

    @Column(name ="is_confirmed", nullable = false)
    private boolean isConfirmed;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    public Vote (){}

    public Vote (Long id,User user, Report report, boolean isConfirmed, LocalDateTime createdAt) {
        this.id = id;
        this.user = user;
        this.report = report;
        this.isConfirmed = isConfirmed;
        this.createdAt = createdAt;
    }

    public Long getId(){
        return id;
    }
    public void setIsConfirmed (boolean isConfirmed){
        this.isConfirmed = isConfirmed;
    }
    public boolean getIsConfirmed(){
        return isConfirmed;
    }
    public LocalDateTime getCreatedAt(){
        return createdAt;
    }
    public void SetUser(User user){
        this.user = user;
    }
    public User getUser(){
        return user;
    }
    public void SetReport(Report report){
        this.report = report;
    }
    public Report getReport(){
        return report;
    }
}
