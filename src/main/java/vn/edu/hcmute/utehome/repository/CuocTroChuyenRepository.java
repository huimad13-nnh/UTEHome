package vn.edu.hcmute.utehome.repository;

<<<<<<< HEAD
import java.util.List;
=======
>>>>>>> f4203a5c99135162978d682980ab9e89fac94bf5
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import vn.edu.hcmute.utehome.entity.CuocTroChuyen;

public interface CuocTroChuyenRepository extends JpaRepository<CuocTroChuyen, Long> {
    Optional<CuocTroChuyen> findByGuestToken(String guestToken);
<<<<<<< HEAD

    List<CuocTroChuyen> findTop100ByOrderByBatDauDesc();
=======
>>>>>>> f4203a5c99135162978d682980ab9e89fac94bf5
}
