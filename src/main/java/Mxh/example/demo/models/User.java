package Mxh.example.demo.models;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "users")
@Data // Lombok tự động tạo Getter/Setter
public class User {
    @Id
    private String id;
    private String username;
    private String password;
    private Boolean bot;
    private Integer followersCount;
    private Integer followingCount;
    private Integer statusesCount;
    private String createdAt;
}