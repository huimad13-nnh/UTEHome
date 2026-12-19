package vn.edu.hcmute.utehome.config;

import java.util.Map;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.ExceptionMappingAuthenticationFailureHandler;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfAuthenticationStrategy;
import org.springframework.security.web.csrf.CsrfFilter;

import vn.edu.hcmute.utehome.security.CsrfCookieFilter;
import vn.edu.hcmute.utehome.security.DangNhapThanhCongHandler;
import vn.edu.hcmute.utehome.security.JwtFilter;
import vn.edu.hcmute.utehome.security.JwtService;
import vn.edu.hcmute.utehome.security.NguoiDungDetailsService;

/**
 * Xác thực bằng JWT trong cookie HttpOnly, không giữ đăng nhập trong session (STATELESS).
 * Form /login kiểm tra mật khẩu → DangNhapThanhCongHandler cấp token → JwtFilter đọc token mỗi request.
 */
@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http, DangNhapThanhCongHandler dangNhapThanhCong,
            JwtService jwtService, NguoiDungDetailsService userDetailsService) throws Exception {
        ExceptionMappingAuthenticationFailureHandler dangNhapLoi = new ExceptionMappingAuthenticationFailureHandler();
        dangNhapLoi.setDefaultFailureUrl("/login?error");
        dangNhapLoi.setExceptionMappings(Map.of(DisabledException.class.getName(), "/login?khoa"));

        CookieCsrfTokenRepository csrfRepo = new CookieCsrfTokenRepository();
        // Mặc định Spring đổi CSRF token mỗi lần "xác thực". JwtFilter xác thực lại ở MỌI request
        // nên token bị đổi liên tục → form POST bị 403. Chỉ đổi token khi đăng nhập bằng form.
        CsrfAuthenticationStrategy doiTokenKhiDangNhap = new CsrfAuthenticationStrategy(csrfRepo);

        http.authorizeHttpRequests(a -> a
                        .requestMatchers("/", "/error", "/css/**", "/js/**", "/img/**").permitAll()
                        .requestMatchers("/chat", "/chat/**", "/ws/**").permitAll() // chat khách vãng lai
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .requestMatchers("/chu-tro/**").hasRole("CHU_TRO")
                        .requestMatchers("/khach-thue/**").hasRole("KHACH_THUE")
                        .anyRequest().authenticated())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .requestCache(r -> r.requestCache(DangNhapThanhCongHandler.REQUEST_CACHE))
                // CSRF token để trong cookie thay vì session; form Thymeleaf (th:action) vẫn tự chèn _csrf
                .csrf(c -> c.csrfTokenRepository(csrfRepo)
                        .sessionAuthenticationStrategy((auth, req, res) -> {
                            if ("POST".equals(req.getMethod())
                                    && (req.getContextPath() + "/login").equals(req.getRequestURI())) {
                                doiTokenKhiDangNhap.onAuthentication(auth, req, res);
                            }
                        })
                        .ignoringRequestMatchers("/ws/**")) // SockJS xhr fallback; client không gửi tin qua WS
                .addFilterAfter(new CsrfCookieFilter(), CsrfFilter.class) // ghi cookie XSRF-TOKEN trước khi render
                .addFilterBefore(new JwtFilter(jwtService, userDetailsService),
                        UsernamePasswordAuthenticationFilter.class)
                .formLogin(f -> f.loginPage("/login").permitAll()
                        .successHandler(dangNhapThanhCong)
                        .failureHandler(dangNhapLoi))
                .logout(l -> l.deleteCookies(JwtService.COOKIE)
                        .logoutSuccessUrl("/login?logout"));
        return http.build();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
