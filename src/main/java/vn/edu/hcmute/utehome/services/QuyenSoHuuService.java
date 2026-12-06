package vn.edu.hcmute.utehome.services;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import vn.edu.hcmute.utehome.entity.User;

@Service
public class QuyenSoHuuService {

    /** Chủ trọ chỉ thao tác dữ liệu của mình, sai chủ → 403. */
    public void kiemTra(User chuSoHuu, Long chuTroId) {
        if (chuSoHuu == null || !chuSoHuu.getId().equals(chuTroId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Bạn không có quyền với dữ liệu này");
        }
    }
}
