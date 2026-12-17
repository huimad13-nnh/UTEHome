package vn.edu.hcmute.utehome.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import vn.edu.hcmute.utehome.entity.User;
import vn.edu.hcmute.utehome.entity.VaiTro;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);

    List<User> findByVaiTro(VaiTro vaiTro);

    long countByVaiTroAndEnabledTrue(VaiTro vaiTro);

    /** Admin tìm tài khoản theo vai trò (null = tất cả) và từ khóa (username / họ tên / SĐT). */
    @Query("""
            select u from User u
            where (:vaiTro is null or u.vaiTro = :vaiTro)
              and (:tuKhoa is null or lower(u.username) like lower(concat('%', :tuKhoa, '%'))
                   or lower(u.hoTen) like lower(concat('%', :tuKhoa, '%'))
                   or u.soDienThoai like concat('%', :tuKhoa, '%'))
            order by u.vaiTro, u.username
            """)
    List<User> timKiem(@Param("vaiTro") VaiTro vaiTro, @Param("tuKhoa") String tuKhoa);
}
