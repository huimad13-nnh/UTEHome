package vn.edu.hcmute.utehome.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import vn.edu.hcmute.utehome.entity.TrangThaiYeuCau;
import vn.edu.hcmute.utehome.entity.YeuCau;

public interface YeuCauRepository extends JpaRepository<YeuCau, Long> {
    List<YeuCau> findByKhachThueChuTroIdOrderByThoiGianDesc(Long chuTroId);

    List<YeuCau> findByKhachThueChuTroIdAndTrangThai(Long chuTroId, TrangThaiYeuCau trangThai);

<<<<<<< HEAD
    long countByKhachThueChuTroIdAndTrangThai(Long chuTroId, TrangThaiYeuCau trangThai);

=======
>>>>>>> f4203a5c99135162978d682980ab9e89fac94bf5
    List<YeuCau> findByKhachThueTaiKhoanIdOrderByThoiGianDesc(Long userId);
}
