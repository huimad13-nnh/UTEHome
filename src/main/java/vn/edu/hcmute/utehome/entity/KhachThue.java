package vn.edu.hcmute.utehome.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(name = "uk_kt_cccd", columnNames = {"chu_tro_id", "cccd"}))
@Getter @Setter @NoArgsConstructor
public class KhachThue {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false)
    private String hoTen;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 5)
    private GioiTinh gioiTinh;

    @NotBlank
    @Column(nullable = false, length = 12)
    private String cccd;

    @Column(length = 15)
    private String soDienThoai;

    @Email
    private String gmail;

    @Column(length = 20)
    private String mssv;

    private String thuongTru;

    private String tamTru;

    /** Khách tự nhập. */
    private String dienUuTien;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TrangThaiUuTien trangThaiUuTien = TrangThaiUuTien.KHONG_CO;

    @Column(length = 500)
    private String anhMinhChungUrl;

    /** Để xóa ảnh trên Cloudinary. */
    private String anhMinhChungPublicId;

    private boolean daXacNhanThongTin;

    /** Tài khoản đăng nhập của khách, null nếu khách chưa có tài khoản. */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User taiKhoan;

    /** Chủ trọ quản lý khách này, dùng để kiểm tra quyền (403). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chu_tro_id", nullable = false)
    private User chuTro;
}
