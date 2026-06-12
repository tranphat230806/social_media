package Mxh.example.demo.repository;

import Mxh.example.demo.models.Post;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PostRepository extends JpaRepository<Post, String> {

    // Lấy bài viết CỦA NGƯỜI KHÁC, sắp xếp mới nhất
    List<Post> findByUserIdNotOrderByCreatedAtDesc(String userId);

    // Lấy bài viết CỦA CHÍNH MÌNH, sắp xếp mới nhất
    List<Post> findByUserIdOrderByCreatedAtDesc(String userId);
}