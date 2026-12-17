package vn.edu.hcmute.utehome.services;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import lombok.RequiredArgsConstructor;
import vn.edu.hcmute.utehome.dto.TinNhanDto;
import vn.edu.hcmute.utehome.entity.CuocTroChuyen;
import vn.edu.hcmute.utehome.entity.TinNhan;
import vn.edu.hcmute.utehome.entity.User;
import vn.edu.hcmute.utehome.entity.VaiTro;
import vn.edu.hcmute.utehome.repository.CuocTroChuyenRepository;
import vn.edu.hcmute.utehome.repository.TinNhanRepository;
import vn.edu.hcmute.utehome.repository.UserRepository;

/**
 * Chat realtime khách vãng lai ↔ admin (BR-CH1..3).
 * Gửi tin qua HTTP, đẩy realtime qua STOMP: khách nghe /topic/chat/{token}, admin nghe /user/queue/chat.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ChatService {
    static final int DO_DAI_TOI_DA = 2000;

    private final CuocTroChuyenRepository cuocTroChuyenRepository;
    private final TinNhanRepository tinNhanRepository;
    private final UserRepository userRepository;
    private final SimpMessagingTemplate messaging;

    public static String topicCuaKhach(String token) {
        return "/topic/chat/" + token;
    }

    public Optional<CuocTroChuyen> timTheoToken(String token) {
        return token == null || token.isBlank() ? Optional.empty() : cuocTroChuyenRepository.findByGuestToken(token);
    }

    public CuocTroChuyen lay(Long id) {
        return cuocTroChuyenRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    public List<CuocTroChuyen> dsCuoc() {
        return cuocTroChuyenRepository.findTop100ByOrderByBatDauDesc();
    }

    public List<TinNhanDto> lichSu(Long cuocId) {
        return tinNhanRepository.findByCuocTroChuyenIdOrderByThoiGian(cuocId).stream().map(TinNhanDto::tu).toList();
    }

    /** BR-CH1: khách nhập tên (bắt buộc) + SĐT, nhận token ngẫu nhiên lưu cookie. */
    @Transactional
    public CuocTroChuyen batDau(String tenKhach, String soDienThoai) {
        if (tenKhach == null || tenKhach.isBlank()) {
            throw new IllegalStateException("Nhập tên để bắt đầu chat");
        }
        CuocTroChuyen c = new CuocTroChuyen();
        c.setGuestToken(UUID.randomUUID().toString());
        c.setTenKhach(tenKhach.trim());
        c.setSoDienThoai(soDienThoai == null || soDienThoai.isBlank() ? null : soDienThoai.trim());
        return cuocTroChuyenRepository.save(c);
    }

    @Transactional
    public TinNhanDto khachGui(String token, String noiDung) {
        CuocTroChuyen cuoc = timTheoToken(token)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "Phiên chat không hợp lệ"));
        return luuVaDay(cuoc, null, noiDung);
    }

    @Transactional
    public TinNhanDto adminGui(Long cuocId, Long adminId, String noiDung) {
        return luuVaDay(lay(cuocId), userRepository.getReferenceById(adminId), noiDung);
    }

    private TinNhanDto luuVaDay(CuocTroChuyen cuoc, User admin, String noiDung) {
        String nd = noiDung == null ? "" : noiDung.trim();
        if (nd.isEmpty() || nd.length() > DO_DAI_TOI_DA) {
            throw new IllegalStateException("Tin nhắn 1–" + DO_DAI_TOI_DA + " ký tự");
        }
        TinNhan t = new TinNhan();
        t.setCuocTroChuyen(cuoc);
        t.setNoiDung(nd);
        t.setTuAdmin(admin != null);
        t.setAdmin(admin);
        TinNhanDto dto = TinNhanDto.tu(tinNhanRepository.save(t));
        messaging.convertAndSend(topicCuaKhach(cuoc.getGuestToken()), dto);
        for (User a : userRepository.findByVaiTro(VaiTro.ADMIN)) {
            messaging.convertAndSendToUser(a.getUsername(), "/queue/chat", dto);
        }
        return dto;
    }
}
