package vn.edu.hcmute.utehome.security;

import java.io.IOException;

import org.springframework.http.HttpHeaders;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.security.web.savedrequest.CookieRequestCache;
import org.springframework.security.web.savedrequest.RequestCache;
import org.springframework.stereotype.Component;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Đăng nhập xong: cấp JWT vào cookie HttpOnly, rồi quay lại trang đang mở dở (nếu có),
 * không thì về trang chính theo vai trò. Trang mở dở lưu bằng cookie (không dùng session).
 */
@Component
public class DangNhapThanhCongHandler implements AuthenticationSuccessHandler {
    public static final RequestCache REQUEST_CACHE = new CookieRequestCache();

    private final JwtService jwtService;
    private final SavedRequestAwareAuthenticationSuccessHandler quayLai = new SavedRequestAwareAuthenticationSuccessHandler();

    public DangNhapThanhCongHandler(JwtService jwtService) {
        this.jwtService = jwtService;
        quayLai.setRequestCache(REQUEST_CACHE);
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
            Authentication authentication) throws IOException, ServletException {
        NguoiDung nd = (NguoiDung) authentication.getPrincipal();
        response.addHeader(HttpHeaders.SET_COOKIE,
                jwtService.taoCookie(jwtService.taoToken(nd), request.isSecure()).toString());

        if (REQUEST_CACHE.getRequest(request, response) != null) {
            quayLai.onAuthenticationSuccess(request, response, authentication);
            return;
        }
        String dich = switch (nd.getVaiTro()) {
            case ADMIN -> "/admin/tai-khoan";
            case CHU_TRO -> "/chu-tro/dashboard";
            case KHACH_THUE -> "/khach-thue/hop-dong";
        };
        response.sendRedirect(request.getContextPath() + dich);
    }
}
