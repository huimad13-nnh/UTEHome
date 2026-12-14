package vn.edu.hcmute.utehome.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Chỉ số công tơ của phòng theo tháng (1 bản / phòng / tháng). */
@Entity
@Table(uniqueConstraints = @UniqueConstraint(name = "uk_cs_thang", columnNames = {"phong_id", "thang", "nam"}))
@Getter @Setter @NoArgsConstructor
public class ChiSoDienNuoc {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private int thang;
    private int nam;
    private int dienCu;
    private int dienMoi;
    private int nuocCu;
    private int nuocMoi;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private NguoiNhap nguoiNhap;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TrangThaiChiSo trangThai = TrangThaiChiSo.CHO_DUYET;

    @Column(nullable = false)
    private LocalDateTime ngayNhap = LocalDateTime.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nguoi_nhap_id")
    private User nguoiNhapTaiKhoan;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "phong_id", nullable = false)
    private Phong phong;

    public int getSoDien() {
        return dienMoi - dienCu;
    }

    public int getSoNuoc() {
        return nuocMoi - nuocCu;
    }
}
