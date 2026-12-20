package vn.edu.hcmute.utehome.services;

import java.io.IOException;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;

import lombok.RequiredArgsConstructor;

/** Upload / xóa ảnh trên Cloudinary. Cấu hình qua biến CLOUDINARY_URL. */
@Service
@RequiredArgsConstructor
public class CloudinaryService {
    static final long DUNG_LUONG_TOI_DA = 5 * 1024 * 1024;
    private static final Set<String> LOAI_HOP_LE = Set.of("image/jpeg", "image/png", "image/webp");
    private static final String[] DINH_DANG_HOP_LE = {"jpg", "png", "webp"};

    private final Cloudinary cloudinary;

    public record KetQuaUpload(String url, String publicId) {
    }

    /** BR-ANH1: chỉ jpg/png/webp ≤ 5MB. BR-ANH2: transaction đang mở mà rollback thì xóa ảnh vừa upload. */
    public KetQuaUpload upload(MultipartFile file, String thuMuc) {
        if (file == null || file.isEmpty()) {
            throw new IllegalStateException("Chưa chọn ảnh");
        }
        if (file.getContentType() == null || !LOAI_HOP_LE.contains(file.getContentType())) {
            throw new IllegalStateException("Chỉ chấp nhận ảnh JPG, PNG hoặc WEBP");
        }
        if (file.getSize() > DUNG_LUONG_TOI_DA) {
            throw new IllegalStateException("Mỗi ảnh tối đa 5MB");
        }
        KetQuaUpload ketQua;
        try {
            Map<?, ?> kq = cloudinary.uploader().upload(file.getBytes(),
                    ObjectUtils.asMap("folder", "utehome/" + thuMuc, "resource_type", "image",
                            // content type do trình duyệt khai, Cloudinary kiểm tra định dạng thật
                            "allowed_formats", DINH_DANG_HOP_LE));
            ketQua = new KetQuaUpload((String) kq.get("secure_url"), (String) kq.get("public_id"));
        } catch (IOException | RuntimeException e) {
            throw new IllegalStateException("Upload ảnh thất bại: " + e.getMessage());
        }
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCompletion(int status) {
                    if (status == STATUS_ROLLED_BACK) {
                        xoaNgay(ketQua.publicId());
                    }
                }
            });
        }
        return ketQua;
    }

    /** BR-ANH2: trong transaction thì chờ commit mới xóa, tránh DB rollback mà ảnh đã mất. */
    public void xoa(String publicId) {
        if (publicId == null) {
            return;
        }
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    xoaNgay(publicId);
                }
            });
        } else {
            xoaNgay(publicId);
        }
    }

    private void xoaNgay(String publicId) {
        try {
            cloudinary.uploader().destroy(publicId, ObjectUtils.emptyMap());
        } catch (IOException | RuntimeException e) {
            // ảnh mồ côi trên Cloudinary không ảnh hưởng nghiệp vụ, bỏ qua
        }
    }
}
