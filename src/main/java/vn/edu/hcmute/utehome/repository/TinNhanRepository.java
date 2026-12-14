package vn.edu.hcmute.utehome.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import vn.edu.hcmute.utehome.entity.TinNhan;

public interface TinNhanRepository extends JpaRepository<TinNhan, Long> {
    List<TinNhan> findByCuocTroChuyenIdOrderByThoiGian(Long cuocTroChuyenId);
}
