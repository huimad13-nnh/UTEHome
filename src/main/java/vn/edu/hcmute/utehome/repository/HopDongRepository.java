package vn.edu.hcmute.utehome.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.edu.hcmute.utehome.entity.HopDong;
import vn.edu.hcmute.utehome.entity.TrangThaiHopDong;

public interface HopDongRepository extends JpaRepository<HopDong, Long> {
    List<HopDong> findByPhongNhaTroChuTroId(Long chuTroId);

    List<HopDong> findByKhachThueTaiKhoanId(Long userId);

    boolean existsByPhongIdAndTrangThai(Long phongId, TrangThaiHopDong trangThai);
}
