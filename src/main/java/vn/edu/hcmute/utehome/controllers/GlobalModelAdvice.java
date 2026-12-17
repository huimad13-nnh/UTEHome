package vn.edu.hcmute.utehome.controllers;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import lombok.RequiredArgsConstructor;
import vn.edu.hcmute.utehome.entity.VaiTro;
import vn.edu.hcmute.utehome.security.NguoiDung;
import vn.edu.hcmute.utehome.services.ThongBaoService;
import vn.edu.hcmute.utehome.services.YeuCauService;

/** Số đếm hiển thị trên thanh menu cho mọi trang. */
@ControllerAdvice
@RequiredArgsConstructor
public class GlobalModelAdvice {
    private final ThongBaoService thongBaoService;
    private final YeuCauService yeuCauService;

    @ModelAttribute("soThongBaoChuaDoc")
    public long soThongBaoChuaDoc(@AuthenticationPrincipal NguoiDung nd) {
        return nd == null ? 0 : thongBaoService.demChuaDoc(nd.getId());
    }

    @ModelAttribute("soYeuCauChoDuyet")
    public long soYeuCauChoDuyet(@AuthenticationPrincipal NguoiDung nd) {
        return nd == null || nd.getVaiTro() != VaiTro.CHU_TRO ? 0 : yeuCauService.demChoDuyet(nd.getId());
    }
}
