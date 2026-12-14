package vn.edu.hcmute.utehome.services;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import lombok.RequiredArgsConstructor;
import vn.edu.hcmute.utehome.dto.HoaDonForm;
import vn.edu.hcmute.utehome.entity.*;
import vn.edu.hcmute.utehome.repository.HoaDonRepository;
import vn.edu.hcmute.utehome.repository.HopDongRepository;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class HoaDonService {
    private static final BigDecimal TRAM = BigDecimal.valueOf(100);

    private final HoaDonRepository hoaDonRepository;
    private final HopDongRepository hopDongRepository;
    private final HopDongService hopDongService;
    private final ChiSoService chiSoService;
    private final QuyenSoHuuService quyenSoHuuService;

    public List<HoaDon> dsCuaChuTro(Long chuTroId) {
        return hoaDonRepository.findByHopDongPhongNhaTroChuTroIdOrderByNamDescThangDesc(chuTroId);
    }

    public List<HoaDon> dsCuaKhach(Long userId) {
        return hoaDonRepository.findByHopDongKhachThueTaiKhoanIdOrderByNamDescThangDesc(userId);
    }

    /** BR-HĐ3: tiền = lượng dùng × đơn giá / số người chia, làm tròn đến đồng. */
    public static BigDecimal tienTheoChiSo(int luongDung, BigDecimal donGia, int soNguoiChia) {
        return donGia.multiply(BigDecimal.valueOf(luongDung))
                .divide(BigDecimal.valueOf(soNguoiChia), 0, RoundingMode.HALF_UP);
    }

    /** BR-HĐ4b: tính tiền giảm trên tạm tính, kiểm tra giới hạn. */
    public static BigDecimal tinhTienGiam(LoaiGiam loai, BigDecimal giaTri, BigDecimal tamTinh) {
        if (loai == null || giaTri == null || giaTri.signum() == 0) {
            return BigDecimal.ZERO;
        }
        if (loai == LoaiGiam.PHAN_TRAM) {
            if (giaTri.compareTo(TRAM) > 0) {
                throw new IllegalStateException("Giảm giá tối đa 100%");
            }
            return tamTinh.multiply(giaTri).divide(TRAM, 0, RoundingMode.HALF_UP);
        }
        if (giaTri.compareTo(tamTinh) > 0) {
            throw new IllegalStateException("Số tiền giảm không được lớn hơn tạm tính");
        }
        return giaTri;
    }

    /** BR-HĐ1..7. */
    @Transactional
    public HoaDon lap(HoaDonForm form, Long chuTroId) {
        HopDong hopDong = hopDongService.lay(form.getHopDongId(), chuTroId);
        int thang = form.getThang();
        int nam = form.getNam();
        if (hopDong.getTrangThai() != TrangThaiHopDong.HIEU_LUC) {
            throw new IllegalStateException("Chỉ lập hóa đơn cho hợp đồng đang hiệu lực");
        }
        YearMonth ky = YearMonth.of(nam, thang);
        if (ky.isBefore(YearMonth.from(hopDong.getNgayBatDau())) || ky.isAfter(YearMonth.from(hopDong.getNgayKetThuc()))) {
            throw new IllegalStateException("Tháng " + thang + "/" + nam + " nằm ngoài thời hạn hợp đồng");
        }
        if (hoaDonRepository.existsByHopDongIdAndThangAndNam(hopDong.getId(), thang, nam)) {
            throw new IllegalStateException("Hợp đồng này đã có hóa đơn tháng " + thang + "/" + nam);
        }

        ChiSoDienNuoc chiSo = chiSoService.luuVaDuyet(hopDong, thang, nam, form.getDienMoi(), form.getNuocMoi());

        Phong phong = hopDong.getPhong();
        int soNguoiChia = 1;
        if (phong.getLoaiPhong().isTheoGiuong()) {
            LocalDate dau = ky.atDay(1);
            LocalDate cuoi = ky.atEndOfMonth();
            soNguoiChia = (int) Math.max(1, hopDongRepository.demHopDongTrongThang(phong.getId(), dau, cuoi));
        }

        HoaDon hoaDon = new HoaDon();
        hoaDon.setHopDong(hopDong);
        hoaDon.setChiSo(chiSo);
        hoaDon.setThang(thang);
        hoaDon.setNam(nam);
        hoaDon.setSoNguoiChia(soNguoiChia);
        hoaDon.setTienPhong(hopDong.getGiaThue());
        hoaDon.setTienDien(tienTheoChiSo(chiSo.getSoDien(), hopDong.getGiaDien(), soNguoiChia));
        hoaDon.setTienNuoc(tienTheoChiSo(chiSo.getSoNuoc(), hopDong.getGiaNuoc(), soNguoiChia));
        hoaDon.setPhiDichVu(hopDong.getPhiDichVu());
        hoaDon.setPhiKhac(form.getPhiKhac() == null ? BigDecimal.ZERO : form.getPhiKhac());
        hoaDon.setMoTaPhiKhac(form.getMoTaPhiKhac());

        BigDecimal tamTinh = hoaDon.getTienPhong().add(hoaDon.getTienDien()).add(hoaDon.getTienNuoc())
                .add(hoaDon.getPhiDichVu()).add(hoaDon.getPhiKhac());

        BigDecimal tienGiam = tinhTienGiam(form.getLoaiGiam(), form.getGiaTriGiam(), tamTinh);
        if (tienGiam.signum() > 0 && hopDong.getKhachThue().getTrangThaiUuTien() != TrangThaiUuTien.DA_DUYET) {
            throw new IllegalStateException("Khách chưa có diện ưu tiên được duyệt, không áp dụng giảm giá");
        }
        hoaDon.setLoaiGiam(tienGiam.signum() > 0 ? form.getLoaiGiam() : null);
        hoaDon.setGiaTriGiam(tienGiam.signum() > 0 ? form.getGiaTriGiam() : null);
        hoaDon.setTienGiam(tienGiam);

        // BR-HĐ5: cộng dồn nợ kỳ trước, hóa đơn cũ chuyển DA_CHUYEN_NO
        BigDecimal noKyTruoc = BigDecimal.ZERO;
        for (HoaDon cu : hoaDonRepository.findByHopDongIdAndTrangThaiIn(hopDong.getId(), HopDongService.HOA_DON_CON_NO)) {
            noKyTruoc = noKyTruoc.add(cu.getConNo());
            cu.setTrangThai(TrangThaiHoaDon.DA_CHUYEN_NO);
        }
        hoaDon.setNoKyTruoc(noKyTruoc);

        // BR-HĐ6
        hoaDon.setTongTien(tamTinh.subtract(tienGiam).add(noKyTruoc));
        return hoaDonRepository.save(hoaDon);
    }

    /** BR-HĐ7: thanh toán một phần hoặc toàn bộ. */
    @Transactional
    public HoaDon thanhToan(Long id, Long chuTroId, BigDecimal soTien) {
        HoaDon hoaDon = hoaDonRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        quyenSoHuuService.kiemTra(hoaDon.getHopDong().getPhong().getNhaTro().getChuTro(), chuTroId);
        if (!hoaDon.isConMo()) {
            throw new IllegalStateException(hoaDon.getTrangThai() == TrangThaiHoaDon.DA_CHUYEN_NO
                    ? "Hóa đơn đã chuyển nợ sang kỳ sau, hãy thanh toán ở hóa đơn mới nhất"
                    : "Hóa đơn đã thanh toán đủ");
        }
        if (soTien == null || soTien.signum() <= 0 || soTien.compareTo(hoaDon.getConNo()) > 0) {
            throw new IllegalStateException("Số tiền phải lớn hơn 0 và không vượt quá số còn nợ");
        }
        hoaDon.setDaTra(hoaDon.getDaTra().add(soTien));
        hoaDon.setTrangThai(hoaDon.getConNo().signum() == 0
                ? TrangThaiHoaDon.DA_THANH_TOAN
                : TrangThaiHoaDon.THANH_TOAN_MOT_PHAN);
        return hoaDon;
    }
}
