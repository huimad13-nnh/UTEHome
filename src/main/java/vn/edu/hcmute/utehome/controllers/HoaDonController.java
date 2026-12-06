package vn.edu.hcmute.utehome.controllers;

import java.time.LocalDate;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import vn.edu.hcmute.utehome.entity.HoaDon;
import vn.edu.hcmute.utehome.security.NguoiDung;
import vn.edu.hcmute.utehome.services.HoaDonService;
import vn.edu.hcmute.utehome.services.HopDongService;

@Controller
@RequestMapping("/chu-tro/hoa-don")
@RequiredArgsConstructor
public class HoaDonController {

    private final HoaDonService hoaDonService;
    private final HopDongService hopDongService;

    @GetMapping
    public String ds(@AuthenticationPrincipal NguoiDung nd, Model model) {
        model.addAttribute("dsHoaDon", hoaDonService.dsCuaChuTro(nd.getId()));
        return "chu-tro/hoa-don/list";
    }

    @GetMapping("/moi")
    public String form(@AuthenticationPrincipal NguoiDung nd, Model model) {
        HoaDon hoaDon = new HoaDon();
        hoaDon.setThang(LocalDate.now().getMonthValue());
        hoaDon.setNam(LocalDate.now().getYear());
        model.addAttribute("hoaDon", hoaDon);
        return napForm(model, nd, null);
    }

    @PostMapping
    public String lap(@Valid @ModelAttribute("hoaDon") HoaDon hoaDon, BindingResult br,
            @RequestParam Long hopDongId, @AuthenticationPrincipal NguoiDung nd,
            Model model, RedirectAttributes ra) {
        if (br.hasErrors()) {
            return napForm(model, nd, hopDongId);
        }
        try {
            hoaDonService.lap(hoaDon, hopDongId, nd.getId());
        } catch (IllegalStateException e) {
            model.addAttribute("error", e.getMessage());
            return napForm(model, nd, hopDongId);
        }
        ra.addFlashAttribute("success", "Đã lập hóa đơn");
        return "redirect:/chu-tro/hoa-don";
    }

    @PostMapping("/{id}/thanh-toan")
    public String thanhToan(@PathVariable Long id, @AuthenticationPrincipal NguoiDung nd, RedirectAttributes ra) {
        hoaDonService.thanhToan(id, nd.getId());
        ra.addFlashAttribute("success", "Đã ghi nhận thanh toán");
        return "redirect:/chu-tro/hoa-don";
    }

    private String napForm(Model model, NguoiDung nd, Long hopDongId) {
        model.addAttribute("dsHopDong", hopDongService.dsCuaChuTro(nd.getId()));
        model.addAttribute("hopDongId", hopDongId);
        return "chu-tro/hoa-don/form";
    }
}
