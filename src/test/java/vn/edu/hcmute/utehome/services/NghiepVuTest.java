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

    QuyenSoHuuService quyen = new QuyenSoHuuService();
    PhongService phongService = new PhongService(phongRepo, nhaTroRepo, quyen);
    HopDongService hopDongService = new HopDongService(hopDongRepo, khachRepo, hoaDonRepo, phongService, quyen);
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
}
