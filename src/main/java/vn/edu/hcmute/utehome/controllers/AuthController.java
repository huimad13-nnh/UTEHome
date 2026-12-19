package vn.edu.hcmute.utehome.controllers;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import vn.edu.hcmute.utehome.security.NguoiDung;

@Controller
public class AuthController {

    /** Trang đăng nhập riêng; đã đăng nhập thì về trang chủ. POST /login do Spring Security xử lý. */
    @GetMapping("/login")
    public String dangNhap(@AuthenticationPrincipal NguoiDung nd) {
        return nd != null ? "redirect:/" : "auth/login";
    }
}
