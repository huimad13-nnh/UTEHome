package vn.edu.hcmute.utehome.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import vn.edu.hcmute.utehome.entity.CuocTroChuyen;

public interface CuocTroChuyenRepository extends JpaRepository<CuocTroChuyen, Long> {
    Optional<CuocTroChuyen> findByGuestToken(String guestToken);

    List<CuocTroChuyen> findTop100ByOrderByBatDauDesc();
}
