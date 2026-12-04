package vn.edu.hcmute.utehome.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.edu.hcmute.utehome.entity.HoaDon;

public interface HoaDonRepository extends JpaRepository<HoaDon, Long> {
    /** Quy tắc 1 hóa đơn / hợp đồng / tháng. */
    boolean existsByHopDongIdAndThangAndNam(Long hopDongId, int thang, int nam);

    List<HoaDon> findByHopDongPhongNhaTroChuTroIdOrderByNamDescThangDesc(Long chuTroId);

    List<HoaDon> findByHopDongPhongNhaTroChuTroIdAndDaThanhToan(Long chuTroId, boolean daThanhToan);

    List<HoaDon> findByHopDongKhachThueTaiKhoanIdOrderByNamDescThangDesc(Long userId);

    List<HoaDon> findByHopDongPhongNhaTroChuTroIdAndNamAndDaThanhToanTrue(Long chuTroId, int nam);
}
