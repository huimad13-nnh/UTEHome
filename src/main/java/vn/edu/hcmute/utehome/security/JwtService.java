package vn.edu.hcmute.utehome.security;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Date;
import java.util.Optional;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;

/**
 * Tạo / đọc JWT (HS256) và cookie chứa token.
 * Token để trong cookie HttpOnly nên JavaScript không đọc được (chống đánh cắp qua XSS).
 */
@Service
public class JwtService {
    public static final String COOKIE = "UTEHOME_TOKEN";

    private final SecretKey key;
    private final long thoiHanMs;

    public JwtService(@Value("${app.jwt.secret}") String secret,
            @Value("${app.jwt.expiration-ms}") long thoiHanMs) {
        byte[] bytes = secret == null ? new byte[0] : secret.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < 32) {
            throw new IllegalStateException("JWT_SECRET phải dài ít nhất 32 ký tự (HS256)");
        }
        this.key = Keys.hmacShaKeyFor(bytes);
        this.thoiHanMs = thoiHanMs;
    }

    public String taoToken(NguoiDung nd) {
        Date now = new Date();
        return Jwts.builder()
                .subject(nd.getUsername())
                .claim("vaiTro", nd.getVaiTro().name())
                .issuedAt(now)
                .expiration(new Date(now.getTime() + thoiHanMs))
                .signWith(key)
                .compact();
    }

    /** Username trong token; rỗng nếu token sai chữ ký, hết hạn hoặc hỏng. */
    public Optional<String> docUsername(String token) {
        try {
            return Optional.ofNullable(Jwts.parser().verifyWith(key).build()
                    .parseSignedClaims(token).getPayload().getSubject());
        } catch (JwtException | IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    public String docCookie(HttpServletRequest request) {
        if (request.getCookies() == null) {
            return null;
        }
        for (Cookie c : request.getCookies()) {
            if (COOKIE.equals(c.getName())) {
                return c.getValue();
            }
        }
        return null;
    }

    public ResponseCookie taoCookie(String token, boolean https) {
        return cookie(token, Duration.ofMillis(thoiHanMs), https);
    }

    public ResponseCookie xoaCookie(boolean https) {
        return cookie("", Duration.ZERO, https);
    }

    private ResponseCookie cookie(String giaTri, Duration maxAge, boolean https) {
        return ResponseCookie.from(COOKIE, giaTri)
                .httpOnly(true)
                .secure(https)
                .sameSite("Lax")
                .path("/")
                .maxAge(maxAge)
                .build();
    }
}
