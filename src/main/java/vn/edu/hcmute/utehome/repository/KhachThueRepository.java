package vn.edu.hcmute.utehome.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import vn.edu.hcmute.utehome.entity.KhachThue;

public interface KhachThueRepository extends JpaRepository<KhachThue, Long> {
    List<KhachThue> findByChuTroId(Long chuTroId);

    /** Khách thuê đăng nhập: tìm hồ sơ khách theo tài khoản. */
    Optional<KhachThue> findByTaiKhoanId(Long userId);
}
