package vn.edu.hcmute.utehome.services;

import java.util.List;

import org.springframework.http.HttpStatus;
<<<<<<< HEAD
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
=======
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
>>>>>>> f4203a5c99135162978d682980ab9e89fac94bf5
import org.springframework.web.server.ResponseStatusException;

import lombok.RequiredArgsConstructor;
import vn.edu.hcmute.utehome.entity.KhachThue;
<<<<<<< HEAD
import vn.edu.hcmute.utehome.entity.TrangThaiUuTien;
import vn.edu.hcmute.utehome.entity.User;
import vn.edu.hcmute.utehome.entity.VaiTro;
import vn.edu.hcmute.utehome.repository.HopDongRepository;
import vn.edu.hcmute.utehome.repository.KhachThueRepository;
import vn.edu.hcmute.utehome.repository.UserRepository;
=======
import vn.edu.hcmute.utehome.repository.KhachThueRepository;
>>>>>>> f4203a5c99135162978d682980ab9e89fac94bf5

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class KhachThueService {
<<<<<<< HEAD
    static final int DO_DAI_MAT_KHAU_TOI_THIEU = 6;

    private final KhachThueRepository khachThueRepository;
    private final UserRepository userRepository;
    private final HopDongRepository hopDongRepository;
    private final PasswordEncoder passwordEncoder;
    private final QuyenSoHuuService quyenSoHuuService;
    private final CloudinaryService cloudinaryService;
    private final ThongBaoService thongBaoService;
=======
    private final KhachThueRepository khachThueRepository;
>>>>>>> f4203a5c99135162978d682980ab9e89fac94bf5

    public List<KhachThue> dsCuaChuTro(Long chuTroId) {
        return khachThueRepository.findByChuTroId(chuTroId);
    }

<<<<<<< HEAD
    public KhachThue lay(Long id, Long chuTroId) {
        KhachThue khach = khachThueRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        quyenSoHuuService.kiemTra(khach.getChuTro(), chuTroId);
        return khach;
    }

=======
>>>>>>> f4203a5c99135162978d682980ab9e89fac94bf5
    public KhachThue layTheoTaiKhoan(Long userId) {
        return khachThueRepository.findByTaiKhoanId(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tài khoản chưa gắn hồ sơ khách thuê"));
    }
<<<<<<< HEAD

    /** Chủ trọ thêm / sửa hồ sơ khách. BR-KT1: sửa xong khách phải xác nhận lại. BR-KT4: CCCD không trùng. */
    @Transactional
    public KhachThue luu(KhachThue form, Long chuTroId) {
        String cccd = form.getCccd().trim();
        boolean trung = form.getId() == null
                ? khachThueRepository.existsByChuTroIdAndCccd(chuTroId, cccd)
                : khachThueRepository.existsByChuTroIdAndCccdAndIdNot(chuTroId, cccd, form.getId());
        if (trung) {
            throw new IllegalStateException("Đã có khách thuê với CCCD " + cccd);
        }
        KhachThue khach = form.getId() == null ? new KhachThue() : lay(form.getId(), chuTroId);
        if (khach.getChuTro() == null) {
            khach.setChuTro(userRepository.getReferenceById(chuTroId));
        }
        khach.setHoTen(form.getHoTen().trim());
        khach.setGioiTinh(form.getGioiTinh());
        khach.setCccd(cccd);
        khach.setSoDienThoai(form.getSoDienThoai());
        khach.setGmail(form.getGmail());
        khach.setMssv(form.getMssv());
        khach.setThuongTru(form.getThuongTru());
        khach.setTamTru(form.getTamTru());
        String uuTienMoi = form.getDienUuTien() == null || form.getDienUuTien().isBlank() ? null : form.getDienUuTien().trim();
        if (!java.util.Objects.equals(uuTienMoi, khach.getDienUuTien())) {
            // đổi diện ưu tiên thì phải admin duyệt lại (BR-KT2)
            khach.setDienUuTien(uuTienMoi);
            khach.setTrangThaiUuTien(uuTienMoi == null ? TrangThaiUuTien.KHONG_CO : TrangThaiUuTien.CHO_DUYET);
        }
        khach.setDaXacNhanThongTin(false);
        khach = khachThueRepository.save(khach);
        if (form.getId() != null) {
            thongBaoService.gui(khach.getChuTro(), khach.getTaiKhoan(), "Thông tin cá nhân đã được cập nhật",
                    "Chủ trọ vừa cập nhật hồ sơ của bạn. Vui lòng kiểm tra và xác nhận lại.");
        }
        return khach;
    }

    /** BR-KT3: chỉ xóa khách chưa từng có hợp đồng. Tài khoản (nếu có) bị khóa, không xóa. */
    @Transactional
    public void xoa(Long id, Long chuTroId) {
        KhachThue khach = lay(id, chuTroId);
        if (hopDongRepository.existsByKhachThueId(id)) {
            throw new IllegalStateException("Khách đã có hợp đồng, không xóa được");
        }
        if (khach.getTaiKhoan() != null) {
            khach.getTaiKhoan().setEnabled(false);
        }
        khachThueRepository.delete(khach);
    }

    /** BR-TK1, BR-TK3: chủ trọ tạo tài khoản KHACH_THUE cho khách của mình. */
    @Transactional
    public User taoTaiKhoan(Long khachId, Long chuTroId, String username, String matKhau) {
        KhachThue khach = lay(khachId, chuTroId);
        if (khach.getTaiKhoan() != null) {
            throw new IllegalStateException("Khách đã có tài khoản " + khach.getTaiKhoan().getUsername());
        }
        String ten = username == null ? "" : username.trim();
        if (!ten.matches("[A-Za-z0-9._]{4,50}")) {
            throw new IllegalStateException("Tên đăng nhập 4–50 ký tự, chỉ gồm chữ không dấu, số, dấu chấm, gạch dưới");
        }
        if (userRepository.existsByUsername(ten)) {
            throw new IllegalStateException("Tên đăng nhập " + ten + " đã tồn tại");
        }
        if (matKhau == null || matKhau.length() < DO_DAI_MAT_KHAU_TOI_THIEU) {
            throw new IllegalStateException("Mật khẩu tối thiểu " + DO_DAI_MAT_KHAU_TOI_THIEU + " ký tự");
        }
        User user = new User();
        user.setUsername(ten);
        user.setPassword(passwordEncoder.encode(matKhau));
        user.setHoTen(khach.getHoTen());
        user.setEmail(khach.getGmail());
        user.setSoDienThoai(khach.getSoDienThoai());
        user.setVaiTro(VaiTro.KHACH_THUE);
        user = userRepository.save(user);
        khach.setTaiKhoan(user);
        return user;
    }

    // ---------- Khách thuê tự thao tác ----------

    /** BR-KT1: khách xác nhận thông tin cá nhân là đúng. */
    @Transactional
    public KhachThue xacNhanThongTin(Long userId) {
        KhachThue khach = layTheoTaiKhoan(userId);
        khach.setDaXacNhanThongTin(true);
        return khach;
    }

    /** BR-KT2: khách khai báo diện ưu tiên kèm ảnh minh chứng → CHO_DUYET, báo cho admin. */
    @Transactional
    public KhachThue khaiBaoUuTien(Long userId, String dienUuTien, MultipartFile minhChung) {
        KhachThue khach = layTheoTaiKhoan(userId);
        if (dienUuTien == null || dienUuTien.isBlank()) {
            throw new IllegalStateException("Nhập diện ưu tiên");
        }
        if (khach.getTrangThaiUuTien() == TrangThaiUuTien.CHO_DUYET) {
            throw new IllegalStateException("Diện ưu tiên đang chờ admin duyệt");
        }
        CloudinaryService.KetQuaUpload anh = cloudinaryService.upload(minhChung, "uu-tien");
        khach.setDienUuTien(dienUuTien.trim());
        khach.setAnhMinhChungUrl(anh.url());
        khach.setTrangThaiUuTien(TrangThaiUuTien.CHO_DUYET);
        for (User admin : userRepository.findByVaiTro(VaiTro.ADMIN)) {
            thongBaoService.gui(khach.getTaiKhoan(), admin, "Diện ưu tiên chờ duyệt",
                    khach.getHoTen() + ": " + khach.getDienUuTien());
        }
        return khach;
    }

    // ---------- Admin ----------

    public List<KhachThue> dsChoDuyetUuTien() {
        return khachThueRepository.findByTrangThaiUuTien(TrangThaiUuTien.CHO_DUYET);
    }

    /** BR-KT2: admin duyệt / từ chối diện ưu tiên, báo cho khách và chủ trọ. */
    @Transactional
    public KhachThue duyetUuTien(Long khachId, Long adminId, boolean duyet) {
        KhachThue khach = khachThueRepository.findById(khachId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (khach.getTrangThaiUuTien() != TrangThaiUuTien.CHO_DUYET) {
            throw new IllegalStateException("Diện ưu tiên không ở trạng thái chờ duyệt");
        }
        khach.setTrangThaiUuTien(duyet ? TrangThaiUuTien.DA_DUYET : TrangThaiUuTien.TU_CHOI);
        User admin = userRepository.getReferenceById(adminId);
        String tieuDe = "Diện ưu tiên " + (duyet ? "đã được duyệt" : "bị từ chối");
        String noiDung = khach.getHoTen() + ": " + khach.getDienUuTien();
        thongBaoService.gui(admin, khach.getTaiKhoan(), tieuDe, noiDung);
        thongBaoService.gui(admin, khach.getChuTro(), tieuDe, noiDung);
        return khach;
    }
=======
>>>>>>> f4203a5c99135162978d682980ab9e89fac94bf5
}
