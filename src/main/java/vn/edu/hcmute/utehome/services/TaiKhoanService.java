package vn.edu.hcmute.utehome.services;

import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import lombok.RequiredArgsConstructor;
import vn.edu.hcmute.utehome.dto.TaiKhoanForm;
import vn.edu.hcmute.utehome.entity.User;
import vn.edu.hcmute.utehome.entity.VaiTro;
import vn.edu.hcmute.utehome.repository.UserRepository;

/** Admin quản lý mọi tài khoản (BR-TK4..6). */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TaiKhoanService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public List<User> timKiem(VaiTro vaiTro, String tuKhoa) {
        return userRepository.timKiem(vaiTro, tuKhoa == null || tuKhoa.isBlank() ? null : tuKhoa.trim());
    }

    public User lay(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    public TaiKhoanForm formTu(User u) {
        TaiKhoanForm f = new TaiKhoanForm();
        f.setId(u.getId());
        f.setUsername(u.getUsername());
        f.setHoTen(u.getHoTen());
        f.setEmail(u.getEmail());
        f.setSoDienThoai(u.getSoDienThoai());
        f.setVaiTro(u.getVaiTro());
        return f;
    }

    /** Thêm mới cần mật khẩu; sửa không đổi username / vai trò (tránh lệch dữ liệu nhà trọ, khách thuê). */
    @Transactional
    public User luu(TaiKhoanForm form) {
        User user;
        if (form.getId() == null) {
            if (userRepository.existsByUsername(form.getUsername())) {
                throw new IllegalStateException("Tên đăng nhập " + form.getUsername() + " đã tồn tại");
            }
            if (form.getVaiTro() == VaiTro.KHACH_THUE) {
                throw new IllegalStateException("Tài khoản khách thuê do chủ trọ tạo từ hồ sơ khách");
            }
            kiemTraMatKhau(form.getMatKhau());
            user = new User();
            user.setUsername(form.getUsername());
            user.setVaiTro(form.getVaiTro());
            user.setPassword(passwordEncoder.encode(form.getMatKhau()));
        } else {
            user = lay(form.getId());
            if (form.getVaiTro() != user.getVaiTro()) {
                throw new IllegalStateException("Không đổi được vai trò của tài khoản đã tạo");
            }
        }
        user.setHoTen(form.getHoTen().trim());
        user.setEmail(form.getEmail() == null || form.getEmail().isBlank() ? null : form.getEmail().trim());
        user.setSoDienThoai(form.getSoDienThoai() == null || form.getSoDienThoai().isBlank() ? null : form.getSoDienThoai());
        return userRepository.save(user);
    }

    @Transactional
    public void datLaiMatKhau(Long id, String matKhau) {
        kiemTraMatKhau(matKhau);
        lay(id).setPassword(passwordEncoder.encode(matKhau));
    }

    /** BR-TK5: không tự khóa mình, luôn còn ít nhất 1 admin đang hoạt động. */
    @Transactional
    public User doiTrangThai(Long id, Long adminId) {
        if (id.equals(adminId)) {
            throw new IllegalStateException("Không thể tự khóa tài khoản của mình");
        }
        User user = lay(id);
        if (user.isEnabled() && user.getVaiTro() == VaiTro.ADMIN && userRepository.countByVaiTroAndEnabledTrue(VaiTro.ADMIN) <= 1) {
            throw new IllegalStateException("Phải còn ít nhất 1 admin đang hoạt động");
        }
        user.setEnabled(!user.isEnabled());
        return user;
    }

    /** BR-TK6: chỉ xóa tài khoản chưa có dữ liệu liên quan; có dữ liệu thì khóa thay vì xóa. */
    @Transactional
    public void xoa(Long id, Long adminId) {
        if (id.equals(adminId)) {
            throw new IllegalStateException("Không thể tự xóa tài khoản của mình");
        }
        User user = lay(id);
        if (user.getVaiTro() == VaiTro.ADMIN && user.isEnabled() && userRepository.countByVaiTroAndEnabledTrue(VaiTro.ADMIN) <= 1) {
            throw new IllegalStateException("Phải còn ít nhất 1 admin đang hoạt động");
        }
        try {
            userRepository.delete(user);
            userRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new IllegalStateException("Tài khoản đã có dữ liệu (nhà trọ, hồ sơ khách, thông báo...), hãy khóa thay vì xóa");
        }
    }

    private void kiemTraMatKhau(String matKhau) {
        if (matKhau == null || matKhau.length() < KhachThueService.DO_DAI_MAT_KHAU_TOI_THIEU) {
            throw new IllegalStateException("Mật khẩu tối thiểu " + KhachThueService.DO_DAI_MAT_KHAU_TOI_THIEU + " ký tự");
        }
    }
}
