package vn.edu.hcmute.utehome.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.edu.hcmute.utehome.entity.User;
import vn.edu.hcmute.utehome.entity.VaiTro;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);

    List<User> findByVaiTro(VaiTro vaiTro);
}
