package vn.edu.hcmute.utehome.repository;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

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

    /** Dashboard: theo tháng của năm → [thang, đã thu, phát sinh (tongTien − nợ kỳ trước)]. */
    @Query("""
            select h.thang, coalesce(sum(h.daTra), 0), coalesce(sum(h.tongTien - h.noKyTruoc), 0)
            from HoaDon h where h.hopDong.phong.nhaTro.chuTro.id = :chuTroId and h.nam = :nam
            group by h.thang order by h.thang
            """)
    List<Object[]> thongKeTheoThang(@Param("chuTroId") Long chuTroId, @Param("nam") int nam);

    /** Dashboard: tổng công nợ của các hóa đơn còn mở. */
    @Query("""
            select coalesce(sum(h.tongTien - h.daTra), 0) from HoaDon h
            where h.hopDong.phong.nhaTro.chuTro.id = :chuTroId and h.trangThai in :dsTrangThai
            """)
    BigDecimal tongConNo(@Param("chuTroId") Long chuTroId, @Param("dsTrangThai") Collection<TrangThaiHoaDon> dsTrangThai);
}
