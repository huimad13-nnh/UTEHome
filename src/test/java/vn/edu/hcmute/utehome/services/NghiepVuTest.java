package vn.edu.hcmute.utehome.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import vn.edu.hcmute.utehome.dto.HoaDonForm;
import vn.edu.hcmute.utehome.entity.*;
import vn.edu.hcmute.utehome.repository.*;

/** Kiểm tra các quy tắc nghiệp vụ trong CLAUDE.md (không cần database). */
class NghiepVuTest {

    PhongRepository phongRepo = mock(PhongRepository.class);
    NhaTroRepository nhaTroRepo = mock(NhaTroRepository.class);
    KhachThueRepository khachRepo = mock(KhachThueRepository.class);
    HopDongRepository hopDongRepo = mock(HopDongRepository.class);
    HoaDonRepository hoaDonRepo = mock(HoaDonRepository.class);
    ChiSoDienNuocRepository chiSoRepo = mock(ChiSoDienNuocRepository.class);
    PhongAnhRepository phongAnhRepo = mock(PhongAnhRepository.class);
    UserRepository userRepo = mock(UserRepository.class);
    CloudinaryService cloudinary = mock(CloudinaryService.class);
    PasswordEncoder encoder = mock(PasswordEncoder.class);
    ThongBaoRepository thongBaoRepo = mock(ThongBaoRepository.class);
    YeuCauRepository yeuCauRepo = mock(YeuCauRepository.class);
    SimpMessagingTemplate messaging = mock(SimpMessagingTemplate.class);

    QuyenSoHuuService quyen = new QuyenSoHuuService();
    PhongService phongService = new PhongService(phongRepo, nhaTroRepo, phongAnhRepo, hopDongRepo, cloudinary, quyen);
    NhaTroService nhaTroService = new NhaTroService(nhaTroRepo, phongRepo, userRepo, quyen);
    ThongBaoService thongBaoService = new ThongBaoService(thongBaoRepo, hopDongRepo, khachRepo, userRepo, quyen, messaging);
    KhachThueService khachThueService = new KhachThueService(khachRepo, userRepo, hopDongRepo, encoder, quyen,
            cloudinary, thongBaoService);
    YeuCauService yeuCauService = new YeuCauService(yeuCauRepo, khachRepo, thongBaoService, quyen);
    CuocTroChuyenRepository cuocRepo = mock(CuocTroChuyenRepository.class);
    TinNhanRepository tinNhanRepo = mock(TinNhanRepository.class);
    ChatService chatService = new ChatService(cuocRepo, tinNhanRepo, userRepo, messaging);
    TaiKhoanService taiKhoanService = new TaiKhoanService(userRepo, encoder);
    DashboardService dashboardService = new DashboardService(phongRepo, hopDongRepo, hoaDonRepo, yeuCauRepo);
    HopDongService hopDongService = new HopDongService(hopDongRepo, khachRepo, hoaDonRepo, phongService, quyen, cloudinary);
    ChiSoService chiSoService = new ChiSoService(chiSoRepo, hopDongService);
    HoaDonService hoaDonService = new HoaDonService(hoaDonRepo, hopDongRepo, hopDongService, chiSoService, quyen);

    User chu = user(1L);
    User taiKhoanKhach = user(5L);
    Phong phong;
    KhachThue khach;

    static User user(Long id) {
        User u = new User();
        u.setId(id);
        return u;
    }

