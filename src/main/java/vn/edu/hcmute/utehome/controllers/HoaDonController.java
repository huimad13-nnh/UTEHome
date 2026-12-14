package vn.edu.hcmute.utehome.controllers;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import vn.edu.hcmute.utehome.dto.HoaDonForm;
import vn.edu.hcmute.utehome.entity.ChiSoDienNuoc;
import vn.edu.hcmute.utehome.entity.HopDong;
import vn.edu.hcmute.utehome.security.NguoiDung;
import vn.edu.hcmute.utehome.services.ChiSoService;
import vn.edu.hcmute.utehome.services.HoaDonService;
import vn.edu.hcmute.utehome.services.HopDongService;

@Controller
@RequestMapping("/chu-tro/hoa-don")
@RequiredArgsConstructor
public class HoaDonController {
    private final HoaDonService hoaDonService;
    private final HopDongService hopDongService;
    private final ChiSoService chiSoService;

    @GetMapping
    public String ds(@AuthenticationPrincipal NguoiDung nd, Model model) {
        model.addAttribute("dsHoaDon", hoaDonService.dsCuaChuTro(nd.getId()));
        return "chu-tro/hoa-don/list";
    }

    /** Bước 1 chọn hợp đồng + tháng (GET), bước 2 hiện chỉ số cũ / chỉ số khách đã nhập để duyệt. */
    @GetMapping("/moi")
    public String form(@RequestParam(required = false) Long hopDongId,
            @RequestParam(required = false) Integer thang, @RequestParam(required = false) Integer nam,
            @AuthenticationPrincipal NguoiDung nd, Model model) {
        HoaDonForm form = new HoaDonForm();
        form.setHopDongId(hopDongId);
        form.setThang(thang != null ? thang : LocalDate.now().getMonthValue());
        form.setNam(nam != null ? nam : LocalDate.now().getYear());
        model.addAttribute("form", form);
        return napForm(model, nd, form);
    }

    @PostMapping
    public String lap(@Valid @ModelAttribute("form") HoaDonForm form, BindingResult br,
            @AuthenticationPrincipal NguoiDung nd, Model model, RedirectAttributes ra) {
        if (br.hasErrors()) {
            return napForm(model, nd, form);
        }
        try {
            hoaDonService.lap(form, nd.getId());
        } catch (IllegalStateException e) {
            model.addAttribute("error", e.getMessage());
            return napForm(model, nd, form);
        }
        ra.addFlashAttribute("success", "Đã lập hóa đơn tháng " + form.getThang() + "/" + form.getNam());
        return "redirect:/chu-tro/hoa-don";
    }

    @PostMapping("/{id}/thanh-toan")
    public String thanhToan(@PathVariable Long id, @RequestParam BigDecimal soTien,
            @AuthenticationPrincipal NguoiDung nd, RedirectAttributes ra) {
        try {
            hoaDonService.thanhToan(id, nd.getId(), soTien);
            ra.addFlashAttribute("success", "Đã ghi nhận thanh toán");
        } catch (IllegalStateException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/chu-tro/hoa-don";
    }

    private String napForm(Model model, NguoiDung nd, HoaDonForm form) {
        model.addAttribute("dsHopDong", hopDongService.dsHieuLucCuaChuTro(nd.getId()));
        if (form.getHopDongId() != null && form.getThang() >= 1 && form.getThang() <= 12 && form.getNam() >= 2000) {
            HopDong hopDong = hopDongService.lay(form.getHopDongId(), nd.getId());
            int[] cu = chiSoService.chiSoCu(hopDong, form.getThang(), form.getNam());
            ChiSoDienNuoc chiSoThang = chiSoService
                    .timTheoThang(hopDong.getPhong().getId(), form.getThang(), form.getNam()).orElse(null);
            if (chiSoThang != null && form.getDienMoi() == null) {
                form.setDienMoi(chiSoThang.getDienMoi());
                form.setNuocMoi(chiSoThang.getNuocMoi());
            }
            model.addAttribute("hopDong", hopDong);
            model.addAttribute("dienCu", cu[0]);
            model.addAttribute("nuocCu", cu[1]);
            model.addAttribute("chiSoThang", chiSoThang);
        }
        return "chu-tro/hoa-don/form";
    }
}
