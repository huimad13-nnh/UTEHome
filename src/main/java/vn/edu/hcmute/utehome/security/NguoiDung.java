package vn.edu.hcmute.utehome.security;

import java.util.Collection;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import lombok.Getter;
import vn.edu.hcmute.utehome.entity.User;
import vn.edu.hcmute.utehome.entity.VaiTro;

/** Người dùng đang đăng nhập, lấy bằng @AuthenticationPrincipal. Không giữ entity để tránh lazy-load ngoài session. */
@Getter
public class NguoiDung implements UserDetails {
    private final Long id;
    private final String username;
    private final String password;
    private final String hoTen;
    private final VaiTro vaiTro;
    private final boolean enabled;

    public NguoiDung(User u) {
        id = u.getId();
        username = u.getUsername();
        password = u.getPassword();
        hoTen = u.getHoTen();
        vaiTro = u.getVaiTro();
        enabled = u.isEnabled();
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + vaiTro));
    }
}
