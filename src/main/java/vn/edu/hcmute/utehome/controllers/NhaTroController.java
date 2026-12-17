package vn.edu.hcmute.utehome.controllers;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import vn.edu.hcmute.utehome.entity.NhaTro;
import vn.edu.hcmute.utehome.security.NguoiDung;
import vn.edu.hcmute.utehome.services.NhaTroService;
import vn.edu.hcmute.utehome.utils.TinhThanh;

@Controller
@RequestMapping("/chu-tro/nha-tro")
@RequiredArgsConstructor
public class NhaTroController {
    private final NhaTroService nhaTroService;

    @GetMapping
    public String ds(@AuthenticationPrincipal NguoiDung nd, Model model) {
        model.addAttribute("dsNhaTro", nhaTroService.dsCuaChuTro(nd.getId()));
        return "chu-tro/nha-tro/list";
    }

    @GetMapping("/moi")
    public String moi(Model model) {
        NhaTro nhaTro = new NhaTro();
        nhaTro.setTinhThanh("TP. Hồ Chí Minh");
        model.addAttribute("nhaTro", nhaTro);
        return napForm(model);
    }

    @GetMapping("/{id}/sua")
    public String sua(@PathVariable Long id, @AuthenticationPrincipal NguoiDung nd, Model model) {
        model.addAttribute("nhaTro", nhaTroService.lay(id, nd.getId()));
        return napForm(model);
    }

    @PostMapping
    public String luu(@Valid @ModelAttribute("nhaTro") NhaTro nhaTro, BindingResult br,
            @AuthenticationPrincipal NguoiDung nd, Model model, RedirectAttributes ra) {
        if (br.hasErrors()) {
            return napForm(model);
        }
        try {
            nhaTroService.luu(nhaTro, nd.getId());
        } catch (IllegalStateException e) {
            model.addAttribute("error", e.getMessage());
            return napForm(model);
        }
        ra.addFlashAttribute("success", "Đã lưu nhà trọ " + nhaTro.getTen());
        return "redirect:/chu-tro/nha-tro";
    }

    @PostMapping("/{id}/xoa")
    public String xoa(@PathVariable Long id, @AuthenticationPrincipal NguoiDung nd, RedirectAttributes ra) {
        try {
            nhaTroService.xoa(id, nd.getId());
            ra.addFlashAttribute("success", "Đã xóa nhà trọ");
        } catch (IllegalStateException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/chu-tro/nha-tro";
    }

    private String napForm(Model model) {
        model.addAttribute("dsTinhThanh", TinhThanh.DS);
        return "chu-tro/nha-tro/form";
    }
}