    @BeforeEach
    void setUp() {
        NhaTro nhaTro = new NhaTro();
        nhaTro.setChuTro(chu);
        nhaTro.setNgayChotChiSo(5);
        phong = new Phong();
        phong.setId(10L);
        phong.setLoaiPhong(LoaiPhong.TRO_THUONG);
        phong.setSoNguoiToiDa(2);
        phong.setGiaThue(new BigDecimal("2000000"));
        phong.setNhaTro(nhaTro);
        khach = new KhachThue();
        khach.setGioiTinh(GioiTinh.NAM);
        khach.setChuTro(chu);
        khach.setTaiKhoan(taiKhoanKhach);
        when(phongRepo.findByIdForUpdate(10L)).thenReturn(Optional.of(phong));
        when(phongRepo.findById(10L)).thenReturn(Optional.of(phong));
        when(khachRepo.findById(20L)).thenReturn(Optional.of(khach));
        when(hopDongRepo.save(any())).thenAnswer(i -> i.getArgument(0));
        when(hopDongRepo.saveAndFlush(any())).thenAnswer(i -> i.getArgument(0));
        when(hoaDonRepo.save(any())).thenAnswer(i -> i.getArgument(0));
        when(chiSoRepo.save(any())).thenAnswer(i -> i.getArgument(0));
        when(chiSoRepo.findByPhongIdAndThangAndNam(any(), anyInt(), anyInt())).thenReturn(Optional.empty());
        when(chiSoRepo.dsKyTruoc(any(), anyInt(), anyInt())).thenReturn(List.of());
        when(hoaDonRepo.findByHopDongIdAndTrangThaiIn(any(), any())).thenReturn(List.of());
    }

    HopDong formHopDong() {
        HopDong hd = new HopDong();
        hd.setNgayBatDau(LocalDate.of(2026, 1, 1));
        hd.setNgayKetThuc(LocalDate.of(2026, 12, 31));
        hd.setTienCoc(BigDecimal.ZERO);
        hd.setGiaDien(new BigDecimal("3500"));
        hd.setGiaNuoc(new BigDecimal("15000"));
        hd.setPhiDichVu(new BigDecimal("100000"));
        hd.setChiSoDienDau(0);
        hd.setChiSoNuocDau(0);
        return hd;
    }

    /** Hợp đồng đã hiệu lực, id 30. */
    HopDong hopDongHieuLuc() {
        HopDong hd = hopDongService.lap(formHopDong(), 10L, 20L, 1L);
        hd.setId(30L);
        hd.setTrangThai(TrangThaiHopDong.HIEU_LUC);
        when(hopDongRepo.findById(30L)).thenReturn(Optional.of(hd));
        return hd;
    }

    HoaDonForm formHoaDon(int dien, int nuoc) {
        HoaDonForm f = new HoaDonForm();
        f.setHopDongId(30L);
        f.setThang(5);
        f.setNam(2026);
        f.setDienMoi(dien);
        f.setNuocMoi(nuoc);
        f.setPhiKhac(new BigDecimal("50000"));
        return f;
    }

    // ---------- Hợp đồng ----------

    @Test
    void lapHopDong_choXacNhan_chotGia_phongChuaDoi() {
        HopDong hd = hopDongService.lap(formHopDong(), 10L, 20L, 1L);
        assertThat(hd.getTrangThai()).isEqualTo(TrangThaiHopDong.CHO_XAC_NHAN);
        assertThat(hd.getGiaThue()).isEqualByComparingTo("2000000");
        assertThat(phong.getTrangThai()).isEqualTo(TrangThaiPhong.CON_TRONG);
    }

    @Test
    void xacNhanDuHaiBen_hieuLuc_phongDaThue() {
        HopDong hd = hopDongService.lap(formHopDong(), 10L, 20L, 1L);
        hd.setId(30L);
        when(hopDongRepo.findById(30L)).thenReturn(Optional.of(hd));

        hopDongService.xacNhanChuTro(30L, 1L, "https://anh", "pid");
        assertThat(hd.getTrangThai()).isEqualTo(TrangThaiHopDong.CHO_XAC_NHAN);

        when(hopDongRepo.countByPhongIdAndTrangThaiIn(eq(10L), any())).thenReturn(1L);
        hopDongService.xacNhanKhach(30L, 5L);
        assertThat(hd.getTrangThai()).isEqualTo(TrangThaiHopDong.HIEU_LUC);
        assertThat(phong.getTrangThai()).isEqualTo(TrangThaiPhong.DA_THUE);
    }

