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

<<<<<<< HEAD
    /** Phòng / khách đã từng có hợp đồng thì không xóa được (giữ lịch sử). */
    boolean existsByPhongId(Long phongId);

    boolean existsByKhachThueId(Long khachThueId);

=======
>>>>>>> f4203a5c99135162978d682980ab9e89fac94bf5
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
