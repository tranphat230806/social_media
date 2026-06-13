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

    private void addSessionAttributesToModel(HttpSession session, Model model) {
        Object liked = session.getAttribute("LIKED_POSTS");
        if (liked == null) {
            liked = new java.util.ArrayList<String>();
            session.setAttribute("LIKED_POSTS", liked);
        }
        Object saved = session.getAttribute("SAVED_POSTS");
        if (saved == null) {
            saved = new java.util.ArrayList<String>();
            session.setAttribute("SAVED_POSTS", saved);
        }
        Object reposted = session.getAttribute("REPOSTED_POSTS");
        if (reposted == null) {
            reposted = new java.util.ArrayList<String>();
            session.setAttribute("REPOSTED_POSTS", reposted);
        }
        model.addAttribute("likedPostIds", liked);
        model.addAttribute("savedPostIds", saved);
        model.addAttribute("repostedPostIds", reposted);
    }

    @GetMapping("/")
    public String dashboard(HttpSession session, Model model) {
        String userId = (String) session.getAttribute("USER_ID");
        if (userId == null)
            return "redirect:/login"; // Chưa đăng nhập thì đuổi ra login

        List<Post> otherPeoplesPosts = postRepository.findByUserIdNotOrderByCreatedAtDesc(userId);
        User me = userRepository.findById(userId).orElse(null);
        model.addAttribute("posts", otherPeoplesPosts);
        model.addAttribute("currentUser", me);
        addSessionAttributesToModel(session, model);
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
        addSessionAttributesToModel(session, model);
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
        addSessionAttributesToModel(session, model);
        return "profile";
    }

    @PostMapping("/post")
    public String createPost(@RequestParam String content, 
                             @RequestParam(value = "image", required = false) org.springframework.web.multipart.MultipartFile image,
                             HttpSession session) {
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

        // Upload image
        if (image != null && !image.isEmpty()) {
            try {
                String fileName = System.currentTimeMillis() + "_" + image.getOriginalFilename().replaceAll("\\s+", "_");
                String rootPath = new java.io.File(".").getAbsolutePath();
                if (rootPath.endsWith(".")) {
                    rootPath = rootPath.substring(0, rootPath.length() - 1);
                }

                // Save to src folder
                java.io.File srcDir = new java.io.File(rootPath + "src/main/resources/static/uploads");
                if (!srcDir.exists()) {
                    srcDir.mkdirs();
                }
                java.io.File srcFile = new java.io.File(srcDir, fileName);
                image.transferTo(srcFile);

                // Save to target classes folder
                java.io.File targetDir = new java.io.File(rootPath + "target/classes/static/uploads");
                if (!targetDir.exists()) {
                    targetDir.mkdirs();
                }
                java.io.File targetFile = new java.io.File(targetDir, fileName);
                java.nio.file.Files.copy(srcFile.toPath(), targetFile.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);

                newPost.setImageUrl("/uploads/" + fileName);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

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
    public String likePost(@org.springframework.web.bind.annotation.PathVariable String id, HttpSession session) {
        Post post = postRepository.findById(id).orElse(null);
        if (post != null) {
            java.util.List<String> likedPosts = (java.util.List<String>) session.getAttribute("LIKED_POSTS");
            if (likedPosts == null) {
                likedPosts = new java.util.ArrayList<>();
            }
            int change = 0;
            if (likedPosts.contains(id)) {
                likedPosts.remove(id);
                change = -1;
            } else {
                likedPosts.add(id);
                change = 1;
            }
            session.setAttribute("LIKED_POSTS", likedPosts);

            int currentCount = post.getFavouritesCount() != null ? post.getFavouritesCount() : 0;
            int newCount = Math.max(0, currentCount + change);
            post.setFavouritesCount(newCount);
            postRepository.save(post);
            return newCount + "|" + likedPosts.contains(id);
        }
        return "0|false";
    }

    @PostMapping("/api/post/{id}/repost")
    @org.springframework.web.bind.annotation.ResponseBody
    public String repostPost(@org.springframework.web.bind.annotation.PathVariable String id, HttpSession session) {
        Post post = postRepository.findById(id).orElse(null);
        if (post != null) {
            java.util.List<String> repostedPosts = (java.util.List<String>) session.getAttribute("REPOSTED_POSTS");
            if (repostedPosts == null) {
                repostedPosts = new java.util.ArrayList<>();
            }
            int change = 0;
            if (repostedPosts.contains(id)) {
                repostedPosts.remove(id);
                change = -1;
            } else {
                repostedPosts.add(id);
                change = 1;
            }
            session.setAttribute("REPOSTED_POSTS", repostedPosts);

            int currentCount = post.getReblogsCount() != null ? post.getReblogsCount() : 0;
            int newCount = Math.max(0, currentCount + change);
            post.setReblogsCount(newCount);
            postRepository.save(post);
            return newCount + "|" + repostedPosts.contains(id);
        }
        return "0|false";
    }

    @PostMapping("/api/post/{id}/save")
    @org.springframework.web.bind.annotation.ResponseBody
    public String savePost(@org.springframework.web.bind.annotation.PathVariable String id, HttpSession session) {
        Post post = postRepository.findById(id).orElse(null);
        if (post != null) {
            java.util.List<String> savedPosts = (java.util.List<String>) session.getAttribute("SAVED_POSTS");
            if (savedPosts == null) {
                savedPosts = new java.util.ArrayList<>();
            }
            int change = 0;
            if (savedPosts.contains(id)) {
                savedPosts.remove(id);
                change = -1;
            } else {
                savedPosts.add(id);
                change = 1;
            }
            session.setAttribute("SAVED_POSTS", savedPosts);

            int currentCount = post.getRepliesCount() != null ? post.getRepliesCount() : 0;
            int newCount = Math.max(0, currentCount + change);
            post.setRepliesCount(newCount);
            postRepository.save(post);
            return newCount + "|" + savedPosts.contains(id);
        }
        return "0|false";
    }
}