package vn.edu.hcmute.utehome.controllers;

import java.time.LocalDate;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import vn.edu.hcmute.utehome.entity.HopDong;
import vn.edu.hcmute.utehome.security.NguoiDung;
import vn.edu.hcmute.utehome.services.CloudinaryService;
import vn.edu.hcmute.utehome.services.CloudinaryService.KetQuaUpload;
import vn.edu.hcmute.utehome.services.HopDongService;
import vn.edu.hcmute.utehome.services.KhachThueService;
import vn.edu.hcmute.utehome.services.PhongService;

@Controller
@RequestMapping("/chu-tro/hop-dong")
@RequiredArgsConstructor
public class HopDongController {
    private final HopDongService hopDongService;
    private final PhongService phongService;
    private final KhachThueService khachThueService;
    private final CloudinaryService cloudinaryService;

    @GetMapping
    public String ds(@AuthenticationPrincipal NguoiDung nd, Model model) {
        model.addAttribute("dsHopDong", hopDongService.dsCuaChuTro(nd.getId()));
        return "chu-tro/hop-dong/list";
    }

    @GetMapping("/moi")
    public String form(@RequestParam(required = false) Long phongId, @AuthenticationPrincipal NguoiDung nd, Model model) {
        if (phongId != null) {
            phongService.lay(phongId, nd.getId()); // phòng của chủ khác → 403
        }
        HopDong hopDong = new HopDong();
        hopDong.setNgayBatDau(LocalDate.now());
        hopDong.setNgayKetThuc(LocalDate.now().plusMonths(6));
        hopDong.setChiSoDienDau(0);
        hopDong.setChiSoNuocDau(0);
        model.addAttribute("hopDong", hopDong);
        return napForm(model, nd, phongId, null);
    }

    @PostMapping
    public String lap(@Valid @ModelAttribute("hopDong") HopDong hopDong, BindingResult br,
            @RequestParam Long phongId, @RequestParam Long khachThueId,
            @AuthenticationPrincipal NguoiDung nd, Model model, RedirectAttributes ra) {
        if (br.hasErrors()) {
            return napForm(model, nd, phongId, khachThueId);
        }
        try {
            hopDongService.lap(hopDong, phongId, khachThueId, nd.getId());
        } catch (IllegalStateException e) {
            model.addAttribute("error", e.getMessage());
            return napForm(model, nd, phongId, khachThueId);
        }
        ra.addFlashAttribute("success", "Đã lập hợp đồng, chờ 2 bên xác nhận");
        return "redirect:/chu-tro/hop-dong";
    }

    /** Chủ trọ tải ảnh hợp đồng (nếu có) rồi xác nhận (BR-HD2). */
    @PostMapping("/{id}/xac-nhan")
    public String xacNhan(@PathVariable Long id, @RequestParam(required = false) MultipartFile anh,
            @AuthenticationPrincipal NguoiDung nd, RedirectAttributes ra) {
        hopDongService.lay(id, nd.getId()); // kiểm tra quyền trước khi upload
        KetQuaUpload upload = null;
        try {
            if (anh != null && !anh.isEmpty()) {
                upload = cloudinaryService.upload(anh, "hop-dong");
            }
            HopDong hopDong = hopDongService.xacNhanChuTro(id, nd.getId(),
                    upload == null ? null : upload.url(), upload == null ? null : upload.publicId());
            ra.addFlashAttribute("success", hopDong.getTrangThai().name().equals("HIEU_LUC")
                    ? "Hợp đồng đã có hiệu lực"
                    : "Đã xác nhận, chờ khách xác nhận");
        } catch (IllegalStateException e) {
            if (upload != null) {
                cloudinaryService.xoa(upload.publicId());
            }
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/chu-tro/hop-dong";
    }

    @PostMapping("/{id}/huy")
    public String huy(@PathVariable Long id, @AuthenticationPrincipal NguoiDung nd, RedirectAttributes ra) {
        try {
            hopDongService.huy(id, nd.getId());
            ra.addFlashAttribute("success", "Đã hủy hợp đồng");
        } catch (IllegalStateException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/chu-tro/hop-dong";
    }

    @PostMapping("/{id}/ket-thuc")
    public String ketThuc(@PathVariable Long id, @AuthenticationPrincipal NguoiDung nd, RedirectAttributes ra) {
        try {
            hopDongService.ketThuc(id, nd.getId());
            ra.addFlashAttribute("success", "Đã kết thúc hợp đồng");
        } catch (IllegalStateException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/chu-tro/hop-dong";
    }

    private String napForm(Model model, NguoiDung nd, Long phongId, Long khachThueId) {
        model.addAttribute("dsPhong", phongService.dsConTrongCuaChuTro(nd.getId()));
        model.addAttribute("dsKhachThue", khachThueService.dsCuaChuTro(nd.getId()));
        model.addAttribute("phongId", phongId);
        model.addAttribute("khachThueId", khachThueId);
        return "chu-tro/hop-dong/form";
    }
}
