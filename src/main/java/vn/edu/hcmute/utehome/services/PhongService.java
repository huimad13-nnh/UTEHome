package vn.edu.hcmute.utehome.services;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import lombok.RequiredArgsConstructor;
import vn.edu.hcmute.utehome.entity.NhaTro;
import vn.edu.hcmute.utehome.entity.Phong;
import vn.edu.hcmute.utehome.entity.PhongAnh;
import vn.edu.hcmute.utehome.entity.TrangThaiPhong;
import vn.edu.hcmute.utehome.repository.HopDongRepository;
import vn.edu.hcmute.utehome.repository.NhaTroRepository;
import vn.edu.hcmute.utehome.repository.PhongAnhRepository;
import vn.edu.hcmute.utehome.repository.PhongRepository;
import vn.edu.hcmute.utehome.services.CloudinaryService.KetQuaUpload;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PhongService {
    private final PhongRepository phongRepository;
    private final NhaTroRepository nhaTroRepository;
    private final PhongAnhRepository phongAnhRepository;
    private final HopDongRepository hopDongRepository;
    private final CloudinaryService cloudinaryService;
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

    /**
     * "Còn N/M giường": số hợp đồng giữ chỗ (chờ xác nhận + hiệu lực) của các phòng thuê theo giường.
     * Key = phongId; phòng không có trong map = 0.
     */
    public Map<Long, Long> demGiuCho(List<Phong> dsPhong) {
        List<Long> dsId = dsPhong.stream().filter(p -> p.getLoaiPhong().isTheoGiuong()).map(Phong::getId).toList();
        Map<Long, Long> kq = new HashMap<>();
        if (!dsId.isEmpty()) {
            for (Object[] dong : hopDongRepository.demTheoPhong(dsId, HopDongService.DANG_GIU_CHO)) {
                kq.put((Long) dong[0], ((Number) dong[1]).longValue());
            }
        }
        return kq;
    }

    public List<Phong> dsCuaChuTro(Long chuTroId) {
        return phongRepository.findByNhaTroChuTroId(chuTroId);
    }

    /** Phòng của một nhà trọ (kiểm tra nhà trọ thuộc chủ trọ). */
    public List<Phong> dsCuaNhaTro(Long nhaTroId, Long chuTroId) {
        NhaTro nhaTro = nhaTroRepository.findById(nhaTroId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        quyenSoHuuService.kiemTra(nhaTro.getChuTro(), chuTroId);
        return phongRepository.findByNhaTroId(nhaTroId);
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

    /** Thêm mới (form.id == null) hoặc cập nhật phòng. BR-PH2, BR-PH5. */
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
        if (phong.getId() != null) {
            // BR-PH5: phòng đang có hợp đồng giữ chỗ không đổi loại, không giảm số giường dưới số người đang ở
            long dangGiuCho = hopDongRepository.countByPhongIdAndTrangThaiIn(phong.getId(), HopDongService.DANG_GIU_CHO);
            if (dangGiuCho > 0 && phong.getLoaiPhong() != form.getLoaiPhong()) {
                throw new IllegalStateException("Phòng đang có hợp đồng, không đổi được loại phòng");
            }
            if (dangGiuCho > form.getSoNguoiToiDa()) {
                throw new IllegalStateException("Phòng đang có " + dangGiuCho + " hợp đồng, số người tối đa không được nhỏ hơn");
            }
        }
        phong.setSoPhong(form.getSoPhong().trim());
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

    /** BR-PH4: chỉ xóa phòng chưa từng có hợp đồng; xóa luôn ảnh trên Cloudinary. */
    @Transactional
    public void xoa(Long id, Long chuTroId) {
        Phong phong = lay(id, chuTroId);
        if (hopDongRepository.existsByPhongId(id)) {
            throw new IllegalStateException("Phòng đã có hợp đồng, không xóa được (có thể đặt trạng thái Đang sửa)");
        }
        List<String> dsPublicId = phong.getDsAnh().stream().map(PhongAnh::getPublicId).toList();
        phongRepository.delete(phong);
        dsPublicId.forEach(cloudinaryService::xoa);
    }

    /** BR-PH1: mỗi phòng tối đa 5 ảnh. Khóa phòng để 2 request cùng lúc không vượt quá, kiểm tra trước khi upload. */
    @Transactional
    public void themAnh(Long phongId, Long chuTroId, List<MultipartFile> dsFile) {
        Phong phong = layDeCapNhat(phongId, chuTroId);
        List<MultipartFile> dsHopLe = dsFile == null ? List.of() : dsFile.stream().filter(f -> !f.isEmpty()).toList();
        if (dsHopLe.isEmpty()) {
            throw new IllegalStateException("Chưa chọn ảnh");
        }
        long daCo = phongAnhRepository.countByPhongId(phongId);
        if (daCo + dsHopLe.size() > Phong.SO_ANH_TOI_DA) {
            throw new IllegalStateException("Mỗi phòng tối đa " + Phong.SO_ANH_TOI_DA + " ảnh (đang có " + daCo + ")");
        }
        List<PhongAnh> dsAnh = phong.getDsAnh();
        int thuTu = dsAnh.isEmpty() ? 0 : dsAnh.get(dsAnh.size() - 1).getThuTu() + 1;
        for (MultipartFile file : dsHopLe) {
            KetQuaUpload kq = cloudinaryService.upload(file, "phong");
            PhongAnh anh = new PhongAnh();
            anh.setUrl(kq.url());
            anh.setPublicId(kq.publicId());
            anh.setThuTu(thuTu++);
            anh.setPhong(phong);
            dsAnh.add(anh);
        }
        phongRepository.save(phong);
    }

    /** BR-PH7: ảnh đại diện là ảnh đầu tiên theo thuTu. */
    @Transactional
    public void datAnhDaiDien(Long anhId, Long chuTroId) {
        PhongAnh anh = layAnh(anhId, chuTroId);
        PhongAnh dauTien = anh.getPhong().getDsAnh().get(0);
        if (!dauTien.getId().equals(anhId)) {
            anh.setThuTu(dauTien.getThuTu() - 1); // thuTu chỉ dùng để sắp xếp, âm cũng được
        }
    }

    private PhongAnh layAnh(Long anhId, Long chuTroId) {
        PhongAnh anh = phongAnhRepository.findById(anhId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        quyenSoHuuService.kiemTra(anh.getPhong().getNhaTro().getChuTro(), chuTroId);
        return anh;
    }

    @Transactional
    public void xoaAnh(Long anhId, Long chuTroId) {
        PhongAnh anh = layAnh(anhId, chuTroId);
        anh.getPhong().getDsAnh().remove(anh); // orphanRemoval xóa dòng
        cloudinaryService.xoa(anh.getPublicId());
    }
}
