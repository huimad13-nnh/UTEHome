package vn.edu.hcmute.utehome.services;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import lombok.RequiredArgsConstructor;
import vn.edu.hcmute.utehome.entity.HoaDon;
import vn.edu.hcmute.utehome.entity.HopDong;
import vn.edu.hcmute.utehome.entity.TrangThaiHopDong;
import vn.edu.hcmute.utehome.repository.HoaDonRepository;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class HoaDonService {

    private final HoaDonRepository hoaDonRepository;
    private final HopDongService hopDongService;
    private final QuyenSoHuuService quyenSoHuuService;

    public List<HoaDon> dsCuaChuTro(Long chuTroId) {
        return hoaDonRepository.findByHopDongPhongNhaTroChuTroIdOrderByNamDescThangDesc(chuTroId);
    }

    public List<HoaDon> dsCuaKhach(Long userId) {
        return hoaDonRepository.findByHopDongKhachThueTaiKhoanIdOrderByNamDescThangDesc(userId);
    }

    /** Tổng = tiền phòng + điện × giá điện + nước × giá nước + phí dịch vụ. */
    public static BigDecimal tinhTong(BigDecimal tienPhong, int soDien, int soNuoc, HopDong hopDong) {
        return tienPhong
                .add(hopDong.getGiaDien().multiply(BigDecimal.valueOf(soDien)))
                .add(hopDong.getGiaNuoc().multiply(BigDecimal.valueOf(soNuoc)))
                .add(hopDong.getPhiDichVu());
    }

    /** form mang thang, nam, soDien, soNuoc. 1 hóa đơn / hợp đồng / tháng. */
    @Transactional
    public HoaDon lap(HoaDon form, Long hopDongId, Long chuTroId) {
        HopDong hopDong = hopDongService.lay(hopDongId, chuTroId);
        if (hopDong.getTrangThai() != TrangThaiHopDong.HIEU_LUC) {
            throw new IllegalStateException("Hợp đồng đã kết thúc, không lập được hóa đơn");
        }
        if (hoaDonRepository.existsByHopDongIdAndThangAndNam(hopDongId, form.getThang(), form.getNam())) {
            throw new IllegalStateException("Hợp đồng này đã có hóa đơn tháng " + form.getThang() + "/" + form.getNam());
        }

        HoaDon hoaDon = new HoaDon();
        hoaDon.setHopDong(hopDong);
        hoaDon.setThang(form.getThang());
        hoaDon.setNam(form.getNam());
        hoaDon.setSoDien(form.getSoDien());
        hoaDon.setSoNuoc(form.getSoNuoc());
        hoaDon.setTienPhong(hopDong.getPhong().getGiaThue());
        hoaDon.setTongTien(tinhTong(hoaDon.getTienPhong(), form.getSoDien(), form.getSoNuoc(), hopDong));
        return hoaDonRepository.save(hoaDon);
    }

    @Transactional
    public HoaDon thanhToan(Long id, Long chuTroId) {
        HoaDon hoaDon = hoaDonRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        quyenSoHuuService.kiemTra(hoaDon.getHopDong().getPhong().getNhaTro().getChuTro(), chuTroId);
        hoaDon.setDaThanhToan(true);
        return hoaDon;
    }
}
