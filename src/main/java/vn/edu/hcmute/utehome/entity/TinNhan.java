package vn.edu.hcmute.utehome.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter @Setter @NoArgsConstructor
public class TinNhan {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false, length = 2000)
    private String noiDung;

    @Column(nullable = false)
    private LocalDateTime thoiGian = LocalDateTime.now();

    /** true: admin gửi, false: khách vãng lai gửi. */
    private boolean tuAdmin;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cuoc_tro_chuyen_id", nullable = false)
    private CuocTroChuyen cuocTroChuyen;

    /** Null nếu khách gửi. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "admin_id")
    private User admin;
}
