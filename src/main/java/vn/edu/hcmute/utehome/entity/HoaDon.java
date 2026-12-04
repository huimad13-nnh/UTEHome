package vn.edu.hcmute.utehome.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;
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

    @Min(1) @Max(12)
    private int thang;

    @Min(2000)
    private int nam;

    @PositiveOrZero
    private int soDien;

    @PositiveOrZero
    private int soNuoc;

    @Column(nullable = false)
    private BigDecimal tienPhong;

    @Column(nullable = false)
    private BigDecimal tongTien;

    private boolean daThanhToan;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "hop_dong_id", nullable = false)
    private HopDong hopDong;
}
