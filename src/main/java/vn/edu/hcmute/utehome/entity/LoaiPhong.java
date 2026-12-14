package vn.edu.hcmute.utehome.entity;

import lombok.Getter;

/** Loại phòng. KTX cho thuê theo giường, các loại còn lại thuê nguyên phòng. */
@Getter
public enum LoaiPhong {
    SLEEPBOX("Sleepbox", false),
    KTX_NAM("KTX nam", true),
    KTX_NU("KTX nữ", true),
    KTX_THUONG("KTX thường", true),
    DUPLEX("Duplex", false),
    CHDV("Căn hộ dịch vụ", false),
    CHUNG_CU("Chung cư", false),
    TRO_THUONG("Trọ thường", false);

    private final String ten;
    private final boolean theoGiuong;

    LoaiPhong(String ten, boolean theoGiuong) {
        this.ten = ten;
        this.theoGiuong = theoGiuong;
    }
}
