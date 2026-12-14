package vn.edu.hcmute.utehome.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(
        name = "uk_hoa_don_thang", columnNames = {"hop_dong_id", "thang", "nam"}))
@Getter @Setter @NoArgsConstructor
public class HoaDon {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private int thang;
    private int nam;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal tienPhong;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal tienDien;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal tienNuoc;

    /** KTX chia đều điện nước (BR-HĐ3). */
    private int soNguoiChia = 1;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal phiDichVu;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal phiKhac = BigDecimal.ZERO;

    @Column(length = 500)
    private String moTaPhiKhac;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private LoaiGiam loaiGiam;

    /** % hoặc số tiền chủ trọ nhập. */
    @Column(precision = 15, scale = 2)
    private BigDecimal giaTriGiam;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal tienGiam = BigDecimal.ZERO;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal noKyTruoc = BigDecimal.ZERO;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal tongTien;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal daTra = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 25)
    private TrangThaiHoaDon trangThai = TrangThaiHoaDon.CHUA_THANH_TOAN;

    @Column(nullable = false)
    private LocalDateTime ngayLap = LocalDateTime.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "hop_dong_id", nullable = false)
    private HopDong hopDong;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chi_so_id", nullable = false)
    private ChiSoDienNuoc chiSo;

    public BigDecimal getConNo() {
        return tongTien == null ? BigDecimal.ZERO : tongTien.subtract(daTra);
    }

    /** Hóa đơn còn nhận thanh toán (chưa trả hết, chưa chuyển nợ). */
    public boolean isConMo() {
        return trangThai == TrangThaiHoaDon.CHUA_THANH_TOAN || trangThai == TrangThaiHoaDon.THANH_TOAN_MOT_PHAN;
    }
}
