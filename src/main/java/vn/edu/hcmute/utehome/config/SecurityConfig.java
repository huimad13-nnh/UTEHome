package vn.edu.hcmute.utehome.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    // shortcut: đăng nhập form + session để thử giao diện, chuyển sang JWT khi làm API/đăng nhập thật
    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(a -> a
                        .requestMatchers("/", "/error", "/css/**", "/js/**", "/img/**").permitAll()
<<<<<<< HEAD
                        .requestMatchers("/chat", "/chat/**", "/ws/**").permitAll() // chat khách vãng lai
=======
>>>>>>> f4203a5c99135162978d682980ab9e89fac94bf5
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .requestMatchers("/chu-tro/**").hasRole("CHU_TRO")
                        .requestMatchers("/khach-thue/**").hasRole("KHACH_THUE")
                        .anyRequest().authenticated())
<<<<<<< HEAD
                .csrf(c -> c.ignoringRequestMatchers("/ws/**")) // SockJS xhr fallback; client không gửi tin qua WS
=======
>>>>>>> f4203a5c99135162978d682980ab9e89fac94bf5
                .formLogin(Customizer.withDefaults())
                .logout(l -> l.logoutSuccessUrl("/"));
        return http.build();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
