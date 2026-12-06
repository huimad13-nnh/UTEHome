package vn.edu.hcmute.utehome.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import lombok.RequiredArgsConstructor;
import vn.edu.hcmute.utehome.services.PhongService;

@Controller
@RequiredArgsConstructor
public class TrangChuController {

    private final PhongService phongService;

    @GetMapping("/")
    public String trangChu(Model model) {
        model.addAttribute("dsPhong", phongService.dsConTrong());
        return "index";
    }
}
