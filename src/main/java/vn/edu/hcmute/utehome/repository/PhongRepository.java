package vn.edu.hcmute.utehome.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.edu.hcmute.utehome.entity.Phong;
import vn.edu.hcmute.utehome.entity.TrangThaiPhong;

public interface PhongRepository extends JpaRepository<Phong, Long> {
    List<Phong> findByNhaTroId(Long nhaTroId);

    List<Phong> findByNhaTroChuTroId(Long chuTroId);

    /** Trang chủ: danh sách phòng còn trống. */
    List<Phong> findByTrangThai(TrangThaiPhong trangThai);

    long countByNhaTroChuTroIdAndTrangThai(Long chuTroId, TrangThaiPhong trangThai);
}
