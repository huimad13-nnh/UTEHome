package vn.edu.hcmute.utehome.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter @Setter @NoArgsConstructor
public class NhaTro {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false)
    private String ten;

    /** Số nhà, tên đường. */
    @NotBlank
    @Column(nullable = false)
    private String diaChi;

    /** Phường / xã / đặc khu (từ 1/7/2025 không còn cấp quận / huyện). */
    @NotBlank
    @Column(nullable = false, length = 100)
    private String phuongXa;

    /** Tỉnh / thành phố. */
    @NotBlank
    @Column(nullable = false, length = 100)
    private String tinhThanh;

    @Column(length = 2000)
    private String moTa;

    @Column(length = 2000)
    private String quyDinh;

    /** Hạn khách nhập chỉ số mỗi tháng (BR-CS1). */
    @Min(1) @Max(28)
    private int ngayChotChiSo = 5;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chu_tro_id", nullable = false)
    private User chuTro;

    /** "1 Võ Văn Ngân, Phường Thủ Đức, TP. Hồ Chí Minh". */
    public String getDiaChiDayDu() {
        return String.join(", ", diaChi, phuongXa, tinhThanh);
    }
}
