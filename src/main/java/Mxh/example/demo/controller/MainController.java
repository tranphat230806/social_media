package Mxh.example.demo.controller;

import Mxh.example.demo.models.Post;
import Mxh.example.demo.models.User;
import Mxh.example.demo.repository.PostRepository;
import Mxh.example.demo.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Controller
public class MainController {

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/")
    public String dashboard(HttpSession session, Model model) {
        String userId = (String) session.getAttribute("USER_ID");
        if (userId == null)
            return "redirect:/login"; // Chưa đăng nhập thì đuổi ra login

        List<Post> otherPeoplesPosts = postRepository.findByUserIdNotOrderByCreatedAtDesc(userId);
        model.addAttribute("posts", otherPeoplesPosts);
        return "dashboard";
    }

    @GetMapping("/profile")
    public String profile(HttpSession session, Model model) {
        String userId = (String) session.getAttribute("USER_ID");
        if (userId == null)
            return "redirect:/login";

        List<Post> myPosts = postRepository.findByUserIdOrderByCreatedAtDesc(userId);
        User me = userRepository.findById(userId).orElse(null);

        model.addAttribute("posts", myPosts);
        model.addAttribute("user", me);
        return "profile";
    }

    @GetMapping("/profile/{id}")
    public String viewUserProfile(@org.springframework.web.bind.annotation.PathVariable String id, HttpSession session,
            Model model) {
        String currentUserId = (String) session.getAttribute("USER_ID");
        if (currentUserId == null)
            return "redirect:/login";

        if (id.equals(currentUserId)) {
            return "redirect:/profile";
        }

        List<Post> userPosts = postRepository.findByUserIdOrderByCreatedAtDesc(id);
        User user = userRepository.findById(id).orElse(null);

        if (user == null) {
            return "redirect:/"; // user not found
        }

        model.addAttribute("posts", userPosts);
        model.addAttribute("user", user);
        return "profile";
    }

    @PostMapping("/post")
    public String createPost(@RequestParam String content, HttpSession session) {
        String userId = (String) session.getAttribute("USER_ID");
        if (userId == null)
            return "redirect:/login";

        // 1. Tạo bài viết mới
        Post newPost = new Post();
        // Giả lập ID dạng 18 chữ số (bắt đầu bằng 1167)
        newPost.setId("1167" + System.currentTimeMillis());
        newPost.setUserId(userId);
        newPost.setContent(content);
        newPost.setRepliesCount(0);
        newPost.setReblogsCount(0);
        newPost.setFavouritesCount(0);

        // Format thời gian chuẩn với database
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss+00:00");
        newPost.setCreatedAt(LocalDateTime.now().format(formatter));

        postRepository.save(newPost); // Lưu bài vào bảng posts

        // 2. Cập nhật tăng số lượng bài viết của User lên 1
        User user = userRepository.findById(userId).orElse(null);
        if (user != null) {
            user.setStatusesCount(user.getStatusesCount() + 1);
            userRepository.save(user); // Lưu lại thông tin user
        }

        // Chuyển hướng về trang cá nhân để user thấy bài vừa đăng
        return "redirect:/profile";
    }

    @PostMapping("/api/post/{id}/like")
    @org.springframework.web.bind.annotation.ResponseBody
    public String likePost(@org.springframework.web.bind.annotation.PathVariable String id) {
        Post post = postRepository.findById(id).orElse(null);
        if (post != null) {
            post.setFavouritesCount((post.getFavouritesCount() != null ? post.getFavouritesCount() : 0) + 1);
            postRepository.save(post);
            return String.valueOf(post.getFavouritesCount());
        }
        return "0";
    }

    @PostMapping("/api/post/{id}/repost")
    @org.springframework.web.bind.annotation.ResponseBody
    public String repostPost(@org.springframework.web.bind.annotation.PathVariable String id) {
        Post post = postRepository.findById(id).orElse(null);
        if (post != null) {
            post.setReblogsCount((post.getReblogsCount() != null ? post.getReblogsCount() : 0) + 1);
            postRepository.save(post);
            return String.valueOf(post.getReblogsCount());
        }
        return "0";
    }

    @PostMapping("/api/post/{id}/save")
    @org.springframework.web.bind.annotation.ResponseBody
    public String savePost(@org.springframework.web.bind.annotation.PathVariable String id) {
        Post post = postRepository.findById(id).orElse(null);
        if (post != null) {
            post.setRepliesCount((post.getRepliesCount() != null ? post.getRepliesCount() : 0) + 1);
            postRepository.save(post);
            return String.valueOf(post.getRepliesCount());
        }
        return "0";
    }
}