    @Test
    void chuTroXacNhan_chuaCoAnh_baoLoi() {
        HopDong hd = hopDongService.lap(formHopDong(), 10L, 20L, 1L);
        hd.setId(30L);
        when(hopDongRepo.findById(30L)).thenReturn(Optional.of(hd));
        assertThatThrownBy(() -> hopDongService.xacNhanChuTro(30L, 1L, null, null))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void khachKhacXacNhan_403() {
        HopDong hd = hopDongService.lap(formHopDong(), 10L, 20L, 1L);
        hd.setId(30L);
        when(hopDongRepo.findById(30L)).thenReturn(Optional.of(hd));
        assertThatThrownBy(() -> hopDongService.xacNhanKhach(30L, 99L))
                .isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void lapHopDong_khachChuaCoTaiKhoan_baoLoi() {
        khach.setTaiKhoan(null);
        assertThatThrownBy(() -> hopDongService.lap(formHopDong(), 10L, 20L, 1L))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void lapHopDong_phongDangSua_baoLoi() {
        phong.setTrangThai(TrangThaiPhong.DANG_SUA);
        assertThatThrownBy(() -> hopDongService.lap(formHopDong(), 10L, 20L, 1L))
                .isInstanceOf(IllegalStateException.class);
        verify(hopDongRepo, never()).save(any());
    }

    @Test
    void lapHopDong_phongCuaChuKhac_403() {
        assertThatThrownBy(() -> hopDongService.lap(formHopDong(), 10L, 20L, 2L))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("403");
    }

    @Test
    void lapHopDong_phongNguyenCanDaCoHopDong_baoLoi() {
        when(hopDongRepo.countByPhongIdAndTrangThaiIn(eq(10L), any())).thenReturn(1L);
        assertThatThrownBy(() -> hopDongService.lap(formHopDong(), 10L, 20L, 1L))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void ktxNu_khachNam_baoLoi() {
        phong.setLoaiPhong(LoaiPhong.KTX_NU);
        assertThatThrownBy(() -> hopDongService.lap(formHopDong(), 10L, 20L, 1L))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("nữ");
    }

    @Test
    void ktx_conGiuong_lapDuoc_hetGiuong_baoLoi() {
        phong.setLoaiPhong(LoaiPhong.KTX_THUONG);
        phong.setSoNguoiToiDa(6);
        when(hopDongRepo.countByPhongIdAndTrangThaiIn(eq(10L), any())).thenReturn(5L);
        assertThat(hopDongService.lap(formHopDong(), 10L, 20L, 1L).getTrangThai())
                .isEqualTo(TrangThaiHopDong.CHO_XAC_NHAN);
        when(hopDongRepo.countByPhongIdAndTrangThaiIn(eq(10L), any())).thenReturn(6L);
        assertThatThrownBy(() -> hopDongService.lap(formHopDong(), 10L, 20L, 1L))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void ketThuc_khachConNo_baoLoi() {
        HopDong hd = hopDongHieuLuc();
        HoaDon no = new HoaDon();
        no.setTongTien(new BigDecimal("500000"));
        when(hoaDonRepo.findByHopDongIdAndTrangThaiIn(eq(30L), any())).thenReturn(List.of(no));
        assertThatThrownBy(() -> hopDongService.ketThuc(30L, 1L))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("nợ");
        assertThat(hd.getTrangThai()).isEqualTo(TrangThaiHopDong.HIEU_LUC);
    }

    @Test
    void ketThuc_hetNo_phongVeConTrong() {
        HopDong hd = hopDongHieuLuc();
        phong.setTrangThai(TrangThaiPhong.DA_THUE);
        hopDongService.ketThuc(30L, 1L);
        assertThat(hd.getTrangThai()).isEqualTo(TrangThaiHopDong.DA_KET_THUC);
        assertThat(phong.getTrangThai()).isEqualTo(TrangThaiPhong.CON_TRONG);
    }

    // ---------- Hóa đơn ----------

    @Test
    void lapHoaDon_tinhDungTongTien() {
        hopDongHieuLuc();
        HoaDon hoaDon = hoaDonService.lap(formHoaDon(100, 4), 1L);
        // 2.000.000 + 100×3.500 + 4×15.000 + 100.000 + 50.000 (phí khác)
        assertThat(hoaDon.getTongTien()).isEqualByComparingTo("2560000");
        assertThat(hoaDon.getChiSo().getTrangThai()).isEqualTo(TrangThaiChiSo.DA_DUYET);
    }

    @Test
    void lapHoaDon_giam10PhanTram_congNoCu() {
        hopDongHieuLuc();
        khach.setTrangThaiUuTien(TrangThaiUuTien.DA_DUYET);
        HoaDon cu = new HoaDon();
        cu.setTongTien(new BigDecimal("500000"));
        cu.setDaTra(new BigDecimal("200000"));
        cu.setTrangThai(TrangThaiHoaDon.THANH_TOAN_MOT_PHAN);
        when(hoaDonRepo.findByHopDongIdAndTrangThaiIn(eq(30L), any())).thenReturn(List.of(cu));

        HoaDonForm f = formHoaDon(100, 4);
        f.setLoaiGiam(LoaiGiam.PHAN_TRAM);
        f.setGiaTriGiam(BigDecimal.TEN);
        HoaDon hoaDon = hoaDonService.lap(f, 1L);

        // tạm tính 2.560.000 − giảm 256.000 + nợ 300.000
        assertThat(hoaDon.getTienGiam()).isEqualByComparingTo("256000");
        assertThat(hoaDon.getNoKyTruoc()).isEqualByComparingTo("300000");
        assertThat(hoaDon.getTongTien()).isEqualByComparingTo("2604000");
        assertThat(cu.getTrangThai()).isEqualTo(TrangThaiHoaDon.DA_CHUYEN_NO);
    }

    @Test
    void lapHoaDon_giamKhiChuaDuyetUuTien_baoLoi() {
        hopDongHieuLuc();
        HoaDonForm f = formHoaDon(100, 4);
        f.setLoaiGiam(LoaiGiam.SO_TIEN);
        f.setGiaTriGiam(new BigDecimal("100000"));
        assertThatThrownBy(() -> hoaDonService.lap(f, 1L)).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void lapHoaDon_ktxChiaDeuDienNuoc() {
        phong.setLoaiPhong(LoaiPhong.KTX_NAM);
        phong.setSoNguoiToiDa(6);
        hopDongHieuLuc();
        when(hopDongRepo.demHopDongTrongThang(eq(10L), any(), any())).thenReturn(3L);
        HoaDon hoaDon = hoaDonService.lap(formHoaDon(100, 6), 1L);
        assertThat(hoaDon.getSoNguoiChia()).isEqualTo(3);
        assertThat(hoaDon.getTienDien()).isEqualByComparingTo("116667"); // 350.000 / 3
        assertThat(hoaDon.getTienNuoc()).isEqualByComparingTo("30000"); // 90.000 / 3
    }

    @Test
    void lapHoaDon_trungThang_baoLoi() {
        hopDongHieuLuc();
        when(hoaDonRepo.existsByHopDongIdAndThangAndNam(30L, 5, 2026)).thenReturn(true);
        assertThatThrownBy(() -> hoaDonService.lap(formHoaDon(100, 4), 1L))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void lapHoaDon_ngoaiThoiHanHopDong_baoLoi() {
        hopDongHieuLuc();
        HoaDonForm f = formHoaDon(100, 4);
        f.setNam(2025);
        assertThatThrownBy(() -> hoaDonService.lap(f, 1L)).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void lapHoaDon_chiSoMoiNhoHonCu_baoLoi() {
        HopDong hd = hopDongHieuLuc();
        hd.setChiSoDienDau(500);
        assertThatThrownBy(() -> hoaDonService.lap(formHoaDon(100, 4), 1L))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void thanhToanMotPhan_roiDu() {
        hopDongHieuLuc();
        HoaDon hoaDon = hoaDonService.lap(formHoaDon(100, 4), 1L);
        hoaDon.setId(40L);
        when(hoaDonRepo.findById(40L)).thenReturn(Optional.of(hoaDon));

        hoaDonService.thanhToan(40L, 1L, new BigDecimal("1000000"));
        assertThat(hoaDon.getTrangThai()).isEqualTo(TrangThaiHoaDon.THANH_TOAN_MOT_PHAN);
        assertThat(hoaDon.getConNo()).isEqualByComparingTo("1560000");

        assertThatThrownBy(() -> hoaDonService.thanhToan(40L, 1L, new BigDecimal("2000000")))
                .isInstanceOf(IllegalStateException.class);

        hoaDonService.thanhToan(40L, 1L, new BigDecimal("1560000"));
        assertThat(hoaDon.getTrangThai()).isEqualTo(TrangThaiHoaDon.DA_THANH_TOAN);
    }

    // ---------- Nhà trọ, phòng, khách thuê ----------

    @Test
    void nhaTro_tinhKhongHopLe_baoLoi() {
        NhaTro form = new NhaTro();
        form.setTen("A");
        form.setDiaChi("1 Đường A");
        form.setPhuongXa("Phường B");
        form.setTinhThanh("TP.HCM");
        assertThatThrownBy(() -> nhaTroService.luu(form, 1L)).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void themAnh_vuotQua5_baoLoi_khongUpload() {
        when(phongAnhRepo.countByPhongId(10L)).thenReturn(4L);
        List<MultipartFile> hai = List.of(mock(MultipartFile.class), mock(MultipartFile.class));
        assertThatThrownBy(() -> phongService.themAnh(10L, 1L, hai))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("5");
        verify(cloudinary, never()).upload(any(), any());
    }

    PhongAnh themAnhCoSan(Long id, int thuTu) {
        PhongAnh anh = new PhongAnh();
        anh.setId(id);
        anh.setThuTu(thuTu);
        anh.setPhong(phong);
        phong.getDsAnh().add(anh);
        when(phongAnhRepo.findById(id)).thenReturn(Optional.of(anh));
        return anh;
    }

    @Test
    void themAnh_sauKhiXoa_thuTuKhongTrung() {
        themAnhCoSan(1L, 1); // ảnh thứ tự 0 đã bị xóa
        themAnhCoSan(2L, 2);
        when(phongAnhRepo.countByPhongId(10L)).thenReturn(2L);
        when(cloudinary.upload(any(), any())).thenReturn(new CloudinaryService.KetQuaUpload("https://anh", "pid"));
        phongService.themAnh(10L, 1L, List.of(mock(MultipartFile.class), mock(MultipartFile.class)));
        assertThat(phong.getDsAnh()).extracting(PhongAnh::getThuTu).containsExactly(1, 2, 3, 4);
    }

    @Test
    void datAnhDaiDien_lenDau_chuKhac_403() {
        PhongAnh dau = themAnhCoSan(1L, 0);
        PhongAnh sau = themAnhCoSan(2L, 1);
        assertThatThrownBy(() -> phongService.datAnhDaiDien(2L, 2L)).isInstanceOf(ResponseStatusException.class);
        phongService.datAnhDaiDien(2L, 1L);
        assertThat(sau.getThuTu()).isLessThan(dau.getThuTu());
    }

    @Test
    void hopDong_thayAnhVaHuy_xoaAnhCu() {
        HopDong hd = hopDongService.lap(formHopDong(), 10L, 20L, 1L);
        hd.setId(30L);
        when(hopDongRepo.findById(30L)).thenReturn(Optional.of(hd));
        hopDongService.xacNhanChuTro(30L, 1L, "https://1", "anh1");
        hopDongService.xacNhanChuTro(30L, 1L, "https://2", "anh2");
        verify(cloudinary).xoa("anh1");
        hopDongService.huy(30L, 1L);
        verify(cloudinary).xoa("anh2");
    }

    @Test
    void suaKhach_chiDoiDienUuTienMoiGoAnhMinhChung() {
        khach.setId(20L);
        khach.setDienUuTien("Hộ nghèo");
        khach.setTrangThaiUuTien(TrangThaiUuTien.DA_DUYET);
        khach.setAnhMinhChungUrl("https://cu");
        khach.setAnhMinhChungPublicId("cu");
        when(khachRepo.save(any())).thenAnswer(i -> i.getArgument(0));
        KhachThue form = new KhachThue();
        form.setId(20L);
        form.setHoTen("An");
        form.setCccd("079200000001");
        form.setDienUuTien("Hộ nghèo");
        khachThueService.luu(form, 1L);
        assertThat(khach.getAnhMinhChungUrl()).isEqualTo("https://cu");

        form.setDienUuTien("Con thương binh");
        khachThueService.luu(form, 1L);
        assertThat(khach.getTrangThaiUuTien()).isEqualTo(TrangThaiUuTien.CHO_DUYET);
        assertThat(khach.getAnhMinhChungUrl()).isNull();
        assertThat(khach.getAnhMinhChungPublicId()).isNull();
        verify(cloudinary).xoa("cu");
    }

    @Test
    void xoaKhach_xoaAnhMinhChung() {
        khach.setAnhMinhChungPublicId("cu");
        khachThueService.xoa(20L, 1L);
        verify(cloudinary).xoa("cu");
    }

    @Test
    void xoaPhong_daCoHopDong_baoLoi() {
        when(hopDongRepo.existsByPhongId(10L)).thenReturn(true);
        assertThatThrownBy(() -> phongService.xoa(10L, 1L)).isInstanceOf(IllegalStateException.class);
        verify(phongRepo, never()).delete(any());
    }

    @Test
    void suaPhong_dangCoHopDong_doiLoai_baoLoi() {
        phong.getNhaTro().setId(3L);
        when(nhaTroRepo.findById(3L)).thenReturn(Optional.of(phong.getNhaTro()));
        when(hopDongRepo.countByPhongIdAndTrangThaiIn(eq(10L), any())).thenReturn(1L);
        Phong form = new Phong();
        form.setId(10L);
        form.setSoPhong("101");
        form.setLoaiPhong(LoaiPhong.DUPLEX);
        form.setGiaThue(BigDecimal.TEN);
        form.setSoNguoiToiDa(2);
        assertThatThrownBy(() -> phongService.luu(form, 3L, 1L)).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void khach_cccdTrung_baoLoi() {
        when(khachRepo.existsByChuTroIdAndCccd(1L, "079200000009")).thenReturn(true);
        KhachThue form = new KhachThue();
        form.setHoTen("B");
        form.setGioiTinh(GioiTinh.NU);
        form.setCccd("079200000009");
        assertThatThrownBy(() -> khachThueService.luu(form, 1L)).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void taoTaiKhoanKhach_thanhCong_vaUsernameTrung() {
        khach.setTaiKhoan(null);
        khach.setHoTen("Nguyễn Văn An");
        when(userRepo.save(any())).thenAnswer(i -> i.getArgument(0));
        when(encoder.encode("123456")).thenReturn("hash");

        User user = khachThueService.taoTaiKhoan(20L, 1L, "khach.an", "123456");
        assertThat(user.getVaiTro()).isEqualTo(VaiTro.KHACH_THUE);
        assertThat(khach.getTaiKhoan()).isSameAs(user);
        assertThatThrownBy(() -> khachThueService.taoTaiKhoan(20L, 1L, "khach.an2", "123456"))
                .isInstanceOf(IllegalStateException.class); // đã có tài khoản

        khach.setTaiKhoan(null);
        when(userRepo.existsByUsername("trung")).thenReturn(true);
        assertThatThrownBy(() -> khachThueService.taoTaiKhoan(20L, 1L, "trung", "123456"))
                .isInstanceOf(IllegalStateException.class);
    }

    // ---------- Yêu cầu, thông báo, diện ưu tiên ----------

    @Test
    void khachGuiYeuCau_baoChoChuTro_chuTroTuChoiPhaiCoLyDo() {
        when(khachRepo.findByTaiKhoanId(5L)).thenReturn(Optional.of(khach));
        when(yeuCauRepo.save(any())).thenAnswer(i -> i.getArgument(0));
        YeuCau yc = yeuCauService.gui(5L, LoaiYeuCau.SUA_CHUA, "Hỏng vòi nước");
        verify(thongBaoRepo).save(any()); // chủ trọ nhận thông báo

        yc.setId(50L);
        when(yeuCauRepo.findById(50L)).thenReturn(Optional.of(yc));
        assertThatThrownBy(() -> yeuCauService.xuLy(50L, 1L, false, " "))
                .isInstanceOf(IllegalStateException.class);
        yeuCauService.xuLy(50L, 1L, true, "Chiều nay thợ tới");
        assertThat(yc.getTrangThai()).isEqualTo(TrangThaiYeuCau.DA_DUYET);
        assertThatThrownBy(() -> yeuCauService.xuLy(50L, 1L, true, null))
                .isInstanceOf(IllegalStateException.class); // đã xử lý
        assertThatThrownBy(() -> yeuCauService.xuLy(50L, 2L, true, null))
                .isInstanceOf(ResponseStatusException.class); // chủ khác
    }

    @Test
    void khaiBaoUuTien_choDuyet_adminDuyet() {
        khach.setId(20L);
        khach.setAnhMinhChungPublicId("cu");
        when(khachRepo.findByTaiKhoanId(5L)).thenReturn(Optional.of(khach));
        when(cloudinary.upload(any(), any())).thenReturn(new CloudinaryService.KetQuaUpload("https://anh", "pid"));

        khachThueService.khaiBaoUuTien(5L, "Hộ nghèo", mock(MultipartFile.class));
        assertThat(khach.getTrangThaiUuTien()).isEqualTo(TrangThaiUuTien.CHO_DUYET);
        assertThat(khach.getAnhMinhChungUrl()).isEqualTo("https://anh");
        assertThat(khach.getAnhMinhChungPublicId()).isEqualTo("pid");
        verify(cloudinary).xoa("cu");
        assertThatThrownBy(() -> khachThueService.khaiBaoUuTien(5L, "Hộ nghèo", mock(MultipartFile.class)))
                .isInstanceOf(IllegalStateException.class); // đang chờ duyệt

        khachThueService.duyetUuTien(20L, 99L, true);
        assertThat(khach.getTrangThaiUuTien()).isEqualTo(TrangThaiUuTien.DA_DUYET);
    }

    @Test
    void thongBao_khachChuaCoTaiKhoan_baoLoi() {
        khach.setTaiKhoan(null);
        assertThatThrownBy(() -> thongBaoService.guiTuChuTro(1L, 20L, null, "Cúp điện", "Tối nay cúp điện"))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void thongBao_tatCaKhach_mot_khachNhieuHopDong_chiNhan1Lan() {
        HopDong hd1 = hopDongHieuLuc();
        HopDong hd2 = new HopDong();
        hd2.setPhong(phong);
        hd2.setKhachThue(khach);
        when(hopDongRepo.findByPhongNhaTroChuTroIdAndTrangThai(1L, TrangThaiHopDong.HIEU_LUC))
                .thenReturn(List.of(hd1, hd2));
        int soNguoi = thongBaoService.guiTuChuTro(1L, null, null, "Cúp điện", "Tối nay cúp điện");
        assertThat(soNguoi).isEqualTo(1);
    }

    // ---------- Tài khoản (admin), chat ----------

    @Test
    void admin_khongTaoTaiKhoanKhach_khongTuKhoa_conItNhat1Admin() {
        vn.edu.hcmute.utehome.dto.TaiKhoanForm f = new vn.edu.hcmute.utehome.dto.TaiKhoanForm();
        f.setUsername("khachmoi");
        f.setHoTen("X");
        f.setVaiTro(VaiTro.KHACH_THUE);
        f.setMatKhau("123456");
        assertThatThrownBy(() -> taiKhoanService.luu(f)).isInstanceOf(IllegalStateException.class);

        assertThatThrownBy(() -> taiKhoanService.doiTrangThai(99L, 99L)).isInstanceOf(IllegalStateException.class);

        User adminKhac = user(98L);
        adminKhac.setVaiTro(VaiTro.ADMIN);
        when(userRepo.findById(98L)).thenReturn(Optional.of(adminKhac));
        when(userRepo.countByVaiTroAndEnabledTrue(VaiTro.ADMIN)).thenReturn(1L);
        assertThatThrownBy(() -> taiKhoanService.doiTrangThai(98L, 99L)).isInstanceOf(IllegalStateException.class);

        when(userRepo.countByVaiTroAndEnabledTrue(VaiTro.ADMIN)).thenReturn(2L);
        taiKhoanService.doiTrangThai(98L, 99L);
        assertThat(adminKhac.isEnabled()).isFalse();
    }

    @Test
    void chat_tokenSai_403_tinRong_baoLoi_guiDuoc_dayRealtime() {
        assertThatThrownBy(() -> chatService.khachGui("sai", "Chào"))
                .isInstanceOf(ResponseStatusException.class);

        CuocTroChuyen c = new CuocTroChuyen();
        c.setId(7L);
        c.setGuestToken("tok");
        c.setTenKhach("Lan");
        when(cuocRepo.findByGuestToken("tok")).thenReturn(Optional.of(c));
        when(tinNhanRepo.save(any())).thenAnswer(i -> i.getArgument(0));
        assertThatThrownBy(() -> chatService.khachGui("tok", "   ")).isInstanceOf(IllegalStateException.class);

        vn.edu.hcmute.utehome.dto.TinNhanDto dto = chatService.khachGui("tok", "Còn phòng KTX nữ không?");
        assertThat(dto.tuAdmin()).isFalse();
        verify(messaging).convertAndSend(eq("/topic/chat/tok"), any(Object.class));
    }

    // ---------- Dashboard, số giường ----------

    @Test
    void dashboard_doanhThuDu12Thang_thangTrongBang0() {
        List<Object[]> dong = new java.util.ArrayList<>();
        dong.add(new Object[] { 3, new BigDecimal("1500000"), new BigDecimal("2000000") });
        when(hoaDonRepo.thongKeTheoThang(1L, 2026)).thenReturn(dong);
        List<DashboardService.DoanhThuThang> kq = dashboardService.doanhThu12Thang(1L, 2026);
        assertThat(kq).hasSize(12);
        assertThat(kq.get(2).getDaThu()).isEqualByComparingTo("1500000");
        assertThat(kq.get(2).getPhatSinh()).isEqualByComparingTo("2000000");
        assertThat(kq.get(0).getDaThu()).isEqualByComparingTo("0");
    }

    @Test
    void demGiuCho_chiTinhPhongTheoGiuong() {
        phong.setLoaiPhong(LoaiPhong.KTX_THUONG);
        Phong nguyenCan = new Phong();
        nguyenCan.setId(11L);
        nguyenCan.setLoaiPhong(LoaiPhong.TRO_THUONG);
        List<Object[]> dong = new java.util.ArrayList<>();
        dong.add(new Object[] { 10L, 4L });
        when(hopDongRepo.demTheoPhong(eq(List.of(10L)), any())).thenReturn(dong);
        java.util.Map<Long, Long> kq = phongService.demGiuCho(List.of(phong, nguyenCan));
        assertThat(kq).containsEntry(10L, 4L).doesNotContainKey(11L);
    }
}
