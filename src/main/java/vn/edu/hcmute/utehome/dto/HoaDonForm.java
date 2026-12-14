package vn.edu.hcmute.utehome.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.edu.hcmute.utehome.entity.LoaiGiam;

/** Dữ liệu form lập hóa đơn (không bind thẳng vào entity). */
@Getter @Setter @NoArgsConstructor
public class HoaDonForm {
    @NotNull
    private Long hopDongId;

    @Min(1) @Max(12)
    private int thang;

    @Min(2000)
    private int nam;

    @NotNull @PositiveOrZero
    private Integer dienMoi;

    @NotNull @PositiveOrZero
    private Integer nuocMoi;

    @PositiveOrZero
    private BigDecimal phiKhac = BigDecimal.ZERO;

    private String moTaPhiKhac;

    private LoaiGiam loaiGiam;

    @PositiveOrZero
    private BigDecimal giaTriGiam;
}
