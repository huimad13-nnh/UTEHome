package vn.edu.hcmute.utehome.security;

import java.io.IOException;

import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * CSRF token lưu trong cookie được sinh "lười": chỉ khi trang đọc tới ${_csrf}.
 * Lúc đó Thymeleaf có thể đã gửi header đi nên cookie XSRF-TOKEN không được ghi → form POST bị 403.
 * Filter này đọc token ngay đầu request để cookie luôn được ghi trước khi render.
 * Không đánh dấu @Component: tạo trong SecurityConfig.
 */
public class CsrfCookieFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        CsrfToken token = (CsrfToken) request.getAttribute(CsrfToken.class.getName());
        if (token != null) {
            token.getToken();
        }
        chain.doFilter(request, response);
    }
}
