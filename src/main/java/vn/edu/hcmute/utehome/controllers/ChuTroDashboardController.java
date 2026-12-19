package vn.edu.hcmute.utehome.controllers;

import java.time.LocalDate;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import lombok.RequiredArgsConstructor;
import vn.edu.hcmute.utehome.security.NguoiDung;
import vn.edu.hcmute.utehome.services.DashboardService;

@Controller
@RequiredArgsConstructor
public class ChuTroDashboardController {
    private final DashboardService dashboardService;

    @GetMapping("/chu-tro/dashboard")
    public String dashboard(@RequestParam(required = false) Integer nam, @AuthenticationPrincipal NguoiDung nd, Model model) {
        int namXem = nam == null ? LocalDate.now().getYear() : nam;
        DashboardService.TongQuan tq = dashboardService.tongQuan(nd.getId(), namXem);
        model.addAttribute("tq", tq);
        // mảng số thuần cho Chart.js (tránh phụ thuộc cách serialize object của Thymeleaf)
        model.addAttribute("phatSinh", tq.getDoanhThu().stream().map(DashboardService.DoanhThuThang::getPhatSinh).toList());
        model.addAttribute("daThu", tq.getDoanhThu().stream().map(DashboardService.DoanhThuThang::getDaThu).toList());
        return "chu-tro/dashboard";
    }
}
