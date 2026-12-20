package vn.edu.hcmute.utehome.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import com.cloudinary.Cloudinary;
import com.cloudinary.Uploader;

/** BR-ANH1, BR-ANH2 (không gọi Cloudinary thật). */
class CloudinaryServiceTest {
    Cloudinary cloudinary = mock(Cloudinary.class);
    Uploader uploader = mock(Uploader.class);
    CloudinaryService service = new CloudinaryService(cloudinary);

    @BeforeEach
    void setUp() throws Exception {
        when(cloudinary.uploader()).thenReturn(uploader);
        when(uploader.upload(any(), any())).thenReturn(Map.of("secure_url", "https://anh", "public_id", "pid"));
    }

    @AfterEach
    void dongTransaction() {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    static MockMultipartFile file(String loai, int soByte) {
        return new MockMultipartFile("anh", "a", loai, new byte[soByte]);
    }

    @ParameterizedTest
    @ValueSource(strings = {"image/jpeg", "image/png", "image/webp"})
    void upload_dungDinhDang_dung5MB_thanhCong(String loai) {
        assertThat(service.upload(file(loai, 5 * 1024 * 1024), "phong").publicId()).isEqualTo("pid");
    }

    @ParameterizedTest
    @ValueSource(strings = {"image/gif", "image/svg+xml", "application/pdf"})
    void upload_saiDinhDang_baoLoi(String loai) {
        assertThatThrownBy(() -> service.upload(file(loai, 10), "phong")).isInstanceOf(IllegalStateException.class);
        verifyNoInteractions(uploader);
    }

    @Test
    void upload_rongHoacQua5MB_baoLoi() {
        assertThatThrownBy(() -> service.upload(file("image/png", 0), "phong"))
                .isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> service.upload(file("image/png", 5 * 1024 * 1024 + 1), "phong"))
                .isInstanceOf(IllegalStateException.class).hasMessageContaining("5MB");
        verifyNoInteractions(uploader);
    }

    @Test
    void xoa_trongTransaction_choCommit() throws Exception {
        TransactionSynchronizationManager.initSynchronization();
        service.xoa("cu");
        verify(uploader, never()).destroy(any(), any());
        TransactionSynchronizationManager.getSynchronizations().forEach(TransactionSynchronization::afterCommit);
        verify(uploader).destroy(eq("cu"), any());
    }

    @Test
    void upload_rollback_xoaAnhVuaTai_commitThiGiu() throws Exception {
        TransactionSynchronizationManager.initSynchronization();
        service.upload(file("image/png", 10), "phong");
        TransactionSynchronization dongBo = TransactionSynchronizationManager.getSynchronizations().get(0);
        dongBo.afterCompletion(TransactionSynchronization.STATUS_COMMITTED);
        verify(uploader, never()).destroy(any(), any());
        dongBo.afterCompletion(TransactionSynchronization.STATUS_ROLLED_BACK);
        verify(uploader).destroy(eq("pid"), any());
    }
}
