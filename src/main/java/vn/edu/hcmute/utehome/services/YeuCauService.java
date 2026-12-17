package vn.edu.hcmute.utehome.services;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import lombok.RequiredArgsConstructor;
import vn.edu.hcmute.utehome.entity.KhachThue;
import vn.edu.hcmute.utehome.entity.LoaiYeuCau;
import vn.edu.hcmute.utehome.entity.TrangThaiYeuCau;
import vn.edu.hcmute.utehome.entity.YeuCau;
import vn.edu.hcmute.utehome.repository.KhachThueRepository;
import vn.edu.hcmute.utehome.repository.YeuCauRepository;

/** Yêu cầu khách thuê gửi chủ trọ (sửa thông tin, sửa chữa, khác). */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class YeuCauService {
    private final YeuCauRepository yeuCauRepository;
    private final KhachThueRepository khachThueRepository;
    private final ThongBaoService thongBaoService;
    private final QuyenSoHuuService quyenSoHuuService;

    public List<YeuCau> dsCuaKhach(Long userId) {
        return yeuCauRepository.findByKhachThueTaiKhoanIdOrderByThoiGianDesc(userId);
    }

    public List<YeuCau> dsCuaChuTro(Long chuTroId) {
        return yeuCauRepository.findByKhachThueChuTroIdOrderByThoiGianDesc(chuTroId);
    }

    public long demChoDuyet(Long chuTroId) {
        return yeuCauRepository.countByKhachThueChuTroIdAndTrangThai(chuTroId, TrangThaiYeuCau.CHO_DUYET);
    }

    /** Khách gửi yêu cầu, báo cho chủ trọ. */
    @Transactional
    public YeuCau gui(Long userId, LoaiYeuCau loai, String noiDung) {
        if (loai == null || noiDung == null || noiDung.isBlank()) {
            throw new IllegalStateException("Chọn loại và nhập nội dung yêu cầu");
        }
        KhachThue khach = khachThueRepository.findByTaiKhoanId(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tài khoản chưa gắn hồ sơ khách thuê"));
        YeuCau yc = new YeuCau();
        yc.setKhachThue(khach);
        yc.setLoai(loai);
        yc.setNoiDung(noiDung.trim());
        yc = yeuCauRepository.save(yc);
        thongBaoService.gui(khach.getTaiKhoan(), khach.getChuTro(), "Yêu cầu mới từ " + khach.getHoTen(),
                tenLoai(loai) + ": " + yc.getNoiDung());
        return yc;
    }

    /** Chủ trọ duyệt / từ chối, báo lại cho khách. SUA_THONG_TIN: duyệt rồi chủ trọ sửa hồ sơ (BR-KT1). */
    @Transactional
    public YeuCau xuLy(Long id, Long chuTroId, boolean duyet, String phanHoi) {
        YeuCau yc = yeuCauRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        KhachThue khach = yc.getKhachThue();
        quyenSoHuuService.kiemTra(khach.getChuTro(), chuTroId);
        if (yc.getTrangThai() != TrangThaiYeuCau.CHO_DUYET) {
            throw new IllegalStateException("Yêu cầu đã được xử lý");
        }
        if (!duyet && (phanHoi == null || phanHoi.isBlank())) {
            throw new IllegalStateException("Từ chối cần ghi lý do");
        }
        yc.setTrangThai(duyet ? TrangThaiYeuCau.DA_DUYET : TrangThaiYeuCau.TU_CHOI);
        yc.setPhanHoi(phanHoi == null || phanHoi.isBlank() ? null : phanHoi.trim());
        thongBaoService.gui(khach.getChuTro(), khach.getTaiKhoan(),
                "Yêu cầu " + tenLoai(yc.getLoai()).toLowerCase() + (duyet ? " đã được duyệt" : " bị từ chối"),
                yc.getPhanHoi() == null ? yc.getNoiDung() : yc.getPhanHoi());
        return yc;
    }

    static String tenLoai(LoaiYeuCau loai) {
        return switch (loai) {
            case SUA_THONG_TIN -> "Sửa thông tin";
            case SUA_CHUA -> "Sửa chữa";
            case KHAC -> "Khác";
        };
    }
}
