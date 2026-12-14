package vn.edu.hcmute.utehome.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import vn.edu.hcmute.utehome.entity.ChiSoDienNuoc;

public interface ChiSoDienNuocRepository extends JpaRepository<ChiSoDienNuoc, Long> {
    Optional<ChiSoDienNuoc> findByPhongIdAndThangAndNam(Long phongId, int thang, int nam);

    /** Các kỳ trước tháng T của phòng, mới nhất trước (lấy phần tử đầu làm chỉ số cũ). */
    @Query("""
            select c from ChiSoDienNuoc c
            where c.phong.id = :phongId and (c.nam < :nam or (c.nam = :nam and c.thang < :thang))
            order by c.nam desc, c.thang desc
            """)
    List<ChiSoDienNuoc> dsKyTruoc(@Param("phongId") Long phongId, @Param("thang") int thang, @Param("nam") int nam);
}
