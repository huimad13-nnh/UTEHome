package vn.edu.hcmute.utehome.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.edu.hcmute.utehome.entity.VaiTro;

/** Form admin thêm / sửa tài khoản. matKhau chỉ bắt buộc khi thêm mới. */
@Getter @Setter @NoArgsConstructor
public class TaiKhoanForm {
    private Long id;

    @NotBlank
    @Pattern(regexp = "[A-Za-z0-9._]{4,50}", message = "4–50 ký tự: chữ không dấu, số, dấu chấm, gạch dưới")
    private String username;

    @NotBlank
    private String hoTen;

    @Email
    private String email;

    @Pattern(regexp = "^$|\\d{9,15}", message = "Số điện thoại 9–15 chữ số")
    private String soDienThoai;

    @NotNull
    private VaiTro vaiTro;

    private String matKhau;
}
