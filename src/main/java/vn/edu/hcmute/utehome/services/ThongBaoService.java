package vn.edu.hcmute.utehome.services;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.server.ResponseStatusException;

import lombok.RequiredArgsConstructor;
import vn.edu.hcmute.utehome.entity.HopDong;
import vn.edu.hcmute.utehome.entity.KhachThue;
import vn.edu.hcmute.utehome.entity.ThongBao;
import vn.edu.hcmute.utehome.entity.TrangThaiHopDong;
import vn.edu.hcmute.utehome.entity.User;
import vn.edu.hcmute.utehome.repository.HopDongRepository;
import vn.edu.hcmute.utehome.repository.KhachThueRepository;
import vn.edu.hcmute.utehome.repository.ThongBaoRepository;
import vn.edu.hcmute.utehome.repository.UserRepository;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ThongBaoService {
    private final ThongBaoRepository thongBaoRepository;
    private final HopDongRepository hopDongRepository;
    private final KhachThueRepository khachThueRepository;
    private final UserRepository userRepository;
    private final QuyenSoHuuService quyenSoHuuService;
    private final SimpMessagingTemplate messaging;

    public List<ThongBao> dsCuaToi(Long userId) {
        return thongBaoRepository.findByNguoiNhanIdOrderByThoiGianDesc(userId);
    }

    public List<ThongBao> dsDaGui(Long userId) {
        return thongBaoRepository.findTop50ByNguoiGuiIdOrderByThoiGianDesc(userId);
    }

    public long demChuaDoc(Long userId) {
        return thongBaoRepository.countByNguoiNhanIdAndDaDocFalse(userId);
    }

    /** Gửi 1 thông báo. Bỏ qua nếu người nhận null (khách chưa có tài khoản). */
    @Transactional
    public void gui(User nguoiGui, User nguoiNhan, String tieuDe, String noiDung) {
        if (nguoiNhan == null) {
            return;
        }
        ThongBao tb = new ThongBao();
        tb.setNguoiGui(nguoiGui);
        tb.setNguoiNhan(nguoiNhan);
        tb.setTieuDe(tieuDe);
        tb.setNoiDung(noiDung);
        thongBaoRepository.save(tb);
        dayRealtime(nguoiNhan.getUsername(), Map.of("tieuDe", tieuDe, "noiDung", noiDung));
    }

    /** BR-TB3: đẩy thông báo mới qua /user/queue/thong-bao sau khi transaction commit (không đẩy tin chưa lưu). */
    private void dayRealtime(String username, Map<String, String> noiDung) {
        Runnable day = () -> messaging.convertAndSendToUser(username, "/queue/thong-bao", noiDung);
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    day.run();
                }
            });
        } else {
            day.run();
        }
    }

    @Transactional
    public void danhDauDaDoc(Long id, Long userId) {
        ThongBao tb = thongBaoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        quyenSoHuuService.kiemTra(tb.getNguoiNhan(), userId);
        tb.setDaDoc(true);
    }

    @Transactional
    public void danhDauDaDocTatCa(Long userId) {
        thongBaoRepository.danhDauDaDocTatCa(userId);
    }

    /** Khách có tài khoản của chủ trọ, để chọn người nhận. */
    public List<KhachThue> dsKhachNhanDuoc(Long chuTroId) {
        return khachThueRepository.findByChuTroIdAndTaiKhoanIsNotNull(chuTroId);
    }

    /**
     * BR-TB1: chủ trọ gửi thông báo cho 1 khách của mình (khachThueId), hoặc mọi khách đang có hợp đồng
     * hiệu lực (khachThueId == null), lọc theo nhà trọ nếu có nhaTroId. Trả về số người nhận.
     */
    @Transactional
    public int guiTuChuTro(Long chuTroId, Long khachThueId, Long nhaTroId, String tieuDe, String noiDung) {
        if (tieuDe == null || tieuDe.isBlank() || noiDung == null || noiDung.isBlank()) {
            throw new IllegalStateException("Nhập tiêu đề và nội dung");
        }
        User chuTro = userRepository.getReferenceById(chuTroId);
        Map<Long, User> dsNhan = new LinkedHashMap<>();
        if (khachThueId != null) {
            KhachThue khach = khachThueRepository.findById(khachThueId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
            quyenSoHuuService.kiemTra(khach.getChuTro(), chuTroId);
            if (khach.getTaiKhoan() == null) {
                throw new IllegalStateException("Khách chưa có tài khoản, không nhận được thông báo");
            }
            dsNhan.put(khach.getTaiKhoan().getId(), khach.getTaiKhoan());
        } else {
            for (HopDong hd : hopDongRepository.findByPhongNhaTroChuTroIdAndTrangThai(chuTroId, TrangThaiHopDong.HIEU_LUC)) {
                User tk = hd.getKhachThue().getTaiKhoan();
                if (tk != null && (nhaTroId == null || nhaTroId.equals(hd.getPhong().getNhaTro().getId()))) {
                    dsNhan.putIfAbsent(tk.getId(), tk); // 1 khách nhiều hợp đồng chỉ nhận 1 lần
                }
            }
        }
        if (dsNhan.isEmpty()) {
            throw new IllegalStateException("Không có khách nào nhận được thông báo");
        }
        dsNhan.values().forEach(u -> gui(chuTro, u, tieuDe.trim(), noiDung.trim()));
        return dsNhan.size();
    }
}
