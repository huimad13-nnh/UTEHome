package vn.edu.hcmute.utehome.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.cloudinary.Cloudinary;

@Configuration
public class CloudinaryConfig {
    /** Đọc CLOUDINARY_URL (cloudinary://key:secret@cloud) từ .env / biến môi trường. */
    @Bean
    Cloudinary cloudinary(@Value("${CLOUDINARY_URL:}") String url) {
        return url.isBlank() ? new Cloudinary() : new Cloudinary(url);
    }
}
