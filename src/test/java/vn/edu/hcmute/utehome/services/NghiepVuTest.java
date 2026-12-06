package vn.edu.hcmute.utehome.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import vn.edu.hcmute.utehome.entity.*;
import vn.edu.hcmute.utehome.repository.*;

class NghiepVuTest {

    PhongRepository phongRepo = mock(PhongRepository.class);
    NhaTroRepository nhaTroRepo = mock(NhaTroRepository.class);
    KhachThueRepository khachRepo = mock(KhachThueRepository.class);
    HopDongRepository hopDongRepo = mock(HopDongRepository.class);
    HoaDonRepository hoaDonRepo = mock(HoaDonRepository.class);

    QuyenSoHuuService quyen = new QuyenSoHuuService();
    PhongService phongService = new PhongService(phongRepo, nhaTroRepo, quyen);
    HopDongService hopDongService = new HopDongService(hopDongRepo, khachRepo, phongService, quyen);
    HoaDonService hoaDonService = new HoaDonService(hoaDonRepo, hopDongService, quyen);

    User chu = user(1L);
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
        phong = new Phong();
        phong.setId(10L);
        phong.setGiaThue(new BigDecimal("2000000"));
        phong.setNhaTro(nhaTro);
        khach = new KhachThue();
        khach.setChuTro(chu);
        when(phongRepo.findById(10L)).thenReturn(Optional.of(phong));
        when(khachRepo.findById(20L)).thenReturn(Optional.of(khach));
        when(hopDongRepo.save(any())).thenAnswer(i -> i.getArgument(0));
        when(hoaDonRepo.save(any())).thenAnswer(i -> i.getArgument(0));
    }

    HopDong formHopDong() {
        HopDong hd = new HopDong();
        hd.setNgayBatDau(LocalDate.of(2026, 1, 1));
        hd.setTienCoc(BigDecimal.ZERO);
        hd.setGiaDien(new BigDecimal("3500"));
        hd.setGiaNuoc(new BigDecimal("15000"));
        hd.setPhiDichVu(new BigDecimal("100000"));
        return hd;
    }

    @Test
    void lapHopDong_phongConTrong_doiSangDaThue() {
        HopDong hd = hopDongService.lap(formHopDong(), 10L, 20L, 1L);
        assertThat(hd.getTrangThai()).isEqualTo(TrangThaiHopDong.HIEU_LUC);
        assertThat(phong.getTrangThai()).isEqualTo(TrangThaiPhong.DA_THUE);
    }

    @Test
    void lapHopDong_phongKhongTrong_bao_loi() {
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
        assertThat(phong.getTrangThai()).isEqualTo(TrangThaiPhong.CON_TRONG);
    }

    @Test
    void ketThucHopDong_traPhongVeConTrong() {
        HopDong hd = hopDongService.lap(formHopDong(), 10L, 20L, 1L);
        hd.setId(30L);
        when(hopDongRepo.findById(30L)).thenReturn(Optional.of(hd));
        hopDongService.ketThuc(30L, 1L);
        assertThat(hd.getTrangThai()).isEqualTo(TrangThaiHopDong.DA_KET_THUC);
        assertThat(phong.getTrangThai()).isEqualTo(TrangThaiPhong.CON_TRONG);
    }

    @Test
    void lapHoaDon_tinhDungTongTien() {
        HopDong hd = hopDongService.lap(formHopDong(), 10L, 20L, 1L);
        hd.setId(30L);
        when(hopDongRepo.findById(30L)).thenReturn(Optional.of(hd));
        HoaDon form = new HoaDon();
        form.setThang(5);
        form.setNam(2026);
        form.setSoDien(100);
        form.setSoNuoc(4);

        HoaDon hoaDon = hoaDonService.lap(form, 30L, 1L);
        // 2.000.000 + 100×3.500 + 4×15.000 + 100.000
        assertThat(hoaDon.getTongTien()).isEqualByComparingTo("2510000");
    }

    @Test
    void lapHoaDon_trungThang_bao_loi() {
        HopDong hd = hopDongService.lap(formHopDong(), 10L, 20L, 1L);
        hd.setId(30L);
        when(hopDongRepo.findById(30L)).thenReturn(Optional.of(hd));
        when(hoaDonRepo.existsByHopDongIdAndThangAndNam(30L, 5, 2026)).thenReturn(true);
        HoaDon form = new HoaDon();
        form.setThang(5);
        form.setNam(2026);
        assertThatThrownBy(() -> hoaDonService.lap(form, 30L, 1L))
                .isInstanceOf(IllegalStateException.class);
    }
}
