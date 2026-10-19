package model;
import jakarta.persistence.*;

@Entity
@Table(name = "categories")
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "category_id")
    private Long id;

    @Column(nullable = false, unique = true, length = 255)
    private String name;

    @Column(nullable = false, length = 255)
    private String description;

    @Column(name = "expiration_hours", nullable = false)
    private int expirationHours;

    @Column(name = "radius_meters", nullable = false)
    private int radius;

    public Category(){

    }

    public Category(Long id, String name, String desc, int expiration_hours, int radius){
        this.id = id;
        this.name = name;
        this.description = desc;
        this.expirationHours = expiration_hours;
        this.radius = radius;
    }

    public Long getId(){
        return id;
    }
    public void setName(String name){
        this.name = name;
    }
    public String getName(){
        return name;
    }
    public void setDescription(String description){
        this.description = description;
    }
    public String getDescription(){
        return description;
    }
    public void setExpirationHours(int expirationHours){
        this.expirationHours = expirationHours;
    }
    public int getExpirationHours(){
        return expirationHours;
    }
    public void setRadius(int radius){
        this.radius = radius;
    }
    public int getRadius(){
        return radius;
    }
}
