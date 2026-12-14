package vn.edu.hcmute.utehome.controllers;

import java.time.LocalDate;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import lombok.RequiredArgsConstructor;
import vn.edu.hcmute.utehome.security.NguoiDung;
import vn.edu.hcmute.utehome.services.ChiSoService;
import vn.edu.hcmute.utehome.services.HoaDonService;
import vn.edu.hcmute.utehome.services.HopDongService;

/** Trang của khách thuê: hợp đồng, hóa đơn, nhập chỉ số. Chỉ thấy dữ liệu của mình (BR-Q2). */
@Controller
@RequestMapping("/khach-thue")
@RequiredArgsConstructor
public class KhachThueController {
    private final HopDongService hopDongService;
    private final HoaDonService hoaDonService;
    private final ChiSoService chiSoService;

    @GetMapping("/hop-dong")
    public String dsHopDong(@AuthenticationPrincipal NguoiDung nd, Model model) {
        model.addAttribute("dsHopDong", hopDongService.dsCuaKhach(nd.getId()));
        model.addAttribute("thang", LocalDate.now().getMonthValue());
        model.addAttribute("nam", LocalDate.now().getYear());
        return "khach-thue/hop-dong";
    }

    @PostMapping("/hop-dong/{id}/xac-nhan")
    public String xacNhan(@PathVariable Long id, @AuthenticationPrincipal NguoiDung nd, RedirectAttributes ra) {
        try {
            hopDongService.xacNhanKhach(id, nd.getId());
            ra.addFlashAttribute("success", "Đã xác nhận hợp đồng");
        } catch (IllegalStateException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/khach-thue/hop-dong";
    }

    @PostMapping("/hop-dong/{id}/chi-so")
    public String nhapChiSo(@PathVariable Long id, @RequestParam int thang, @RequestParam int nam,
            @RequestParam int dienMoi, @RequestParam int nuocMoi,
            @AuthenticationPrincipal NguoiDung nd, RedirectAttributes ra) {
        try {
            chiSoService.nhapCuaKhach(id, nd.getId(), thang, nam, dienMoi, nuocMoi);
            ra.addFlashAttribute("success", "Đã gửi chỉ số tháng " + thang + "/" + nam + ", chờ chủ trọ duyệt");
        } catch (IllegalStateException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/khach-thue/hop-dong";
    }

    @GetMapping("/hoa-don")
    public String dsHoaDon(@AuthenticationPrincipal NguoiDung nd, Model model) {
        model.addAttribute("dsHoaDon", hoaDonService.dsCuaKhach(nd.getId()));
        return "khach-thue/hoa-don";
    }
}
