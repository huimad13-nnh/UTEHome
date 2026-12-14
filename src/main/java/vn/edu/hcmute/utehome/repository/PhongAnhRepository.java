package vn.edu.hcmute.utehome.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import vn.edu.hcmute.utehome.entity.PhongAnh;

public interface PhongAnhRepository extends JpaRepository<PhongAnh, Long> {
    long countByPhongId(Long phongId);
}
