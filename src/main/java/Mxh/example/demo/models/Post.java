package Mxh.example.demo.models;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "posts")
@Data
public class Post {
    @Id
    private String id;

    @Column(name = "user_id")
    private String userId;

    private String createdAt;
    private String content;
    private Integer repliesCount;
    private Integer reblogsCount;
    private Integer favouritesCount;

    @Column(name = "image_url")
    private String imageUrl;

    // Liên kết với bảng User để lấy username ra hiển thị
    @ManyToOne
    @JoinColumn(name = "user_id", insertable = false, updatable = false)
    private User user;
}