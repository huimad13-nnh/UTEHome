package vn.edu.hcmute.utehome.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import vn.edu.hcmute.utehome.entity.ThongBao;

public interface ThongBaoRepository extends JpaRepository<ThongBao, Long> {
    List<ThongBao> findByNguoiNhanIdOrderByThoiGianDesc(Long userId);

    long countByNguoiNhanIdAndDaDocFalse(Long userId);
}
