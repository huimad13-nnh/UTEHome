package vn.edu.hcmute.utehome.controllers;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import lombok.RequiredArgsConstructor;
import vn.edu.hcmute.utehome.security.NguoiDung;
import vn.edu.hcmute.utehome.services.ThongBaoService;

/** Hộp thông báo của mọi người dùng đã đăng nhập. */
@Controller
@RequestMapping("/thong-bao")
@RequiredArgsConstructor
public class ThongBaoController {
    private final ThongBaoService thongBaoService;

    @GetMapping
    public String ds(@AuthenticationPrincipal NguoiDung nd, Model model) {
        model.addAttribute("dsThongBao", thongBaoService.dsCuaToi(nd.getId()));
        return "thong-bao";
    }

    @PostMapping("/{id}/da-doc")
    public String daDoc(@PathVariable Long id, @AuthenticationPrincipal NguoiDung nd) {
        thongBaoService.danhDauDaDoc(id, nd.getId());
        return "redirect:/thong-bao";
    }

    @PostMapping("/da-doc-tat-ca")
    public String daDocTatCa(@AuthenticationPrincipal NguoiDung nd) {
        thongBaoService.danhDauDaDocTatCa(nd.getId());
        return "redirect:/thong-bao";
    }
}
