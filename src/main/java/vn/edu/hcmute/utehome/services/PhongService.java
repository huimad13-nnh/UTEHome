package vn.edu.hcmute.utehome.services;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import lombok.RequiredArgsConstructor;
import vn.edu.hcmute.utehome.entity.NhaTro;
import vn.edu.hcmute.utehome.entity.Phong;
import vn.edu.hcmute.utehome.entity.TrangThaiPhong;
import vn.edu.hcmute.utehome.repository.NhaTroRepository;
import vn.edu.hcmute.utehome.repository.PhongRepository;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PhongService {

    private final PhongRepository phongRepository;
    private final NhaTroRepository nhaTroRepository;
    private final QuyenSoHuuService quyenSoHuuService;

    public List<Phong> dsConTrong() {
        return phongRepository.findByTrangThai(TrangThaiPhong.CON_TRONG);
    }

    public List<Phong> dsCuaChuTro(Long chuTroId) {
        return phongRepository.findByNhaTroChuTroId(chuTroId);
    }

    public Phong lay(Long id, Long chuTroId) {
        Phong phong = phongRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        quyenSoHuuService.kiemTra(phong.getNhaTro().getChuTro(), chuTroId);
        return phong;
    }

    /** Thêm mới (form.id == null) hoặc cập nhật phòng. Trạng thái DA_THUE chỉ do hợp đồng đổi. */
    @Transactional
    public Phong luu(Phong form, Long nhaTroId, Long chuTroId) {
        NhaTro nhaTro = nhaTroRepository.findById(nhaTroId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        quyenSoHuuService.kiemTra(nhaTro.getChuTro(), chuTroId);

        Phong phong = form.getId() == null ? new Phong() : lay(form.getId(), chuTroId);
        TrangThaiPhong trangThaiMoi = form.getTrangThai() == null ? TrangThaiPhong.CON_TRONG : form.getTrangThai();
        if (phong.getTrangThai() == TrangThaiPhong.DA_THUE && trangThaiMoi != TrangThaiPhong.DA_THUE) {
            throw new IllegalStateException("Phòng đang có hợp đồng, hãy kết thúc hợp đồng trước khi đổi trạng thái");
        }
        if (phong.getTrangThai() != TrangThaiPhong.DA_THUE && trangThaiMoi == TrangThaiPhong.DA_THUE) {
            throw new IllegalStateException("Phòng chỉ chuyển sang Đã thuê khi lập hợp đồng");
        }

        phong.setSoPhong(form.getSoPhong());
        phong.setGiaThue(form.getGiaThue());
        phong.setDienTich(form.getDienTich());
        phong.setAnhUrl(form.getAnhUrl());
        phong.setTrangThai(trangThaiMoi);
        phong.setNhaTro(nhaTro);
        return phongRepository.save(phong);
    }
}
