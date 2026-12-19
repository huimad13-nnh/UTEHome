package vn.edu.hcmute.utehome.dto;

import java.time.format.DateTimeFormatter;

import vn.edu.hcmute.utehome.entity.TinNhan;

/** Tin nhắn gửi qua WebSocket / JSON (không gửi entity để tránh lazy-load). */
public record TinNhanDto(Long id, Long cuocTroChuyenId, String tenKhach, String noiDung, boolean tuAdmin,
        String nguoiGui, String thoiGian) {
    private static final DateTimeFormatter DINH_DANG = DateTimeFormatter.ofPattern("dd/MM HH:mm");

    // getter kiểu JavaBean để Thymeleaf (SpEL) đọc được thuộc tính của record
    public Long getId() { return id; }
    public String getNoiDung() { return noiDung; }
    public boolean isTuAdmin() { return tuAdmin; }
    public String getNguoiGui() { return nguoiGui; }
    public String getThoiGian() { return thoiGian; }

    public static TinNhanDto tu(TinNhan t) {
        String tenKhach = t.getCuocTroChuyen().getTenKhach();
        return new TinNhanDto(t.getId(), t.getCuocTroChuyen().getId(), tenKhach, t.getNoiDung(), t.isTuAdmin(),
                t.isTuAdmin() ? "Tư vấn viên" : tenKhach, t.getThoiGian().format(DINH_DANG));
    }
}
