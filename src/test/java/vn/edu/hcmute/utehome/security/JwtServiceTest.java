package vn.edu.hcmute.utehome.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseCookie;

import vn.edu.hcmute.utehome.entity.User;
import vn.edu.hcmute.utehome.entity.VaiTro;

class JwtServiceTest {
    private static final String SECRET = "khoa-bi-mat-chi-dung-cho-test-0123456789";

    private NguoiDung chuTro() {
        User u = new User();
        u.setId(2L);
        u.setUsername("chutro1");
        u.setPassword("x");
        u.setHoTen("Chủ trọ 1");
        u.setVaiTro(VaiTro.CHU_TRO);
        return new NguoiDung(u);
    }

    @Test
    void taoVaDocToken_dungUsername() {
        JwtService jwt = new JwtService(SECRET, 60_000);
        assertThat(jwt.docUsername(jwt.taoToken(chuTro()))).contains("chutro1");
    }

    @Test
    void tokenHetHan_biTuChoi() {
        JwtService jwt = new JwtService(SECRET, -1_000);
        assertThat(jwt.docUsername(jwt.taoToken(chuTro()))).isEmpty();
    }

    @Test
    void tokenKyBangKhoaKhac_biTuChoi() {
        String token = new JwtService(SECRET + "-khac", 60_000).taoToken(chuTro());
        assertThat(new JwtService(SECRET, 60_000).docUsername(token)).isEmpty();
    }

    @Test
    void tokenRac_biTuChoi() {
        assertThat(new JwtService(SECRET, 60_000).docUsername("abc.def.ghi")).isEmpty();
    }

    @Test
    void secretNgan_baoLoi() {
        assertThatThrownBy(() -> new JwtService("ngan", 60_000)).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void cookie_httpOnly() {
        ResponseCookie c = new JwtService(SECRET, 60_000).taoCookie("t", false);
        assertThat(c.isHttpOnly()).isTrue();
        assertThat(c.getName()).isEqualTo(JwtService.COOKIE);
        assertThat(c.getMaxAge().getSeconds()).isEqualTo(60);
    }
}
