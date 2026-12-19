package vn.edu.hcmute.utehome.config;

import java.util.Map;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.ExceptionMappingAuthenticationFailureHandler;

import vn.edu.hcmute.utehome.security.DangNhapThanhCongHandler;

@Configuration
public class SecurityConfig {

    // shortcut: đăng nhập form + session để thử giao diện, chuyển sang JWT khi làm API/đăng nhập thật
    @Bean
    SecurityFilterChain filterChain(HttpSecurity http, DangNhapThanhCongHandler dangNhapThanhCong) throws Exception {
        ExceptionMappingAuthenticationFailureHandler dangNhapLoi = new ExceptionMappingAuthenticationFailureHandler();
        dangNhapLoi.setDefaultFailureUrl("/login?error");
        dangNhapLoi.setExceptionMappings(Map.of(DisabledException.class.getName(), "/login?khoa"));

        http.authorizeHttpRequests(a -> a
                        .requestMatchers("/", "/error", "/css/**", "/js/**", "/img/**").permitAll()
                        .requestMatchers("/chat", "/chat/**", "/ws/**").permitAll() // chat khách vãng lai
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .requestMatchers("/chu-tro/**").hasRole("CHU_TRO")
                        .requestMatchers("/khach-thue/**").hasRole("KHACH_THUE")
                        .anyRequest().authenticated())
                .csrf(c -> c.ignoringRequestMatchers("/ws/**")) // SockJS xhr fallback; client không gửi tin qua WS
                .formLogin(f -> f.loginPage("/login").permitAll()
                        .successHandler(dangNhapThanhCong)
                        .failureHandler(dangNhapLoi))
                .logout(l -> l.logoutSuccessUrl("/login?logout"));
        return http.build();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
