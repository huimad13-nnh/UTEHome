package vn.edu.hcmute.utehome.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter @Setter @NoArgsConstructor
public class KhachThue {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String hoTen;

    @NotBlank
    @Column(length = 12)
    private String cccd;

    private String soDienThoai;

    private String queQuan;

    /** Tài khoản đăng nhập của khách, null nếu khách chưa có tài khoản. */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", unique = true)
    private User taiKhoan;

    /** Chủ trọ quản lý khách này, dùng để kiểm tra quyền (403). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chu_tro_id", nullable = false)
    private User chuTro;
}
