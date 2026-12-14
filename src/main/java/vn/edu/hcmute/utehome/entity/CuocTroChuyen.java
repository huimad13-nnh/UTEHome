package vn.edu.hcmute.utehome.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Cuộc chat giữa một khách vãng lai (nhận diện bằng cookie) và admin. */
@Entity
@Getter @Setter @NoArgsConstructor
public class CuocTroChuyen {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 64)
    private String guestToken;

    @Column(length = 100)
    private String tenKhach;

    @Column(length = 15)
    private String soDienThoai;

    @Column(nullable = false)
    private LocalDateTime batDau = LocalDateTime.now();
}
