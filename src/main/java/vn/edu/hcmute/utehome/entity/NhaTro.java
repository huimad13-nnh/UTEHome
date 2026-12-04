package vn.edu.hcmute.utehome.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter @Setter @NoArgsConstructor
public class NhaTro {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String ten;

    @NotBlank
    private String diaChi;

    @Column(length = 2000)
    private String moTa;

    private String anhUrl;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chu_tro_id", nullable = false)
    private User chuTro;
}
