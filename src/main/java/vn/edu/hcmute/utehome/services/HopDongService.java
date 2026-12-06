package vn.edu.hcmute.utehome.services;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import lombok.RequiredArgsConstructor;
import vn.edu.hcmute.utehome.entity.HopDong;
import vn.edu.hcmute.utehome.entity.KhachThue;
import vn.edu.hcmute.utehome.entity.Phong;
import vn.edu.hcmute.utehome.entity.TrangThaiHopDong;
import vn.edu.hcmute.utehome.entity.TrangThaiPhong;
import vn.edu.hcmute.utehome.repository.HopDongRepository;
import vn.edu.hcmute.utehome.repository.KhachThueRepository;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class HopDongService {

    private final HopDongRepository hopDongRepository;
    private final KhachThueRepository khachThueRepository;
    private final PhongService phongService;
    private final QuyenSoHuuService quyenSoHuuService;

    public List<HopDong> dsCuaChuTro(Long chuTroId) {
        return hopDongRepository.findByPhongNhaTroChuTroId(chuTroId);
    }

    public List<HopDong> dsCuaKhach(Long userId) {
        return hopDongRepository.findByKhachThueTaiKhoanId(userId);
    }

    public HopDong lay(Long id, Long chuTroId) {
        HopDong hopDong = hopDongRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        quyenSoHuuService.kiemTra(hopDong.getPhong().getNhaTro().getChuTro(), chuTroId);
        return hopDong;
    }

    /** Chỉ phòng CON_TRONG mới lập được hợp đồng; lập xong phòng → DA_THUE. */
    @Transactional
    public HopDong lap(HopDong form, Long phongId, Long khachThueId, Long chuTroId) {
        Phong phong = phongService.lay(phongId, chuTroId);
        KhachThue khach = khachThueRepository.findById(khachThueId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        quyenSoHuuService.kiemTra(khach.getChuTro(), chuTroId);

        if (phong.getTrangThai() != TrangThaiPhong.CON_TRONG) {
            throw new IllegalStateException("Chỉ phòng còn trống mới lập được hợp đồng");
        }
        if (form.getNgayKetThuc() != null && form.getNgayKetThuc().isBefore(form.getNgayBatDau())) {
            throw new IllegalStateException("Ngày kết thúc phải sau ngày bắt đầu");
        }

        form.setId(null);
        form.setPhong(phong);
        form.setKhachThue(khach);
        form.setTrangThai(TrangThaiHopDong.HIEU_LUC);
        phong.setTrangThai(TrangThaiPhong.DA_THUE);
        return hopDongRepository.save(form);
    }

    /** Kết thúc hợp đồng → phòng CON_TRONG. */
    @Transactional
    public HopDong ketThuc(Long id, Long chuTroId) {
        HopDong hopDong = lay(id, chuTroId);
        if (hopDong.getTrangThai() != TrangThaiHopDong.HIEU_LUC) {
            throw new IllegalStateException("Hợp đồng đã kết thúc trước đó");
        }
        hopDong.setTrangThai(TrangThaiHopDong.DA_KET_THUC);
        LocalDate homNay = LocalDate.now();
        if (hopDong.getNgayKetThuc() == null || hopDong.getNgayKetThuc().isAfter(homNay)) {
            hopDong.setNgayKetThuc(homNay);
        }
        hopDong.getPhong().setTrangThai(TrangThaiPhong.CON_TRONG);
        return hopDong;
    }
}
