package vn.edu.hcmute.utehome.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import vn.edu.hcmute.utehome.entity.NhaTro;

public interface NhaTroRepository extends JpaRepository<NhaTro, Long> {
    List<NhaTro> findByChuTroId(Long chuTroId);

    /** Bộ lọc khu vực ở trang công khai: chỉ các tỉnh / phường đang có nhà trọ. */
    @Query("select distinct n.tinhThanh from NhaTro n order by n.tinhThanh")
    List<String> dsTinhThanh();

    @Query("select distinct n.phuongXa from NhaTro n where n.tinhThanh = :tinhThanh order by n.phuongXa")
    List<String> dsPhuongXa(@Param("tinhThanh") String tinhThanh);
}
