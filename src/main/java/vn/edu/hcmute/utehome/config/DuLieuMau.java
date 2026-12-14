package vn.edu.hcmute.utehome.config;

import java.math.BigDecimal;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import vn.edu.hcmute.utehome.entity.*;
import vn.edu.hcmute.utehome.repository.KhachThueRepository;
import vn.edu.hcmute.utehome.repository.NhaTroRepository;
import vn.edu.hcmute.utehome.repository.PhongRepository;
import vn.edu.hcmute.utehome.repository.UserRepository;

/**
 * Dữ liệu thử cho máy dev: chỉ chạy khi DU_LIEU_MAU=true và bảng users đang trống.
 * Nếu đã chạy database/utehome.sql (đã có dữ liệu mẫu) thì để DU_LIEU_MAU=false.
 */
@Component
@ConditionalOnProperty(name = "app.du-lieu-mau", havingValue = "true")
@RequiredArgsConstructor
public class DuLieuMau implements CommandLineRunner {
    private final UserRepository userRepository;
    private final NhaTroRepository nhaTroRepository;
    private final PhongRepository phongRepository;
    private final KhachThueRepository khachThueRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }
        taoUser("admin", "Quản trị viên", "0900000000", VaiTro.ADMIN);
        User chu1 = taoUser("chutro1", "Chủ trọ Một", "0901111111", VaiTro.CHU_TRO);
        User chu2 = taoUser("chutro2", "Chủ trọ Hai", "0902222222", VaiTro.CHU_TRO);
        User khach1 = taoUser("khach1", "Nguyễn Văn An", "0903333333", VaiTro.KHACH_THUE);

        NhaTro nha1 = taoNhaTro("Nhà trọ Sư Phạm", "1 Võ Văn Ngân", "Phường Thủ Đức", 5, chu1);
        taoPhong(nha1, "101", LoaiPhong.TRO_THUONG, 2_000_000, 20.0, 2, TrangThaiPhong.CON_TRONG);
        taoPhong(nha1, "102", LoaiPhong.DUPLEX, 3_500_000, 30.0, 3, TrangThaiPhong.CON_TRONG);
        taoPhong(nha1, "103", LoaiPhong.SLEEPBOX, 900_000, 4.0, 1, TrangThaiPhong.DANG_SUA);

        NhaTro nha2 = taoNhaTro("Nhà trọ Linh Trung", "5 Linh Trung", "Phường Linh Xuân", 10, chu2);
        taoPhong(nha2, "201", LoaiPhong.KTX_NAM, 1_200_000, 25.0, 6, TrangThaiPhong.CON_TRONG);
        taoPhong(nha2, "202", LoaiPhong.CHDV, 4_500_000, 35.0, 2, TrangThaiPhong.CON_TRONG);
        taoPhong(nha2, "203", LoaiPhong.KTX_NU, 1_200_000, 25.0, 6, TrangThaiPhong.CON_TRONG);

        taoKhach("Nguyễn Văn An", GioiTinh.NAM, "079200000001", khach1, chu1);
        taoKhach("Trần Thị Bình", GioiTinh.NU, "079200000002", null, chu1);
        taoKhach("Lê Văn Cường", GioiTinh.NAM, "079200000003", null, chu2);
    }

    private User taoUser(String username, String hoTen, String sdt, VaiTro vaiTro) {
        User u = new User();
        u.setUsername(username);
        u.setPassword(passwordEncoder.encode("123456"));
        u.setHoTen(hoTen);
        u.setSoDienThoai(sdt);
        u.setVaiTro(vaiTro);
        return userRepository.save(u);
    }

    private NhaTro taoNhaTro(String ten, String diaChi, String phuongXa, int ngayChot, User chu) {
        NhaTro n = new NhaTro();
        n.setTen(ten);
        n.setDiaChi(diaChi);
        n.setPhuongXa(phuongXa);
        n.setTinhThanh("TP. Hồ Chí Minh");
        n.setNgayChotChiSo(ngayChot);
        n.setChuTro(chu);
        return nhaTroRepository.save(n);
    }

    private void taoPhong(NhaTro nha, String so, LoaiPhong loai, long gia, double dienTich, int soNguoi,
            TrangThaiPhong trangThai) {
        Phong p = new Phong();
        p.setNhaTro(nha);
        p.setSoPhong(so);
        p.setLoaiPhong(loai);
        p.setGiaThue(BigDecimal.valueOf(gia));
        p.setDienTich(dienTich);
        p.setSoNguoiToiDa(soNguoi);
        p.setTrangThai(trangThai);
        phongRepository.save(p);
    }

    private void taoKhach(String hoTen, GioiTinh gioiTinh, String cccd, User taiKhoan, User chu) {
        KhachThue k = new KhachThue();
        k.setHoTen(hoTen);
        k.setGioiTinh(gioiTinh);
        k.setCccd(cccd);
        k.setTaiKhoan(taiKhoan);
        k.setChuTro(chu);
        khachThueRepository.save(k);
    }
}
