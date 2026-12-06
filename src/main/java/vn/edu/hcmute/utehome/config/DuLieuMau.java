package vn.edu.hcmute.utehome.config;

import java.math.BigDecimal;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import vn.edu.hcmute.utehome.entity.*;
import vn.edu.hcmute.utehome.repository.*;

/** Dữ liệu thử cho máy dev: chỉ chạy khi DU_LIEU_MAU=true và bảng users đang trống. */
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
        taoChuTro("chutro1", "Chủ trọ Một", "Nhà trọ Sư Phạm", "1 Võ Văn Ngân, Thủ Đức");
        taoChuTro("chutro2", "Chủ trọ Hai", "Nhà trọ Linh Trung", "5 Linh Trung, Thủ Đức");
    }

    private void taoChuTro(String username, String hoTen, String tenNha, String diaChi) {
        User chu = new User();
        chu.setUsername(username);
        chu.setPassword(passwordEncoder.encode("123456"));
        chu.setHoTen(hoTen);
        chu.setVaiTro(VaiTro.CHU_TRO);
        userRepository.save(chu);

        NhaTro nha = new NhaTro();
        nha.setTen(tenNha);
        nha.setDiaChi(diaChi);
        nha.setChuTro(chu);
        nhaTroRepository.save(nha);

        for (int i = 1; i <= 3; i++) {
            Phong p = new Phong();
            p.setSoPhong(username.substring(username.length() - 1) + "0" + i);
            p.setGiaThue(new BigDecimal(1_500_000 + i * 500_000));
            p.setDienTich(15.0 + i * 5);
            p.setTrangThai(i == 3 ? TrangThaiPhong.DANG_SUA : TrangThaiPhong.CON_TRONG);
            p.setNhaTro(nha);
            phongRepository.save(p);
        }

        for (String ten : new String[] { "Nguyễn Văn An", "Trần Thị Bình" }) {
            KhachThue k = new KhachThue();
            k.setHoTen(ten + " (" + username + ")");
            k.setCccd("0790" + Math.abs((ten + username).hashCode() % 100_000_000));
            k.setChuTro(chu);
            khachThueRepository.save(k);
        }
    }
}
