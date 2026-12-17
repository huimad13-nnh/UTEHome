package vn.edu.hcmute.utehome.services;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import lombok.RequiredArgsConstructor;
import vn.edu.hcmute.utehome.entity.NhaTro;
import vn.edu.hcmute.utehome.repository.NhaTroRepository;
import vn.edu.hcmute.utehome.repository.PhongRepository;
import vn.edu.hcmute.utehome.repository.UserRepository;
import vn.edu.hcmute.utehome.utils.TinhThanh;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class NhaTroService {
    private final NhaTroRepository nhaTroRepository;
    private final PhongRepository phongRepository;
    private final UserRepository userRepository;
    private final QuyenSoHuuService quyenSoHuuService;

    public List<NhaTro> dsCuaChuTro(Long chuTroId) {
        return nhaTroRepository.findByChuTroId(chuTroId);
    }

    public NhaTro lay(Long id, Long chuTroId) {
        NhaTro nhaTro = nhaTroRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        quyenSoHuuService.kiemTra(nhaTro.getChuTro(), chuTroId);
        return nhaTro;
    }

    /** Thêm (form.id == null) hoặc sửa nhà trọ. Tỉnh / thành phải thuộc danh sách 34 tỉnh. */
    @Transactional
    public NhaTro luu(NhaTro form, Long chuTroId) {
        if (!TinhThanh.DS.contains(form.getTinhThanh())) {
            throw new IllegalStateException("Tỉnh / thành không hợp lệ");
        }
        NhaTro nhaTro = form.getId() == null ? new NhaTro() : lay(form.getId(), chuTroId);
        if (nhaTro.getChuTro() == null) {
            nhaTro.setChuTro(userRepository.getReferenceById(chuTroId));
        }
        nhaTro.setTen(form.getTen().trim());
        nhaTro.setDiaChi(form.getDiaChi().trim());
        nhaTro.setPhuongXa(form.getPhuongXa().trim());
        nhaTro.setTinhThanh(form.getTinhThanh());
        nhaTro.setMoTa(form.getMoTa());
        nhaTro.setQuyDinh(form.getQuyDinh());
        nhaTro.setNgayChotChiSo(form.getNgayChotChiSo());
        return nhaTroRepository.save(nhaTro);
    }

    /** BR-NT1: chỉ xóa nhà trọ chưa có phòng. */
    @Transactional
    public void xoa(Long id, Long chuTroId) {
        NhaTro nhaTro = lay(id, chuTroId);
        if (phongRepository.existsByNhaTroId(id)) {
            throw new IllegalStateException("Nhà trọ còn phòng, hãy xóa phòng trước");
        }
        nhaTroRepository.delete(nhaTro);
    }
}
