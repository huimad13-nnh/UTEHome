package vn.edu.hcmute.utehome.controllers;

<<<<<<< HEAD
import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import vn.edu.hcmute.utehome.entity.LoaiPhong;
import vn.edu.hcmute.utehome.entity.Phong;
import vn.edu.hcmute.utehome.entity.TrangThaiPhong;
import vn.edu.hcmute.utehome.security.NguoiDung;
import vn.edu.hcmute.utehome.services.NhaTroService;
=======
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import lombok.RequiredArgsConstructor;
import vn.edu.hcmute.utehome.security.NguoiDung;
>>>>>>> f4203a5c99135162978d682980ab9e89fac94bf5
import vn.edu.hcmute.utehome.services.PhongService;

@Controller
@RequestMapping("/chu-tro/phong")
@RequiredArgsConstructor
public class PhongController {
<<<<<<< HEAD
    private final PhongService phongService;
    private final NhaTroService nhaTroService;

    @GetMapping
    public String ds(@RequestParam(required = false) Long nhaTroId, @AuthenticationPrincipal NguoiDung nd, Model model) {
        model.addAttribute("dsPhong", nhaTroId == null
                ? phongService.dsCuaChuTro(nd.getId())
                : phongService.dsCuaNhaTro(nhaTroId, nd.getId()));
        model.addAttribute("dsNhaTro", nhaTroService.dsCuaChuTro(nd.getId()));
        model.addAttribute("nhaTroId", nhaTroId);
        return "chu-tro/phong/list";
    }

    @GetMapping("/moi")
    public String moi(@RequestParam(required = false) Long nhaTroId, @AuthenticationPrincipal NguoiDung nd, Model model) {
        Phong phong = new Phong();
        phong.setLoaiPhong(LoaiPhong.TRO_THUONG);
        phong.setSoNguoiToiDa(2);
        model.addAttribute("phong", phong);
        return napForm(model, nd, nhaTroId);
    }

    @GetMapping("/{id}/sua")
    public String sua(@PathVariable Long id, @AuthenticationPrincipal NguoiDung nd, Model model) {
        Phong phong = phongService.lay(id, nd.getId());
        model.addAttribute("phong", phong);
        return napForm(model, nd, phong.getNhaTro().getId());
    }

    @PostMapping
    public String luu(@Valid @ModelAttribute("phong") Phong phong, BindingResult br, @RequestParam Long nhaTroId,
            @AuthenticationPrincipal NguoiDung nd, Model model, RedirectAttributes ra) {
        if (br.hasErrors()) {
            return napForm(model, nd, nhaTroId);
        }
        Phong daLuu;
        try {
            daLuu = phongService.luu(phong, nhaTroId, nd.getId());
        } catch (IllegalStateException e) {
            model.addAttribute("error", e.getMessage());
            return napForm(model, nd, nhaTroId);
        }
        ra.addFlashAttribute("success", "Đã lưu phòng " + daLuu.getSoPhong() + ". Có thể thêm ảnh bên dưới");
        return "redirect:/chu-tro/phong/" + daLuu.getId() + "/sua";
    }

    @PostMapping("/{id}/xoa")
    public String xoa(@PathVariable Long id, @AuthenticationPrincipal NguoiDung nd, RedirectAttributes ra) {
        try {
            phongService.xoa(id, nd.getId());
            ra.addFlashAttribute("success", "Đã xóa phòng");
        } catch (IllegalStateException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/chu-tro/phong";
    }

    @PostMapping("/{id}/anh")
    public String themAnh(@PathVariable Long id, @RequestParam(name = "anh", required = false) List<MultipartFile> dsAnh,
            @AuthenticationPrincipal NguoiDung nd, RedirectAttributes ra) {
        try {
            phongService.themAnh(id, nd.getId(), dsAnh);
            ra.addFlashAttribute("success", "Đã tải ảnh lên");
        } catch (IllegalStateException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/chu-tro/phong/" + id + "/sua";
    }

    @PostMapping("/{id}/anh/{anhId}/xoa")
    public String xoaAnh(@PathVariable Long id, @PathVariable Long anhId, @AuthenticationPrincipal NguoiDung nd,
            RedirectAttributes ra) {
        phongService.xoaAnh(anhId, nd.getId());
        ra.addFlashAttribute("success", "Đã xóa ảnh");
        return "redirect:/chu-tro/phong/" + id + "/sua";
    }

    private String napForm(Model model, NguoiDung nd, Long nhaTroId) {
        model.addAttribute("dsNhaTro", nhaTroService.dsCuaChuTro(nd.getId()));
        model.addAttribute("nhaTroId", nhaTroId);
        model.addAttribute("dsLoaiPhong", LoaiPhong.values());
        model.addAttribute("dsTrangThai", List.of(TrangThaiPhong.CON_TRONG, TrangThaiPhong.DANG_SUA));
        return "chu-tro/phong/form";
    }
=======

    private final PhongService phongService;

    @GetMapping
    public String ds(@AuthenticationPrincipal NguoiDung nd, Model model) {
        model.addAttribute("dsPhong", phongService.dsCuaChuTro(nd.getId()));
        return "chu-tro/phong/list";
    }
>>>>>>> f4203a5c99135162978d682980ab9e89fac94bf5
}
