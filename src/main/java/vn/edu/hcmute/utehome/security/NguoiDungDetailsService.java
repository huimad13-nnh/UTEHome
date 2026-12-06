package vn.edu.hcmute.utehome.security;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import vn.edu.hcmute.utehome.repository.UserRepository;

@Service
@RequiredArgsConstructor
public class NguoiDungDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .map(NguoiDung::new)
                .orElseThrow(() -> new UsernameNotFoundException(username));
    }
}
