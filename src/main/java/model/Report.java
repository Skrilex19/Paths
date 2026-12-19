package model;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.locationtech.jts.geom.Point;

import java.time.LocalDateTime;

@Entity
@Table(name = "reports")
public class Report {

    @Id
    @Column(name = "report_id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @Column(columnDefinition = "geometry(Point,4326)", nullable = false)
    private Point location;

    @Column(nullable = false, length = 255)
    private String description;

    @Column(name= "image_url", columnDefinition = "TEXT")
    private String imageUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReportStatus status;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "expires_at")
    private LocalDateTime expiresAt;

    @Column(name = "location_name", length = 120)
    private String locationName;

    public Report(){};
    public Report(Long id, User user, Category category, Point location, String description, String imageUrl, ReportStatus status, LocalDateTime createdAt){
        this.id = id;
        this.user = user;
        this.category = category;
        this.location = location;
        this.description = description;
        this.imageUrl = imageUrl;
        this.status = status;
        this.createdAt = createdAt;
    }
    @PrePersist
    protected void onCreate(){
        this.createdAt = LocalDateTime.now();
    }
    public Long getId(){
        return id;
    }
    public void setLocation(Point location){
        this.location = location;
    }
    public Point getLocation(){
        return location;
    }
    public void setDescription(String description){
        this.description = description;
    }
    public String getDescription(){
        return description;
    }
    public void setImageUrl(String imageUrl){
        this.imageUrl = imageUrl;
    }
    public String getImageUrl(){
        return imageUrl;
    }
    public void setStatus(ReportStatus status){
        this.status = status;
    }
    public ReportStatus getStatus(){
        return status;
    }
    public LocalDateTime getCreatedAt(){
        return createdAt;
    }
    public void setUser(User user){
        this.user = user;
    }
    public User getUser(){
        return user;
    }
    public void setCategory(Category category){
        this.category = category;
    }
    public Category getCategory(){
        return category;
    }
    public void setExpiresAt(LocalDateTime expiresAt){ this.expiresAt = expiresAt;}
    public LocalDateTime getExpiresAt(){ return expiresAt;}
    public String getLocationName() { return locationName;}
    public void setLocationName(String locationName) { this.locationName = locationName;}
}
