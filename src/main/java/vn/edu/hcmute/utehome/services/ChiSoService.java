package vn.edu.hcmute.utehome.services;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import vn.edu.hcmute.utehome.entity.*;
import vn.edu.hcmute.utehome.repository.ChiSoDienNuocRepository;

/** Chỉ số công tơ điện nước theo phòng (BR-CS1..3). */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ChiSoService {
    private final ChiSoDienNuocRepository chiSoRepository;
    private final HopDongService hopDongService;

    public Optional<ChiSoDienNuoc> timTheoThang(Long phongId, int thang, int nam) {
        return chiSoRepository.findByPhongIdAndThangAndNam(phongId, thang, nam);
    }

    /** BR-CS2: chỉ số cũ = chỉ số mới kỳ trước của phòng, chưa có thì lấy chỉ số đầu của hợp đồng. */
    public int[] chiSoCu(HopDong hopDong, int thang, int nam) {
        List<ChiSoDienNuoc> dsTruoc = chiSoRepository.dsKyTruoc(hopDong.getPhong().getId(), thang, nam);
        if (!dsTruoc.isEmpty()) {
            ChiSoDienNuoc truoc = dsTruoc.get(0);
            return new int[] { truoc.getDienMoi(), truoc.getNuocMoi() };
        }
        return new int[] { hopDong.getChiSoDienDau(), hopDong.getChiSoNuocDau() };
    }

    /** BR-CS1: hạn khách nhập = ngày chốt của nhà trọ trong tháng T. */
    public static LocalDate hanNhap(Phong phong, int thang, int nam) {
        return LocalDate.of(nam, thang, phong.getNhaTro().getNgayChotChiSo());
    }

    /** Khách nhập chỉ số (BR-CS1, BR-CS3). */
    @Transactional
    public ChiSoDienNuoc nhapCuaKhach(Long hopDongId, Long userId, int thang, int nam, int dienMoi, int nuocMoi) {
        HopDong hopDong = hopDongService.layCuaKhach(hopDongId, userId);
        if (hopDong.getTrangThai() != TrangThaiHopDong.HIEU_LUC) {
            throw new IllegalStateException("Hợp đồng chưa có hiệu lực");
        }
        Phong phong = hopDong.getPhong();
        if (LocalDate.now().isAfter(hanNhap(phong, thang, nam))) {
            throw new IllegalStateException("Đã quá hạn nhập chỉ số tháng " + thang + "/" + nam + ", liên hệ chủ trọ");
        }
        ChiSoDienNuoc chiSo = timTheoThang(phong.getId(), thang, nam).orElseGet(ChiSoDienNuoc::new);
        if (chiSo.getTrangThai() == TrangThaiChiSo.DA_DUYET && chiSo.getId() != null) {
            throw new IllegalStateException("Chỉ số tháng này đã được chủ trọ duyệt");
        }
        ghi(chiSo, hopDong, thang, nam, dienMoi, nuocMoi);
        chiSo.setNguoiNhap(NguoiNhap.KHACH);
        chiSo.setNguoiNhapTaiKhoan(hopDong.getKhachThue().getTaiKhoan());
        chiSo.setTrangThai(TrangThaiChiSo.CHO_DUYET);
        return chiSoRepository.save(chiSo);
    }

    /** Chủ trọ nhập / sửa rồi duyệt ngay khi lập hóa đơn (BR-HĐ2). Không đổi số khách đã nhập thì giữ người nhập là khách. */
    @Transactional
    public ChiSoDienNuoc luuVaDuyet(HopDong hopDong, int thang, int nam, int dienMoi, int nuocMoi) {
        Phong phong = hopDong.getPhong();
        ChiSoDienNuoc chiSo = timTheoThang(phong.getId(), thang, nam).orElseGet(ChiSoDienNuoc::new);
        if (chiSo.getId() != null && chiSo.getTrangThai() == TrangThaiChiSo.DA_DUYET) {
            // KTX: chỉ số phòng đã duyệt khi lập hóa đơn cho người trước, dùng lại, không cho đổi
            if (chiSo.getDienMoi() != dienMoi || chiSo.getNuocMoi() != nuocMoi) {
                throw new IllegalStateException("Chỉ số tháng này của phòng đã duyệt: điện " + chiSo.getDienMoi()
                        + ", nước " + chiSo.getNuocMoi());
            }
            return chiSo;
        }
        boolean khachDaNhapGiongNhau = chiSo.getId() != null && chiSo.getDienMoi() == dienMoi && chiSo.getNuocMoi() == nuocMoi;
        ghi(chiSo, hopDong, thang, nam, dienMoi, nuocMoi);
        if (!khachDaNhapGiongNhau) {
            chiSo.setNguoiNhap(NguoiNhap.CHU_TRO);
            chiSo.setNguoiNhapTaiKhoan(phong.getNhaTro().getChuTro());
        }
        chiSo.setTrangThai(TrangThaiChiSo.DA_DUYET);
        return chiSoRepository.save(chiSo);
    }

    private void ghi(ChiSoDienNuoc chiSo, HopDong hopDong, int thang, int nam, int dienMoi, int nuocMoi) {
        int[] cu = chiSoCu(hopDong, thang, nam);
        if (dienMoi < cu[0] || nuocMoi < cu[1]) {
            throw new IllegalStateException("Chỉ số mới phải ≥ chỉ số cũ (điện " + cu[0] + ", nước " + cu[1] + ")");
        }
        chiSo.setPhong(hopDong.getPhong());
        chiSo.setThang(thang);
        chiSo.setNam(nam);
        chiSo.setDienCu(cu[0]);
        chiSo.setNuocCu(cu[1]);
        chiSo.setDienMoi(dienMoi);
        chiSo.setNuocMoi(nuocMoi);
        chiSo.setNgayNhap(LocalDateTime.now());
    }
}
