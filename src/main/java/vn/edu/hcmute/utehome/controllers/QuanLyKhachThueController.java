package vn.edu.hcmute.utehome.controllers;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import vn.edu.hcmute.utehome.entity.GioiTinh;
import vn.edu.hcmute.utehome.entity.KhachThue;
import vn.edu.hcmute.utehome.entity.User;
import vn.edu.hcmute.utehome.security.NguoiDung;
import vn.edu.hcmute.utehome.services.KhachThueService;

/** Chủ trọ quản lý hồ sơ khách thuê và tạo tài khoản cho khách. */
@Controller
@RequestMapping("/chu-tro/khach-thue")
@RequiredArgsConstructor
public class QuanLyKhachThueController {
    private final KhachThueService khachThueService;

    @GetMapping
    public String ds(@AuthenticationPrincipal NguoiDung nd, Model model) {
        model.addAttribute("dsKhachThue", khachThueService.dsCuaChuTro(nd.getId()));
        return "chu-tro/khach-thue/list";
    }

    @GetMapping("/moi")
    public String moi(Model model) {
        model.addAttribute("khach", new KhachThue());
        return napForm(model);
    }

    @GetMapping("/{id}/sua")
    public String sua(@PathVariable Long id, @AuthenticationPrincipal NguoiDung nd, Model model) {
        model.addAttribute("khach", khachThueService.lay(id, nd.getId()));
        return napForm(model);
    }

    @PostMapping
    public String luu(@Valid @ModelAttribute("khach") KhachThue khach, BindingResult br,
            @AuthenticationPrincipal NguoiDung nd, Model model, RedirectAttributes ra) {
        if (br.hasErrors()) {
            return napForm(model);
        }
        KhachThue daLuu;
        try {
            daLuu = khachThueService.luu(khach, nd.getId());
        } catch (IllegalStateException e) {
            model.addAttribute("error", e.getMessage());
            return napForm(model);
        }
        ra.addFlashAttribute("success", "Đã lưu khách thuê " + daLuu.getHoTen());
        return "redirect:/chu-tro/khach-thue/" + daLuu.getId() + "/sua";
    }

    @PostMapping("/{id}/xoa")
    public String xoa(@PathVariable Long id, @AuthenticationPrincipal NguoiDung nd, RedirectAttributes ra) {
        try {
            khachThueService.xoa(id, nd.getId());
            ra.addFlashAttribute("success", "Đã xóa khách thuê");
        } catch (IllegalStateException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/chu-tro/khach-thue";
    }

    @PostMapping("/{id}/tai-khoan")
    public String taoTaiKhoan(@PathVariable Long id, @RequestParam String username, @RequestParam String matKhau,
            @AuthenticationPrincipal NguoiDung nd, RedirectAttributes ra) {
        try {
            User user = khachThueService.taoTaiKhoan(id, nd.getId(), username, matKhau);
            ra.addFlashAttribute("success", "Đã tạo tài khoản " + user.getUsername() + ", hãy gửi mật khẩu cho khách");
        } catch (IllegalStateException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/chu-tro/khach-thue/" + id + "/sua";
    }

    private String napForm(Model model) {
        model.addAttribute("dsGioiTinh", GioiTinh.values());
        return "chu-tro/khach-thue/form";
    }
}
