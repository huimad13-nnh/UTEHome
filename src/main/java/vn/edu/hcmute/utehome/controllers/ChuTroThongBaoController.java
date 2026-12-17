package vn.edu.hcmute.utehome.controllers;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import lombok.RequiredArgsConstructor;
import vn.edu.hcmute.utehome.security.NguoiDung;
import vn.edu.hcmute.utehome.services.NhaTroService;
import vn.edu.hcmute.utehome.services.ThongBaoService;

/** Chủ trọ gửi thông báo cho khách thuê. */
@Controller
@RequestMapping("/chu-tro/thong-bao")
@RequiredArgsConstructor
public class ChuTroThongBaoController {
    private final ThongBaoService thongBaoService;
    private final NhaTroService nhaTroService;

    @GetMapping
    public String form(@AuthenticationPrincipal NguoiDung nd, Model model) {
        model.addAttribute("dsKhach", thongBaoService.dsKhachNhanDuoc(nd.getId()));
        model.addAttribute("dsNhaTro", nhaTroService.dsCuaChuTro(nd.getId()));
        model.addAttribute("dsDaGui", thongBaoService.dsDaGui(nd.getId()));
        return "chu-tro/thong-bao";
    }

    @PostMapping
    public String gui(@RequestParam(required = false) Long khachThueId, @RequestParam(required = false) Long nhaTroId,
            @RequestParam String tieuDe, @RequestParam String noiDung,
            @AuthenticationPrincipal NguoiDung nd, RedirectAttributes ra) {
        try {
            int soNguoi = thongBaoService.guiTuChuTro(nd.getId(), khachThueId, nhaTroId, tieuDe, noiDung);
            ra.addFlashAttribute("success", "Đã gửi thông báo cho " + soNguoi + " khách");
        } catch (IllegalStateException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/chu-tro/thong-bao";
    }
}
