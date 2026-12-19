package vn.edu.hcmute.utehome.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import lombok.RequiredArgsConstructor;
import vn.edu.hcmute.utehome.services.PhongService;

@Controller
@RequiredArgsConstructor
public class TrangChuController {
    private final PhongService phongService;

    @GetMapping("/")
    public String trangChu(@RequestParam(required = false) String tinhThanh,
            @RequestParam(required = false) String phuongXa, Model model) {
        var dsPhong = phongService.dsCongKhai(tinhThanh, phuongXa);
        model.addAttribute("dsPhong", dsPhong);
        model.addAttribute("giuCho", phongService.demGiuCho(dsPhong));
        model.addAttribute("dsTinhThanh", phongService.dsTinhThanh());
        model.addAttribute("dsPhuongXa", phongService.dsPhuongXa(tinhThanh));
        model.addAttribute("tinhThanh", tinhThanh);
        model.addAttribute("phuongXa", phuongXa);
        return "index";
    }
}
