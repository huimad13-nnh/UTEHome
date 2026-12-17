package vn.edu.hcmute.utehome.controllers;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import lombok.RequiredArgsConstructor;
import vn.edu.hcmute.utehome.entity.LoaiYeuCau;
import vn.edu.hcmute.utehome.entity.YeuCau;
import vn.edu.hcmute.utehome.security.NguoiDung;
import vn.edu.hcmute.utehome.services.YeuCauService;

@Controller
@RequestMapping("/chu-tro/yeu-cau")
@RequiredArgsConstructor
public class ChuTroYeuCauController {
    private final YeuCauService yeuCauService;

    @GetMapping
    public String ds(@AuthenticationPrincipal NguoiDung nd, Model model) {
        model.addAttribute("dsYeuCau", yeuCauService.dsCuaChuTro(nd.getId()));
        return "chu-tro/yeu-cau/list";
    }

    /** Duyệt yêu cầu sửa thông tin thì chuyển sang form sửa hồ sơ khách. */
    @PostMapping("/{id}/xu-ly")
    public String xuLy(@PathVariable Long id, @RequestParam boolean duyet, @RequestParam(required = false) String phanHoi,
            @AuthenticationPrincipal NguoiDung nd, RedirectAttributes ra) {
        try {
            YeuCau yc = yeuCauService.xuLy(id, nd.getId(), duyet, phanHoi);
            if (duyet && yc.getLoai() == LoaiYeuCau.SUA_THONG_TIN) {
                ra.addFlashAttribute("success", "Đã duyệt. Cập nhật hồ sơ theo yêu cầu: " + yc.getNoiDung());
                return "redirect:/chu-tro/khach-thue/" + yc.getKhachThue().getId() + "/sua";
            }
            ra.addFlashAttribute("success", duyet ? "Đã duyệt yêu cầu" : "Đã từ chối yêu cầu");
        } catch (IllegalStateException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/chu-tro/yeu-cau";
    }
}
