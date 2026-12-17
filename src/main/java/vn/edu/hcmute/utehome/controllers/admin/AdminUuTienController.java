package vn.edu.hcmute.utehome.controllers.admin;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import lombok.RequiredArgsConstructor;
import vn.edu.hcmute.utehome.security.NguoiDung;
import vn.edu.hcmute.utehome.services.KhachThueService;

/** Admin duyệt diện ưu tiên (BR-KT2). */
@Controller
@RequestMapping("/admin/uu-tien")
@RequiredArgsConstructor
public class AdminUuTienController {
    private final KhachThueService khachThueService;

    @GetMapping
    public String ds(Model model) {
        model.addAttribute("dsKhach", khachThueService.dsChoDuyetUuTien());
        return "admin/uu-tien";
    }

    @PostMapping("/{id}")
    public String duyet(@PathVariable Long id, @RequestParam boolean duyet, @AuthenticationPrincipal NguoiDung nd,
            RedirectAttributes ra) {
        try {
            khachThueService.duyetUuTien(id, nd.getId(), duyet);
            ra.addFlashAttribute("success", duyet ? "Đã duyệt diện ưu tiên" : "Đã từ chối diện ưu tiên");
        } catch (IllegalStateException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/uu-tien";
    }
}
