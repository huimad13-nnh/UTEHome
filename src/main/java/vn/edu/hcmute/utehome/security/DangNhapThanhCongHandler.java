package vn.edu.hcmute.utehome.security;

import java.io.IOException;

import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.security.web.savedrequest.HttpSessionRequestCache;
import org.springframework.security.web.savedrequest.RequestCache;
import org.springframework.stereotype.Component;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** Đăng nhập xong: quay lại trang đang mở dở (nếu có), không thì về trang chính theo vai trò. */
@Component
public class DangNhapThanhCongHandler implements AuthenticationSuccessHandler {
    private final RequestCache requestCache = new HttpSessionRequestCache();
    private final SavedRequestAwareAuthenticationSuccessHandler quayLai = new SavedRequestAwareAuthenticationSuccessHandler();

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
            Authentication authentication) throws IOException, ServletException {
        if (requestCache.getRequest(request, response) != null) {
            quayLai.onAuthenticationSuccess(request, response, authentication);
            return;
        }
        NguoiDung nd = (NguoiDung) authentication.getPrincipal();
        String dich = switch (nd.getVaiTro()) {
            case ADMIN -> "/admin/tai-khoan";
            case CHU_TRO -> "/chu-tro/dashboard";
            case KHACH_THUE -> "/khach-thue/hop-dong";
        };
        response.sendRedirect(request.getContextPath() + dich);
    }
}
