package vn.edu.hcmute.utehome.controllers;

import java.time.LocalDate;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
<<<<<<< HEAD
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import lombok.RequiredArgsConstructor;
import vn.edu.hcmute.utehome.entity.LoaiYeuCau;
=======
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import lombok.RequiredArgsConstructor;
>>>>>>> f4203a5c99135162978d682980ab9e89fac94bf5
import vn.edu.hcmute.utehome.security.NguoiDung;
import vn.edu.hcmute.utehome.services.ChiSoService;
import vn.edu.hcmute.utehome.services.HoaDonService;
import vn.edu.hcmute.utehome.services.HopDongService;
<<<<<<< HEAD
import vn.edu.hcmute.utehome.services.KhachThueService;
import vn.edu.hcmute.utehome.services.YeuCauService;
=======
>>>>>>> f4203a5c99135162978d682980ab9e89fac94bf5

/** Trang của khách thuê: hợp đồng, hóa đơn, nhập chỉ số. Chỉ thấy dữ liệu của mình (BR-Q2). */
@Controller
@RequestMapping("/khach-thue")
@RequiredArgsConstructor
public class KhachThueController {
    private final HopDongService hopDongService;
    private final HoaDonService hoaDonService;
    private final ChiSoService chiSoService;
<<<<<<< HEAD
    private final KhachThueService khachThueService;
    private final YeuCauService yeuCauService;

    /** Thông tin cá nhân + yêu cầu + diện ưu tiên. */
    @GetMapping("/thong-tin")
    public String thongTin(@AuthenticationPrincipal NguoiDung nd, Model model) {
        model.addAttribute("khach", khachThueService.layTheoTaiKhoan(nd.getId()));
        model.addAttribute("dsYeuCau", yeuCauService.dsCuaKhach(nd.getId()));
        model.addAttribute("dsLoaiYeuCau", LoaiYeuCau.values());
        return "khach-thue/thong-tin";
    }

    @PostMapping("/thong-tin/xac-nhan")
    public String xacNhanThongTin(@AuthenticationPrincipal NguoiDung nd, RedirectAttributes ra) {
        khachThueService.xacNhanThongTin(nd.getId());
        ra.addFlashAttribute("success", "Đã xác nhận thông tin cá nhân");
        return "redirect:/khach-thue/thong-tin";
    }

    @PostMapping("/yeu-cau")
    public String guiYeuCau(@RequestParam(required = false) LoaiYeuCau loai, @RequestParam String noiDung,
            @AuthenticationPrincipal NguoiDung nd, RedirectAttributes ra) {
        try {
            yeuCauService.gui(nd.getId(), loai, noiDung);
            ra.addFlashAttribute("success", "Đã gửi yêu cầu cho chủ trọ");
        } catch (IllegalStateException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/khach-thue/thong-tin";
    }

    @PostMapping("/uu-tien")
    public String khaiBaoUuTien(@RequestParam String dienUuTien, @RequestParam(required = false) MultipartFile minhChung,
            @AuthenticationPrincipal NguoiDung nd, RedirectAttributes ra) {
        try {
            khachThueService.khaiBaoUuTien(nd.getId(), dienUuTien, minhChung);
            ra.addFlashAttribute("success", "Đã gửi diện ưu tiên, chờ admin duyệt");
        } catch (IllegalStateException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/khach-thue/thong-tin";
    }
=======
>>>>>>> f4203a5c99135162978d682980ab9e89fac94bf5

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
