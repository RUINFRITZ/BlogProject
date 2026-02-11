package com.blog.controller;

import com.blog.domain.User;
import com.blog.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 인증 관련 컨트롤러
 * - 로그인, 회원가입 페이지 및 처리
 */
@Controller
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    /**
     * 로그인 페이지
     * URL: GET /login
     */
    @GetMapping("/login")
    public String loginPage(
            @RequestParam(value = "error", required = false) String error,
            @RequestParam(value = "logout", required = false) String logout,
            Model model) {
        
        if (error != null) {
            model.addAttribute("errorMsg", "아이디 또는 비밀번호가 잘못되었습니다.");
        }
        
        if (logout != null) {
            model.addAttribute("logoutMsg", "로그아웃되었습니다.");
        }
        
        return "auth/login";
    }

    /**
     * 회원가입 페이지
     * URL: GET /register
     */
    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("user", new User());
        return "auth/register";
    }

    /**
     * 회원가입 처리
     * URL: POST /register
     */
    @PostMapping("/register")
    public String registerUser(@ModelAttribute User user, Model model) {
        // 1. 사용자명 중복 확인
        if (userService.isUsernameTaken(user.getUsername())) {
            model.addAttribute("errorMsg", "이미 사용 중인 아이디입니다.");
            return "auth/register";
        }

        // 2. 비밀번호 유효성 검사
        if (user.getPassword() == null || user.getPassword().length() < 4) {
            model.addAttribute("errorMsg", "비밀번호는 4자 이상이어야 합니다.");
            return "auth/register";
        }

        // 3. 회원가입 처리
        boolean success = userService.registerUser(user);
        
        if (success) {
            return "redirect:/login?registered=true";
        } else {
            model.addAttribute("errorMsg", "회원가입 실패");
            return "auth/register";
        }
    }

}