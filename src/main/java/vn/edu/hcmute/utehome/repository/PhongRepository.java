package vn.edu.hcmute.utehome.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;
import vn.edu.hcmute.utehome.entity.Phong;
import vn.edu.hcmute.utehome.entity.TrangThaiPhong;

public interface PhongRepository extends JpaRepository<Phong, Long> {
    List<Phong> findByNhaTroId(Long nhaTroId);

    List<Phong> findByNhaTroChuTroId(Long chuTroId);

    List<Phong> findByNhaTroChuTroIdAndTrangThai(Long chuTroId, TrangThaiPhong trangThai);

    /** Khóa dòng phòng khi lập / xác nhận hợp đồng để 2 request không vượt sức chứa (BR-HD1). */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Phong p where p.id = :id")
    Optional<Phong> findByIdForUpdate(@Param("id") Long id);

    /**
     * Trang công khai: phòng còn trống hoặc có ngày có thể vào, kèm nhà trọ (tránh N+1).
     * Lọc theo khu vực, tham số null = không lọc.
     */
    @Query("""
            select p from Phong p join fetch p.nhaTro n join fetch n.chuTro
            where (p.trangThai = vn.edu.hcmute.utehome.entity.TrangThaiPhong.CON_TRONG
                   or (p.ngayCoTheVao is not null and p.trangThai <> vn.edu.hcmute.utehome.entity.TrangThaiPhong.DANG_SUA))
              and (:tinhThanh is null or n.tinhThanh = :tinhThanh)
              and (:phuongXa is null or n.phuongXa = :phuongXa)
            order by n.tinhThanh, n.phuongXa, n.ten, p.soPhong
            """)
    List<Phong> dsCongKhai(@Param("tinhThanh") String tinhThanh, @Param("phuongXa") String phuongXa);

    boolean existsByNhaTroId(Long nhaTroId);

    long countByNhaTroChuTroId(Long chuTroId);

    /** Tổng số giường các phòng KTX của chủ trọ. */
    @Query("select coalesce(sum(p.soNguoiToiDa), 0) from Phong p where p.nhaTro.chuTro.id = :chuTroId and p.loaiPhong in :dsLoai")
    long tongGiuong(@Param("chuTroId") Long chuTroId,
            @Param("dsLoai") java.util.Collection<vn.edu.hcmute.utehome.entity.LoaiPhong> dsLoai);

    long countByNhaTroChuTroIdAndTrangThai(Long chuTroId, TrangThaiPhong trangThai);
}
