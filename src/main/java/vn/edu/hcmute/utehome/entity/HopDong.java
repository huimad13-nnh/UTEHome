package vn.edu.hcmute.utehome.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter @Setter @NoArgsConstructor
public class HopDong {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @Column(nullable = false)
    private LocalDate ngayBatDau;

    @NotNull
    @Column(nullable = false)
    private LocalDate ngayKetThuc;

    /** Chốt từ giá phòng lúc lập (BR-HD5). */
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal giaThue;

    @NotNull @PositiveOrZero
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal tienCoc;

    @NotNull @PositiveOrZero
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal giaDien;

    @NotNull @PositiveOrZero
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal giaNuoc;

    @NotNull @PositiveOrZero
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal phiDichVu;

    /** Chỉ số lúc ký, làm chỉ số cũ cho kỳ đầu (BR-CS2). */
    @NotNull @PositiveOrZero
    @Column(nullable = false)
    private Integer chiSoDienDau;

    @NotNull @PositiveOrZero
    @Column(nullable = false)
    private Integer chiSoNuocDau;

    @Column(length = 500)
    private String anhHopDongUrl;

    private String anhHopDongPublicId;

    private LocalDateTime chuTroXacNhanLuc;

    private LocalDateTime khachXacNhanLuc;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TrangThaiHopDong trangThai = TrangThaiHopDong.CHO_XAC_NHAN;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "phong_id", nullable = false)
    private Phong phong;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "khach_thue_id", nullable = false)
    private KhachThue khachThue;

    /** BR-HD4: "Còn X tháng Y ngày" hoặc "Hết hạn", tính lúc hiển thị, không lưu DB. */
    public String getThoiHan() {
        if (trangThai == TrangThaiHopDong.DA_KET_THUC) {
            return "Đã kết thúc";
        }
        LocalDate homNay = LocalDate.now();
        if (ngayKetThuc == null) {
            return "";
        }
        if (ngayKetThuc.isBefore(homNay)) {
            return "Hết hạn";
        }
        Period p = Period.between(homNay, ngayKetThuc);
        long thang = p.toTotalMonths();
        return thang > 0 ? "Còn " + thang + " tháng " + p.getDays() + " ngày" : "Còn " + p.getDays() + " ngày";
    }
}
