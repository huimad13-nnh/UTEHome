package vn.edu.hcmute.utehome.controllers.admin;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import lombok.RequiredArgsConstructor;
import vn.edu.hcmute.utehome.entity.CuocTroChuyen;
import vn.edu.hcmute.utehome.security.NguoiDung;
import vn.edu.hcmute.utehome.services.ChatService;

@Controller
@RequestMapping("/admin/chat")
@RequiredArgsConstructor
public class AdminChatController {
    private final ChatService chatService;

    @GetMapping
    public String ds(Model model) {
        model.addAttribute("dsCuoc", chatService.dsCuoc());
        return "admin/chat/list";
    }

    @GetMapping("/{id}")
    public String chiTiet(@PathVariable Long id, Model model) {
        CuocTroChuyen c = chatService.lay(id);
        model.addAttribute("cuoc", c);
        model.addAttribute("dsTinNhan", chatService.lichSu(id));
        model.addAttribute("topic", ChatService.topicCuaKhach(c.getGuestToken()));
        return "admin/chat/chi-tiet";
    }

    @PostMapping("/{id}/gui")
    @ResponseBody
    public ResponseEntity<?> gui(@PathVariable Long id, @RequestParam String noiDung, @AuthenticationPrincipal NguoiDung nd) {
        try {
            return ResponseEntity.ok(chatService.adminGui(id, nd.getId(), noiDung));
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of("loi", e.getMessage()));
        }
    }
}
