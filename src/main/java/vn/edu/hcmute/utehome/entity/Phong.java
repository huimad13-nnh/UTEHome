package vn.edu.hcmute.utehome.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(name = "uk_phong_so_phong", columnNames = {"nha_tro_id", "so_phong"}))
@Getter @Setter @NoArgsConstructor
public class Phong {
    public static final int SO_ANH_TOI_DA = 5; // BR-PH1

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false, length = 20)
    private String soPhong;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private LoaiPhong loaiPhong;

    /** KTX: giá một giường. */
    @NotNull @Positive
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal giaThue;

    @Positive
    private Double dienTich;

    /** KTX: số giường. */
    @NotNull @Positive
    @Column(nullable = false)
    private Integer soNguoiToiDa;

    @Column(length = 2000)
    private String quyDinh;

    @Column(length = 2000)
    private String thongTinKhac;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TrangThaiPhong trangThai = TrangThaiPhong.CON_TRONG;

    /** Chủ trọ nhập tay, hiển thị "Có thể vào từ ...". */
    private LocalDate ngayCoTheVao;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nha_tro_id", nullable = false)
    private NhaTro nhaTro;

    @OneToMany(mappedBy = "phong", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("thuTu")
    private List<PhongAnh> dsAnh = new ArrayList<>();

    /** Thuê theo giường thì sức chứa = số giường, còn lại 1 hợp đồng / phòng. */
    public int sucChuaHopDong() {
        return loaiPhong != null && loaiPhong.isTheoGiuong() ? soNguoiToiDa : 1;
    }
}
