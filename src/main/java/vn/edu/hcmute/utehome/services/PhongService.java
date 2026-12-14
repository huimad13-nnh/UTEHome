package vn.edu.hcmute.utehome.services;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import lombok.RequiredArgsConstructor;
import vn.edu.hcmute.utehome.entity.NhaTro;
import vn.edu.hcmute.utehome.entity.Phong;
import vn.edu.hcmute.utehome.entity.TrangThaiPhong;
import vn.edu.hcmute.utehome.repository.NhaTroRepository;
import vn.edu.hcmute.utehome.repository.PhongRepository;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PhongService {
    private final PhongRepository phongRepository;
    private final NhaTroRepository nhaTroRepository;
    private final QuyenSoHuuService quyenSoHuuService;

    /** Trang công khai: phòng còn trống hoặc có ngày có thể vào, lọc theo khu vực (rỗng = tất cả). */
    public List<Phong> dsCongKhai(String tinhThanh, String phuongXa) {
        return phongRepository.dsCongKhai(rongThanhNull(tinhThanh), rongThanhNull(phuongXa));
    }

    public List<String> dsTinhThanh() {
        return nhaTroRepository.dsTinhThanh();
    }

    public List<String> dsPhuongXa(String tinhThanh) {
        return tinhThanh == null || tinhThanh.isBlank() ? List.of() : nhaTroRepository.dsPhuongXa(tinhThanh);
    }

    private static String rongThanhNull(String s) {
        return s == null || s.isBlank() ? null : s;
    }

    public List<Phong> dsCuaChuTro(Long chuTroId) {
        return phongRepository.findByNhaTroChuTroId(chuTroId);
    }

    public List<Phong> dsConTrongCuaChuTro(Long chuTroId) {
        return phongRepository.findByNhaTroChuTroIdAndTrangThai(chuTroId, TrangThaiPhong.CON_TRONG);
    }

    public Phong lay(Long id, Long chuTroId) {
        Phong phong = phongRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        quyenSoHuuService.kiemTra(phong.getNhaTro().getChuTro(), chuTroId);
        return phong;
    }

    /** Lấy phòng và khóa dòng tới hết transaction (dùng khi lập / xác nhận hợp đồng). */
    @Transactional
    public Phong layDeCapNhat(Long id, Long chuTroId) {
        Phong phong = phongRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        quyenSoHuuService.kiemTra(phong.getNhaTro().getChuTro(), chuTroId);
        return phong;
    }

    /** Thêm mới (form.id == null) hoặc cập nhật phòng. BR-PH2: DA_THUE chỉ do hợp đồng đổi. */
    @Transactional
    public Phong luu(Phong form, Long nhaTroId, Long chuTroId) {
        NhaTro nhaTro = nhaTroRepository.findById(nhaTroId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        quyenSoHuuService.kiemTra(nhaTro.getChuTro(), chuTroId);
        Phong phong = form.getId() == null ? new Phong() : lay(form.getId(), chuTroId);
        TrangThaiPhong trangThaiMoi = form.getTrangThai() == null ? TrangThaiPhong.CON_TRONG : form.getTrangThai();
        if (phong.getTrangThai() == TrangThaiPhong.DA_THUE && trangThaiMoi != TrangThaiPhong.DA_THUE) {
            throw new IllegalStateException("Phòng đang có hợp đồng, hãy kết thúc hợp đồng trước khi đổi trạng thái");
        }
        if (phong.getTrangThai() != TrangThaiPhong.DA_THUE && trangThaiMoi == TrangThaiPhong.DA_THUE) {
            throw new IllegalStateException("Phòng chỉ chuyển sang Đã thuê khi hợp đồng có hiệu lực");
        }
        phong.setSoPhong(form.getSoPhong());
        phong.setLoaiPhong(form.getLoaiPhong());
        phong.setGiaThue(form.getGiaThue());
        phong.setDienTich(form.getDienTich());
        phong.setSoNguoiToiDa(form.getSoNguoiToiDa());
        phong.setQuyDinh(form.getQuyDinh());
        phong.setThongTinKhac(form.getThongTinKhac());
        phong.setNgayCoTheVao(form.getNgayCoTheVao());
        phong.setTrangThai(trangThaiMoi);
        phong.setNhaTro(nhaTro);
        return phongRepository.save(phong);
    }
}
