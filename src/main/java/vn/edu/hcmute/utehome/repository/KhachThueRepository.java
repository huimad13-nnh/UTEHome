package vn.edu.hcmute.utehome.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import vn.edu.hcmute.utehome.entity.KhachThue;
import vn.edu.hcmute.utehome.entity.TrangThaiUuTien;

public interface KhachThueRepository extends JpaRepository<KhachThue, Long> {
    List<KhachThue> findByChuTroId(Long chuTroId);

    /** BR-KT4: CCCD không trùng trong cùng chủ trọ. */
    boolean existsByChuTroIdAndCccd(Long chuTroId, String cccd);

    boolean existsByChuTroIdAndCccdAndIdNot(Long chuTroId, String cccd, Long id);

    /** Khách có tài khoản (để chủ trọ chọn người nhận thông báo). */
    List<KhachThue> findByChuTroIdAndTaiKhoanIsNotNull(Long chuTroId);

    /** Admin duyệt diện ưu tiên. */
    List<KhachThue> findByTrangThaiUuTien(TrangThaiUuTien trangThai);

        /** Khách thuê đăng nhập: tìm hồ sơ khách theo tài khoản. */
    Optional<KhachThue> findByTaiKhoanId(Long userId);
}
