package vn.edu.hcmute.utehome.services;

import java.io.IOException;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;

import lombok.RequiredArgsConstructor;

/** Upload / xóa ảnh trên Cloudinary. Cấu hình qua biến CLOUDINARY_URL. */
@Service
@RequiredArgsConstructor
public class CloudinaryService {
    private final Cloudinary cloudinary;

    public record KetQuaUpload(String url, String publicId) {
    }

    public KetQuaUpload upload(MultipartFile file, String thuMuc) {
        if (file == null || file.isEmpty()) {
            throw new IllegalStateException("Chưa chọn ảnh");
        }
        if (file.getContentType() == null || !file.getContentType().startsWith("image/")) {
            throw new IllegalStateException("Chỉ chấp nhận file ảnh");
        }
        try {
            Map<?, ?> kq = cloudinary.uploader().upload(file.getBytes(),
                    ObjectUtils.asMap("folder", "utehome/" + thuMuc, "resource_type", "image"));
            return new KetQuaUpload((String) kq.get("secure_url"), (String) kq.get("public_id"));
        } catch (IOException | RuntimeException e) {
            throw new IllegalStateException("Upload ảnh thất bại: " + e.getMessage());
        }
    }

    public void xoa(String publicId) {
        if (publicId == null) {
            return;
        }
        try {
            cloudinary.uploader().destroy(publicId, ObjectUtils.emptyMap());
        } catch (IOException | RuntimeException e) {
            // ảnh mồ côi trên Cloudinary không ảnh hưởng nghiệp vụ, bỏ qua
        }
    }
}
