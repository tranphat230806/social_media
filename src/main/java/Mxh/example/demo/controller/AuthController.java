package Mxh.example.demo.controller;


import Mxh.example.demo.models.User;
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

@Controller
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    // HIỂN THỊ TRANG ĐĂNG NHẬP
    @GetMapping("/login")
    public String showLoginPage() {
        return "login";
    }

    // XỬ LÝ ĐĂNG NHẬP
    @PostMapping("/login")
    public String processLogin(@RequestParam String username,
                               @RequestParam String password,
                               HttpSession session, Model model) {
        User user = userRepository.findByUsername(username);

        // Lưu ý: Đang check password dạng text thuần để demo nhanh
        if (user != null && password.equals(user.getPassword())) {
            // Lưu ID người dùng vào Session
            session.setAttribute("USER_ID", user.getId());
            return "redirect:/"; // Đăng nhập thành công, về trang chủ
        }

        model.addAttribute("error", "Sai tài khoản hoặc mật khẩu!");
        return "login";
    }

    // HIỂN THỊ TRANG ĐĂNG KÝ
    @GetMapping("/register")
    public String showRegisterPage() {
        return "register";
    }

    // XỬ LÝ ĐĂNG KÝ
    @PostMapping("/register")
    public String processRegister(@RequestParam String username,
                                  @RequestParam String password,
                                  Model model) {
        if (userRepository.findByUsername(username) != null) {
            model.addAttribute("error", "Tên đăng nhập đã tồn tại!");
            return "register";
        }

        User newUser = new User();
        // Tạo ID giả lập giống format của bạn (18 số)
        newUser.setId("116" + System.currentTimeMillis());
        newUser.setUsername(username);
        newUser.setPassword(password); // Thực tế cần mã hóa Hash
        newUser.setBot(false);
        newUser.setFollowersCount(0);
        newUser.setFollowingCount(0);
        newUser.setStatusesCount(0);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss+00:00");
        newUser.setCreatedAt(LocalDateTime.now().format(formatter));

        userRepository.save(newUser);
        return "redirect:/login?registered=true";
    }

    // ĐĂNG XUẤT
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate(); // Xóa session
        return "redirect:/login";
    }
}