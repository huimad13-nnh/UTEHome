package vn.edu.hcmute.utehome.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.edu.hcmute.utehome.entity.NhaTro;

public interface NhaTroRepository extends JpaRepository<NhaTro, Long> {
    List<NhaTro> findByChuTroId(Long chuTroId);
}
