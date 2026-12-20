package vn.edu.hcmute.utehome.services;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import lombok.RequiredArgsConstructor;
import vn.edu.hcmute.utehome.entity.*;
import vn.edu.hcmute.utehome.repository.HoaDonRepository;
import vn.edu.hcmute.utehome.repository.HopDongRepository;
import vn.edu.hcmute.utehome.repository.KhachThueRepository;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class HopDongService {
    static final List<TrangThaiHopDong> DANG_GIU_CHO = List.of(TrangThaiHopDong.CHO_XAC_NHAN, TrangThaiHopDong.HIEU_LUC);
    static final List<TrangThaiHoaDon> HOA_DON_CON_NO = List.of(TrangThaiHoaDon.CHUA_THANH_TOAN,
            TrangThaiHoaDon.THANH_TOAN_MOT_PHAN);

    private final HopDongRepository hopDongRepository;
    private final KhachThueRepository khachThueRepository;
    private final HoaDonRepository hoaDonRepository;
    private final PhongService phongService;
    private final QuyenSoHuuService quyenSoHuuService;
    private final CloudinaryService cloudinaryService;

    public List<HopDong> dsCuaChuTro(Long chuTroId) {
        return hopDongRepository.findByPhongNhaTroChuTroIdOrderByIdDesc(chuTroId);
    }

    public List<HopDong> dsHieuLucCuaChuTro(Long chuTroId) {
        return hopDongRepository.findByPhongNhaTroChuTroIdAndTrangThai(chuTroId, TrangThaiHopDong.HIEU_LUC);
    }

    public List<HopDong> dsCuaKhach(Long userId) {
        return hopDongRepository.findByKhachThueTaiKhoanIdOrderByIdDesc(userId);
    }

    public HopDong lay(Long id, Long chuTroId) {
        HopDong hopDong = hopDongRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        quyenSoHuuService.kiemTra(hopDong.getPhong().getNhaTro().getChuTro(), chuTroId);
        return hopDong;
    }

    /** Khách thuê chỉ thao tác hợp đồng của mình (BR-Q2). */
    public HopDong layCuaKhach(Long id, Long userId) {
        HopDong hopDong = hopDongRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        quyenSoHuuService.kiemTra(hopDong.getKhachThue().getTaiKhoan(), userId);
        return hopDong;
    }

    /** BR-HD1, BR-HD5, BR-HD7. Lập xong ở trạng thái CHO_XAC_NHAN, phòng chưa đổi. */
    @Transactional
    public HopDong lap(HopDong form, Long phongId, Long khachThueId, Long chuTroId) {
        Phong phong = phongService.layDeCapNhat(phongId, chuTroId);
        KhachThue khach = khachThueRepository.findById(khachThueId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        quyenSoHuuService.kiemTra(khach.getChuTro(), chuTroId);

        if (phong.getTrangThai() != TrangThaiPhong.CON_TRONG) {
            throw new IllegalStateException("Chỉ phòng còn trống mới lập được hợp đồng");
        }
        if (khach.getTaiKhoan() == null) {
            throw new IllegalStateException("Khách chưa có tài khoản, hãy tạo tài khoản để khách xác nhận hợp đồng");
        }
        kiemTraGioiTinh(phong.getLoaiPhong(), khach.getGioiTinh());
        if (hopDongRepository.countByPhongIdAndTrangThaiIn(phongId, DANG_GIU_CHO) >= phong.sucChuaHopDong()) {
            throw new IllegalStateException(phong.getLoaiPhong().isTheoGiuong()
                    ? "Phòng đã hết giường trống"
                    : "Phòng đã có hợp đồng đang chờ xác nhận hoặc đang hiệu lực");
        }
        if (form.getNgayKetThuc() == null || !form.getNgayKetThuc().isAfter(form.getNgayBatDau())) {
            throw new IllegalStateException("Ngày kết thúc phải sau ngày bắt đầu");
        }

        form.setId(null);
        form.setPhong(phong);
        form.setKhachThue(khach);
        form.setGiaThue(phong.getGiaThue());
        form.setTrangThai(TrangThaiHopDong.CHO_XAC_NHAN);
        form.setAnhHopDongUrl(null);
        form.setAnhHopDongPublicId(null);
        form.setChuTroXacNhanLuc(null);
        form.setKhachXacNhanLuc(null);
        return hopDongRepository.save(form);
    }

    /** BR-HD7: KTX nam chỉ nhận nam, KTX nữ chỉ nhận nữ. */
    static void kiemTraGioiTinh(LoaiPhong loai, GioiTinh gioiTinh) {
        if (loai == LoaiPhong.KTX_NAM && gioiTinh != GioiTinh.NAM) {
            throw new IllegalStateException("Phòng KTX nam chỉ nhận khách nam");
        }
        if (loai == LoaiPhong.KTX_NU && gioiTinh != GioiTinh.NU) {
            throw new IllegalStateException("Phòng KTX nữ chỉ nhận khách nữ");
        }
    }

    /** Chủ trọ xác nhận, bắt buộc đã có ảnh hợp đồng (BR-HD2). anhUrl null = giữ ảnh cũ. */
    @Transactional
    public HopDong xacNhanChuTro(Long id, Long chuTroId, String anhUrl, String anhPublicId) {
        HopDong hopDong = lay(id, chuTroId);
        kiemTraChoXacNhan(hopDong);
        if (anhUrl != null) {
            cloudinaryService.xoa(hopDong.getAnhHopDongPublicId()); // BR-ANH3
            hopDong.setAnhHopDongUrl(anhUrl);
            hopDong.setAnhHopDongPublicId(anhPublicId);
        }
        if (hopDong.getAnhHopDongUrl() == null) {
            throw new IllegalStateException("Cần tải ảnh hợp đồng trước khi xác nhận");
        }
        hopDong.setChuTroXacNhanLuc(LocalDateTime.now());
        kichHoatNeuDu(hopDong);
        return hopDong;
    }

    @Transactional
    public HopDong xacNhanKhach(Long id, Long userId) {
        HopDong hopDong = layCuaKhach(id, userId);
        kiemTraChoXacNhan(hopDong);
        hopDong.setKhachXacNhanLuc(LocalDateTime.now());
        kichHoatNeuDu(hopDong);
        return hopDong;
    }

    /** BR-HD3: chỉ hủy được hợp đồng chưa có hiệu lực. */
    @Transactional
    public void huy(Long id, Long chuTroId) {
        HopDong hopDong = lay(id, chuTroId);
        kiemTraChoXacNhan(hopDong);
        hopDongRepository.delete(hopDong);
        cloudinaryService.xoa(hopDong.getAnhHopDongPublicId());
    }

    /** BR-HD3, BR-HD6: không kết thúc khi khách còn nợ. */
    @Transactional
    public HopDong ketThuc(Long id, Long chuTroId) {
        HopDong hopDong = lay(id, chuTroId);
        if (hopDong.getTrangThai() != TrangThaiHopDong.HIEU_LUC) {
            throw new IllegalStateException("Chỉ kết thúc được hợp đồng đang hiệu lực");
        }
        BigDecimal conNo = tinhConNo(hopDong.getId());
        if (conNo.signum() > 0) {
            throw new IllegalStateException("Khách còn nợ " + String.format("%,.0f", conNo) + " đ, chưa thể kết thúc hợp đồng");
        }
        hopDong.setTrangThai(TrangThaiHopDong.DA_KET_THUC);
        LocalDate homNay = LocalDate.now();
        if (hopDong.getNgayKetThuc().isAfter(homNay)) {
            hopDong.setNgayKetThuc(homNay.isAfter(hopDong.getNgayBatDau()) ? homNay : hopDong.getNgayBatDau().plusDays(1));
        }
        hopDongRepository.saveAndFlush(hopDong);
        capNhatTrangThaiPhong(hopDong.getPhong());
        return hopDong;
    }

    public BigDecimal tinhConNo(Long hopDongId) {
        return hoaDonRepository.findByHopDongIdAndTrangThaiIn(hopDongId, HOA_DON_CON_NO).stream()
                .map(HoaDon::getConNo)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private void kiemTraChoXacNhan(HopDong hopDong) {
        if (hopDong.getTrangThai() != TrangThaiHopDong.CHO_XAC_NHAN) {
            throw new IllegalStateException("Hợp đồng không ở trạng thái chờ xác nhận");
        }
    }

    /** Đủ ảnh + 2 bên xác nhận → HIEU_LUC, cập nhật phòng (BR-HD2). */
    private void kichHoatNeuDu(HopDong hopDong) {
        if (hopDong.getAnhHopDongUrl() != null && hopDong.getChuTroXacNhanLuc() != null
                && hopDong.getKhachXacNhanLuc() != null) {
            hopDong.setTrangThai(TrangThaiHopDong.HIEU_LUC);
            hopDongRepository.saveAndFlush(hopDong);
            capNhatTrangThaiPhong(hopDong.getPhong());
        }
    }

    /** Thuê nguyên phòng: có hợp đồng hiệu lực → DA_THUE. KTX: đủ số giường → DA_THUE. */
    void capNhatTrangThaiPhong(Phong phong) {
        if (phong.getTrangThai() == TrangThaiPhong.DANG_SUA) {
            return;
        }
        long soHieuLuc = hopDongRepository.countByPhongIdAndTrangThaiIn(phong.getId(), List.of(TrangThaiHopDong.HIEU_LUC));
        phong.setTrangThai(soHieuLuc >= phong.sucChuaHopDong() ? TrangThaiPhong.DA_THUE : TrangThaiPhong.CON_TRONG);
    }
}
