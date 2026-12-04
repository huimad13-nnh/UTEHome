package vn.edu.hcmute.utehome.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.edu.hcmute.utehome.entity.TinNhan;

public interface TinNhanRepository extends JpaRepository<TinNhan, Long> {
    /** Toàn bộ cuộc trò chuyện giữa hai người, cũ trước mới sau. */
    @Query("""
            select t from TinNhan t
            where (t.nguoiGui.id = :a and t.nguoiNhan.id = :b)
               or (t.nguoiGui.id = :b and t.nguoiNhan.id = :a)
            order by t.thoiGian
            """)
    List<TinNhan> cuocTroChuyen(@Param("a") Long userA, @Param("b") Long userB);
}
