package vn.edu.hcmute.utehome.dto;

import java.time.format.DateTimeFormatter;

import vn.edu.hcmute.utehome.entity.TinNhan;

/** Tin nhắn gửi qua WebSocket / JSON (không gửi entity để tránh lazy-load). */
public record TinNhanDto(Long id, Long cuocTroChuyenId, String tenKhach, String noiDung, boolean tuAdmin,
        String nguoiGui, String thoiGian) {
    private static final DateTimeFormatter DINH_DANG = DateTimeFormatter.ofPattern("dd/MM HH:mm");

    public static TinNhanDto tu(TinNhan t) {
        String tenKhach = t.getCuocTroChuyen().getTenKhach();
        return new TinNhanDto(t.getId(), t.getCuocTroChuyen().getId(), tenKhach, t.getNoiDung(), t.isTuAdmin(),
                t.isTuAdmin() ? "Tư vấn viên" : tenKhach, t.getThoiGian().format(DINH_DANG));
    }
}
