package vn.edu.hcmute.utehome.repository;

import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import vn.edu.hcmute.utehome.entity.HoaDon;
import vn.edu.hcmute.utehome.entity.TrangThaiHoaDon;

public interface HoaDonRepository extends JpaRepository<HoaDon, Long> {
    /** Quy tắc 1 hóa đơn / hợp đồng / tháng. */
    boolean existsByHopDongIdAndThangAndNam(Long hopDongId, int thang, int nam);

    List<HoaDon> findByHopDongPhongNhaTroChuTroIdOrderByNamDescThangDesc(Long chuTroId);

    List<HoaDon> findByHopDongKhachThueTaiKhoanIdOrderByNamDescThangDesc(Long userId);

    /** Hóa đơn còn nợ của hợp đồng (BR-HĐ5, BR-HD6). */
    List<HoaDon> findByHopDongIdAndTrangThaiIn(Long hopDongId, Collection<TrangThaiHoaDon> dsTrangThai);

    /** Dashboard. */
    List<HoaDon> findByHopDongPhongNhaTroChuTroIdAndTrangThaiIn(Long chuTroId, Collection<TrangThaiHoaDon> dsTrangThai);

    List<HoaDon> findByHopDongPhongNhaTroChuTroIdAndNam(Long chuTroId, int nam);
}
