package vn.edu.hcmute.utehome.security;

import java.io.IOException;
import java.util.Optional;

import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

/**
 * Đọc JWT trong cookie mỗi request và đặt người dùng vào SecurityContext.
 * Tải lại user từ DB để tài khoản bị khóa/xóa mất quyền ngay, không chờ token hết hạn.
 * Không đánh dấu @Component: tạo trong SecurityConfig để Spring Boot không đăng ký filter 2 lần.
 */
@RequiredArgsConstructor
public class JwtFilter extends OncePerRequestFilter {
    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String token = jwtService.docCookie(request);
        if (token != null && !token.isEmpty() && SecurityContextHolder.getContext().getAuthentication() == null) {
            Optional<UserDetails> user = jwtService.docUsername(token)
                    .flatMap(this::tai)
                    .filter(UserDetails::isEnabled);
            if (user.isPresent()) {
                UserDetails ud = user.get();
                UsernamePasswordAuthenticationToken auth =
                        UsernamePasswordAuthenticationToken.authenticated(ud, null, ud.getAuthorities());
                auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContext ctx = SecurityContextHolder.createEmptyContext();
                ctx.setAuthentication(auth);
                SecurityContextHolder.setContext(ctx);
            } else {
                // token hỏng / hết hạn / tài khoản bị khóa → xóa cookie, coi như chưa đăng nhập
                response.addHeader(HttpHeaders.SET_COOKIE, jwtService.xoaCookie(request.isSecure()).toString());
            }
        }
        chain.doFilter(request, response);
    }

    private Optional<UserDetails> tai(String username) {
        try {
            return Optional.of(userDetailsService.loadUserByUsername(username));
        } catch (UsernameNotFoundException e) {
            return Optional.empty();
        }
    }
}
