package vn.edu.hcmute.utehome.services;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.Value;
import vn.edu.hcmute.utehome.entity.HopDong;
import vn.edu.hcmute.utehome.entity.LoaiPhong;
import vn.edu.hcmute.utehome.entity.TrangThaiHopDong;
import vn.edu.hcmute.utehome.entity.TrangThaiPhong;
import vn.edu.hcmute.utehome.entity.TrangThaiYeuCau;
import vn.edu.hcmute.utehome.repository.HoaDonRepository;
import vn.edu.hcmute.utehome.repository.HopDongRepository;
import vn.edu.hcmute.utehome.repository.PhongRepository;
import vn.edu.hcmute.utehome.repository.YeuCauRepository;

/** Số liệu tổng quan cho chủ trọ (chỉ dữ liệu của chính chủ trọ đó). */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardService {
    static final int SO_NGAY_SAP_HET_HAN = 30;
    static final List<LoaiPhong> LOAI_THEO_GIUONG = Arrays.stream(LoaiPhong.values()).filter(LoaiPhong::isTheoGiuong).toList();

    private final PhongRepository phongRepository;
    private final HopDongRepository hopDongRepository;
    private final HoaDonRepository hoaDonRepository;
    private final YeuCauRepository yeuCauRepository;

    /** Doanh thu 1 tháng: đã thu và phát sinh (sau giảm giá, không tính nợ chuyển sang). Dùng getter cho Thymeleaf. */
    @Value
    public static class DoanhThuThang {
        int thang;
        BigDecimal daThu;
        BigDecimal phatSinh;
    }

    @Value
    public static class TongQuan {
        long tongPhong, phongTrong, phongDaThue, phongDangSua;
        long tongGiuong, giuongDaThue, hopDongHieuLuc, hopDongChoXacNhan, yeuCauChoDuyet;
        BigDecimal congNo;
        List<HopDong> sapHetHan;
        int nam;
        List<DoanhThuThang> doanhThu;
        BigDecimal tongDaThu, tongPhatSinh;
    }

    public TongQuan tongQuan(Long chuTroId, int nam) {
        LocalDate homNay = LocalDate.now();
        List<DoanhThuThang> doanhThu = doanhThu12Thang(chuTroId, nam);
        return new TongQuan(
                phongRepository.countByNhaTroChuTroId(chuTroId),
                phongRepository.countByNhaTroChuTroIdAndTrangThai(chuTroId, TrangThaiPhong.CON_TRONG),
                phongRepository.countByNhaTroChuTroIdAndTrangThai(chuTroId, TrangThaiPhong.DA_THUE),
                phongRepository.countByNhaTroChuTroIdAndTrangThai(chuTroId, TrangThaiPhong.DANG_SUA),
                phongRepository.tongGiuong(chuTroId, LOAI_THEO_GIUONG),
                hopDongRepository.countByPhongNhaTroChuTroIdAndTrangThaiAndPhongLoaiPhongIn(chuTroId,
                        TrangThaiHopDong.HIEU_LUC, LOAI_THEO_GIUONG),
                hopDongRepository.countByPhongNhaTroChuTroIdAndTrangThai(chuTroId, TrangThaiHopDong.HIEU_LUC),
                hopDongRepository.countByPhongNhaTroChuTroIdAndTrangThai(chuTroId, TrangThaiHopDong.CHO_XAC_NHAN),
                yeuCauRepository.countByKhachThueChuTroIdAndTrangThai(chuTroId, TrangThaiYeuCau.CHO_DUYET),
                hoaDonRepository.tongConNo(chuTroId, HopDongService.HOA_DON_CON_NO),
                hopDongRepository.findByPhongNhaTroChuTroIdAndTrangThaiAndNgayKetThucBetweenOrderByNgayKetThuc(chuTroId,
                        TrangThaiHopDong.HIEU_LUC, homNay, homNay.plusDays(SO_NGAY_SAP_HET_HAN)),
                nam, doanhThu,
                doanhThu.stream().map(DoanhThuThang::getDaThu).reduce(BigDecimal.ZERO, BigDecimal::add),
                doanhThu.stream().map(DoanhThuThang::getPhatSinh).reduce(BigDecimal.ZERO, BigDecimal::add));
    }

    /** Đủ 12 tháng, tháng không có hóa đơn = 0. */
    List<DoanhThuThang> doanhThu12Thang(Long chuTroId, int nam) {
        BigDecimal[] daThu = new BigDecimal[13];
        BigDecimal[] phatSinh = new BigDecimal[13];
        for (Object[] dong : hoaDonRepository.thongKeTheoThang(chuTroId, nam)) {
            int thang = ((Number) dong[0]).intValue();
            daThu[thang] = soTien(dong[1]);
            phatSinh[thang] = soTien(dong[2]);
        }
        List<DoanhThuThang> kq = new ArrayList<>();
        for (int t = 1; t <= 12; t++) {
            kq.add(new DoanhThuThang(t, daThu[t] == null ? BigDecimal.ZERO : daThu[t],
                    phatSinh[t] == null ? BigDecimal.ZERO : phatSinh[t]));
        }
        return kq;
    }

    private static BigDecimal soTien(Object o) {
        return o instanceof BigDecimal b ? b : new BigDecimal(o.toString());
    }
}
