package vn.edu.hcmute.utehome.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter @Setter @NoArgsConstructor
public class HopDong {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    private LocalDate ngayBatDau;

    private LocalDate ngayKetThuc;

    @NotNull @PositiveOrZero
    private BigDecimal tienCoc;

    @NotNull @PositiveOrZero
    private BigDecimal giaDien;

    @NotNull @PositiveOrZero
    private BigDecimal giaNuoc;

    @NotNull @PositiveOrZero
    private BigDecimal phiDichVu;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TrangThaiHopDong trangThai = TrangThaiHopDong.HIEU_LUC;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "phong_id", nullable = false)
    private Phong phong;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "khach_thue_id", nullable = false)
    private KhachThue khachThue;
}
