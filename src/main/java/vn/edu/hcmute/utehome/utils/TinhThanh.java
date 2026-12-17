package vn.edu.hcmute.utehome.utils;

import java.util.List;

/** 34 tỉnh, thành phố từ 1/7/2025 (Nghị quyết 202/2025/QH15). Dùng cho ô chọn và kiểm tra địa chỉ nhà trọ. */
public final class TinhThanh {
    public static final List<String> DS = List.of(
            "TP. Hà Nội", "TP. Huế", "TP. Hải Phòng", "TP. Đà Nẵng", "TP. Hồ Chí Minh", "TP. Cần Thơ",
            "An Giang", "Bắc Ninh", "Cà Mau", "Cao Bằng", "Đắk Lắk", "Điện Biên", "Đồng Nai", "Đồng Tháp",
            "Gia Lai", "Hà Tĩnh", "Hưng Yên", "Khánh Hòa", "Lai Châu", "Lâm Đồng", "Lạng Sơn", "Lào Cai",
            "Nghệ An", "Ninh Bình", "Phú Thọ", "Quảng Ngãi", "Quảng Ninh", "Quảng Trị", "Sơn La", "Tây Ninh",
            "Thái Nguyên", "Thanh Hóa", "Tuyên Quang", "Vĩnh Long");

    private TinhThanh() {
    }
}
