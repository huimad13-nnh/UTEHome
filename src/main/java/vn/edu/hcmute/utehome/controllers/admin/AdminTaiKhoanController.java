package vn.edu.hcmute.utehome.controllers.admin;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import vn.edu.hcmute.utehome.dto.TaiKhoanForm;
import vn.edu.hcmute.utehome.entity.User;
import vn.edu.hcmute.utehome.entity.VaiTro;
import vn.edu.hcmute.utehome.security.NguoiDung;
import vn.edu.hcmute.utehome.services.TaiKhoanService;

@Controller
@RequestMapping("/admin/tai-khoan")
@RequiredArgsConstructor
public class AdminTaiKhoanController {
    private final TaiKhoanService taiKhoanService;

    @GetMapping
    public String ds(@RequestParam(required = false) VaiTro vaiTro, @RequestParam(required = false) String q, Model model) {
        model.addAttribute("dsTaiKhoan", taiKhoanService.timKiem(vaiTro, q));
        model.addAttribute("dsVaiTro", VaiTro.values());
        model.addAttribute("vaiTro", vaiTro);
        model.addAttribute("q", q);
        return "admin/tai-khoan/list";
    }

    @GetMapping("/moi")
    public String moi(Model model) {
        TaiKhoanForm form = new TaiKhoanForm();
        form.setVaiTro(VaiTro.CHU_TRO);
        model.addAttribute("form", form);
        return napForm(model);
    }

    @GetMapping("/{id}/sua")
    public String sua(@PathVariable Long id, Model model) {
        model.addAttribute("form", taiKhoanService.formTu(taiKhoanService.lay(id)));
        return napForm(model);
    }

    @PostMapping
    public String luu(@Valid @ModelAttribute("form") TaiKhoanForm form, BindingResult br, Model model,
            RedirectAttributes ra) {
        if (br.hasErrors()) {
            return napForm(model);
        }
        try {
            User u = taiKhoanService.luu(form);
            ra.addFlashAttribute("success", "Đã lưu tài khoản " + u.getUsername());
        } catch (IllegalStateException e) {
            model.addAttribute("error", e.getMessage());
            return napForm(model);
        }
        return "redirect:/admin/tai-khoan";
    }

    @PostMapping("/{id}/mat-khau")
    public String datLaiMatKhau(@PathVariable Long id, @RequestParam String matKhau, RedirectAttributes ra) {
        try {
            taiKhoanService.datLaiMatKhau(id, matKhau);
            ra.addFlashAttribute("success", "Đã đặt lại mật khẩu");
        } catch (IllegalStateException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/tai-khoan/" + id + "/sua";
    }

    @PostMapping("/{id}/trang-thai")
    public String doiTrangThai(@PathVariable Long id, @AuthenticationPrincipal NguoiDung nd, RedirectAttributes ra) {
        try {
            User u = taiKhoanService.doiTrangThai(id, nd.getId());
            ra.addFlashAttribute("success", (u.isEnabled() ? "Đã mở khóa " : "Đã khóa ") + u.getUsername());
        } catch (IllegalStateException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/tai-khoan";
    }

    @PostMapping("/{id}/xoa")
    public String xoa(@PathVariable Long id, @AuthenticationPrincipal NguoiDung nd, RedirectAttributes ra) {
        try {
            taiKhoanService.xoa(id, nd.getId());
            ra.addFlashAttribute("success", "Đã xóa tài khoản");
        } catch (IllegalStateException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/tai-khoan";
    }

    private String napForm(Model model) {
        model.addAttribute("dsVaiTro", new VaiTro[] { VaiTro.ADMIN, VaiTro.CHU_TRO });
        return "admin/tai-khoan/form";
    }
}
