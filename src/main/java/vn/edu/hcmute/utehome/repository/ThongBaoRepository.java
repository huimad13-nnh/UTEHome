package vn.edu.hcmute.utehome.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import vn.edu.hcmute.utehome.entity.ThongBao;

public interface ThongBaoRepository extends JpaRepository<ThongBao, Long> {
    List<ThongBao> findByNguoiNhanIdOrderByThoiGianDesc(Long userId);

    List<ThongBao> findTop50ByNguoiGuiIdOrderByThoiGianDesc(Long userId);

    long countByNguoiNhanIdAndDaDocFalse(Long userId);

    @Modifying
    @Query("update ThongBao t set t.daDoc = true where t.nguoiNhan.id = :userId and t.daDoc = false")
    int danhDauDaDocTatCa(@Param("userId") Long userId);
}
