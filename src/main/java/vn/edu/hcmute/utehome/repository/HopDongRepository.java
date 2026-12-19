package vn.edu.hcmute.utehome.repository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import vn.edu.hcmute.utehome.entity.HopDong;
import vn.edu.hcmute.utehome.entity.TrangThaiHopDong;

public interface HopDongRepository extends JpaRepository<HopDong, Long> {
    List<HopDong> findByPhongNhaTroChuTroIdOrderByIdDesc(Long chuTroId);

    List<HopDong> findByPhongNhaTroChuTroIdAndTrangThai(Long chuTroId, TrangThaiHopDong trangThai);

    List<HopDong> findByKhachThueTaiKhoanIdOrderByIdDesc(Long userId);

    List<HopDong> findByPhongIdAndTrangThai(Long phongId, TrangThaiHopDong trangThai);

    /** Phòng / khách đã từng có hợp đồng thì không xóa được (giữ lịch sử). */
    boolean existsByPhongId(Long phongId);

    boolean existsByKhachThueId(Long khachThueId);

    long countByPhongNhaTroChuTroIdAndTrangThai(Long chuTroId, TrangThaiHopDong trangThai);

    /** Dashboard: hợp đồng hiệu lực sắp hết hạn. */
    List<HopDong> findByPhongNhaTroChuTroIdAndTrangThaiAndNgayKetThucBetweenOrderByNgayKetThuc(Long chuTroId,
            TrangThaiHopDong trangThai, LocalDate tu, LocalDate den);

    /** Số giường đang có người (KTX) của chủ trọ. */
    long countByPhongNhaTroChuTroIdAndTrangThaiAndPhongLoaiPhongIn(Long chuTroId, TrangThaiHopDong trangThai,
            Collection<vn.edu.hcmute.utehome.entity.LoaiPhong> dsLoai);

    /** "Còn N/M giường": số hợp đồng giữ chỗ theo từng phòng → [phongId, số lượng]. */
    @Query("""
            select h.phong.id, count(h) from HopDong h
            where h.phong.id in :dsPhongId and h.trangThai in :dsTrangThai group by h.phong.id
            """)
    List<Object[]> demTheoPhong(@Param("dsPhongId") Collection<Long> dsPhongId,
            @Param("dsTrangThai") Collection<TrangThaiHopDong> dsTrangThai);

    /** Đếm hợp đồng đang giữ chỗ của phòng (BR-HD1). */
    long countByPhongIdAndTrangThaiIn(Long phongId, Collection<TrangThaiHopDong> dsTrangThai);

    /** KTX: số hợp đồng có hiệu lực trong tháng để chia đều điện nước (BR-HĐ3). */
    @Query("""
            select count(h) from HopDong h
            where h.phong.id = :phongId
              and h.trangThai <> vn.edu.hcmute.utehome.entity.TrangThaiHopDong.CHO_XAC_NHAN
              and h.ngayBatDau <= :cuoiThang and h.ngayKetThuc >= :dauThang
            """)
    long demHopDongTrongThang(@Param("phongId") Long phongId,
            @Param("dauThang") LocalDate dauThang, @Param("cuoiThang") LocalDate cuoiThang);
}
