package vn.edu.hcmute.utehome.controllers;

import java.time.Duration;
import java.util.Map;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import vn.edu.hcmute.utehome.entity.CuocTroChuyen;
import vn.edu.hcmute.utehome.services.ChatService;

/** Khách vãng lai chat với tư vấn viên (admin). Nhận diện bằng cookie, không cần đăng nhập. */
@Controller
@RequestMapping("/chat")
@RequiredArgsConstructor
public class ChatKhachController {
    static final String COOKIE = "UTEHOME_CHAT";

    private final ChatService chatService;

    @GetMapping
    public String trang(@CookieValue(name = COOKIE, required = false) String token, Model model) {
        chatService.timTheoToken(token).ifPresent(c -> {
            model.addAttribute("cuoc", c);
            model.addAttribute("dsTinNhan", chatService.lichSu(c.getId()));
            model.addAttribute("topic", ChatService.topicCuaKhach(c.getGuestToken()));
        });
        return "chat/khach";
    }

    @PostMapping("/bat-dau")
    public String batDau(@RequestParam String tenKhach, @RequestParam(required = false) String soDienThoai,
            HttpServletResponse response, RedirectAttributes ra) {
        try {
            CuocTroChuyen c = chatService.batDau(tenKhach, soDienThoai);
            ResponseCookie cookie = ResponseCookie.from(COOKIE, c.getGuestToken())
                    .httpOnly(true).path("/").sameSite("Lax").maxAge(Duration.ofDays(30)).build();
            response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
        } catch (IllegalStateException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/chat";
    }

    /** Gửi tin (fetch từ trang chat). Tin mới về lại qua WebSocket. */
    @PostMapping("/gui")
    @ResponseBody
    public ResponseEntity<?> gui(@CookieValue(name = COOKIE, required = false) String token, @RequestParam String noiDung) {
        try {
            return ResponseEntity.ok(chatService.khachGui(token, noiDung));
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of("loi", e.getMessage()));
        }
    }
}
