package vn.edu.hcmute.utehome.services;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import lombok.RequiredArgsConstructor;
import vn.edu.hcmute.utehome.entity.KhachThue;
import vn.edu.hcmute.utehome.repository.KhachThueRepository;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class KhachThueService {
    private final KhachThueRepository khachThueRepository;

    public List<KhachThue> dsCuaChuTro(Long chuTroId) {
        return khachThueRepository.findByChuTroId(chuTroId);
    }

    public KhachThue layTheoTaiKhoan(Long userId) {
        return khachThueRepository.findByTaiKhoanId(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tài khoản chưa gắn hồ sơ khách thuê"));
    }
}
