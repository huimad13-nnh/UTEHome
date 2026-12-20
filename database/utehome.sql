/* =========================================================
   UTEHome - Schema SQL Server
   Chạy trên SSMS / Azure Data Studio sau khi đã xóa DB cũ.
   Tài khoản mẫu: admin, chutro1, chutro2, khach1 – mật khẩu 123456
   ========================================================= */

IF DB_ID(N'utehome') IS NULL
    CREATE DATABASE utehome;
GO
USE utehome;
GO

/* ---------- 1. Tài khoản ---------- */
CREATE TABLE users (
    id              BIGINT IDENTITY(1,1) PRIMARY KEY,
    username        NVARCHAR(50)  NOT NULL,
    password        NVARCHAR(255) NOT NULL,             -- BCrypt
    ho_ten          NVARCHAR(255) NOT NULL,
    email           NVARCHAR(255) NULL,
    so_dien_thoai   NVARCHAR(15)  NULL,                 -- dùng cho nút Zalo / gọi
    vai_tro         NVARCHAR(20)  NOT NULL,
    enabled         BIT           NOT NULL CONSTRAINT df_users_enabled DEFAULT 1,
    CONSTRAINT uk_users_username UNIQUE (username),
    CONSTRAINT ck_users_vai_tro CHECK (vai_tro IN (N'ADMIN', N'CHU_TRO', N'KHACH_THUE'))
);

/* ---------- 2. Nhà trọ, phòng, ảnh ---------- */
CREATE TABLE nha_tro (
    id                BIGINT IDENTITY(1,1) PRIMARY KEY,
    ten               NVARCHAR(255)  NOT NULL,
    dia_chi           NVARCHAR(255)  NOT NULL,          -- số nhà, tên đường
    phuong_xa         NVARCHAR(100)  NOT NULL,          -- từ 1/7/2025: 2 cấp tỉnh - xã, không còn quận/huyện
    tinh_thanh        NVARCHAR(100)  NOT NULL,
    mo_ta             NVARCHAR(2000) NULL,
    quy_dinh          NVARCHAR(2000) NULL,
    ngay_chot_chi_so  INT            NOT NULL CONSTRAINT df_nha_tro_ngay_chot DEFAULT 5,
    chu_tro_id        BIGINT         NOT NULL,
    CONSTRAINT fk_nha_tro_chu_tro FOREIGN KEY (chu_tro_id) REFERENCES users(id),
    CONSTRAINT ck_nha_tro_ngay_chot CHECK (ngay_chot_chi_so BETWEEN 1 AND 28)
);

CREATE TABLE phong (
    id                BIGINT IDENTITY(1,1) PRIMARY KEY,
    so_phong          NVARCHAR(20)   NOT NULL,
    loai_phong        NVARCHAR(20)   NOT NULL,
    gia_thue          DECIMAL(15,2)  NOT NULL,          -- KTX: giá / giường
    dien_tich         FLOAT          NULL,
    so_nguoi_toi_da   INT            NOT NULL,          -- KTX: số giường
    quy_dinh          NVARCHAR(2000) NULL,
    thong_tin_khac    NVARCHAR(2000) NULL,
    trang_thai        NVARCHAR(20)   NOT NULL CONSTRAINT df_phong_trang_thai DEFAULT N'CON_TRONG',
    ngay_co_the_vao   DATE           NULL,               -- chủ trọ nhập tay
    nha_tro_id        BIGINT         NOT NULL,
    CONSTRAINT fk_phong_nha_tro FOREIGN KEY (nha_tro_id) REFERENCES nha_tro(id),
    CONSTRAINT uk_phong_so_phong UNIQUE (nha_tro_id, so_phong),                       -- BR-PH3
    CONSTRAINT ck_phong_loai CHECK (loai_phong IN (N'SLEEPBOX', N'KTX_NAM', N'KTX_NU', N'KTX_THUONG',
                                                   N'DUPLEX', N'CHDV', N'CHUNG_CU', N'TRO_THUONG')),
    CONSTRAINT ck_phong_trang_thai CHECK (trang_thai IN (N'CON_TRONG', N'DA_THUE', N'DANG_SUA')),
    CONSTRAINT ck_phong_gia CHECK (gia_thue > 0),
    CONSTRAINT ck_phong_dien_tich CHECK (dien_tich IS NULL OR dien_tich > 0),
    CONSTRAINT ck_phong_so_nguoi CHECK (so_nguoi_toi_da > 0)
);

-- BR-PH1 (tối đa 5 ảnh) kiểm tra trong PhongService
CREATE TABLE phong_anh (
    id         BIGINT IDENTITY(1,1) PRIMARY KEY,
    url        NVARCHAR(500) NOT NULL,
    public_id  NVARCHAR(255) NOT NULL,                  -- để xóa ảnh trên Cloudinary
    thu_tu     INT           NOT NULL CONSTRAINT df_phong_anh_thu_tu DEFAULT 0,
    phong_id   BIGINT        NOT NULL,
    CONSTRAINT fk_phong_anh_phong FOREIGN KEY (phong_id) REFERENCES phong(id) ON DELETE CASCADE
);

/* ---------- 3. Khách thuê ---------- */
CREATE TABLE khach_thue (
    id                     BIGINT IDENTITY(1,1) PRIMARY KEY,
    ho_ten                 NVARCHAR(255) NOT NULL,
    gioi_tinh              NVARCHAR(5)   NOT NULL,      -- BR-HD7: ràng buộc KTX nam/nữ
    cccd                   NVARCHAR(12)  NOT NULL,
    so_dien_thoai          NVARCHAR(15)  NULL,
    gmail                  NVARCHAR(255) NULL,
    mssv                   NVARCHAR(20)  NULL,
    thuong_tru             NVARCHAR(255) NULL,
    tam_tru                NVARCHAR(255) NULL,
    dien_uu_tien           NVARCHAR(255) NULL,          -- khách tự nhập
    trang_thai_uu_tien     NVARCHAR(20)  NOT NULL CONSTRAINT df_kt_uu_tien DEFAULT N'KHONG_CO',
    anh_minh_chung_url     NVARCHAR(500) NULL,
    anh_minh_chung_public_id NVARCHAR(255) NULL,        -- để xóa ảnh trên Cloudinary
    da_xac_nhan_thong_tin  BIT           NOT NULL CONSTRAINT df_kt_xac_nhan DEFAULT 0,
    user_id                BIGINT        NULL,
    chu_tro_id             BIGINT        NOT NULL,
    CONSTRAINT fk_kt_user    FOREIGN KEY (user_id)    REFERENCES users(id),
    CONSTRAINT fk_kt_chu_tro FOREIGN KEY (chu_tro_id) REFERENCES users(id),
    CONSTRAINT uk_kt_cccd UNIQUE (chu_tro_id, cccd),
    CONSTRAINT ck_kt_gioi_tinh CHECK (gioi_tinh IN (N'NAM', N'NU')),
    CONSTRAINT ck_kt_uu_tien CHECK (trang_thai_uu_tien IN (N'KHONG_CO', N'CHO_DUYET', N'DA_DUYET', N'TU_CHOI'))
);
-- 1 tài khoản chỉ gắn 1 hồ sơ (UNIQUE thường của SQL Server không cho nhiều NULL)
CREATE UNIQUE INDEX uk_kt_user ON khach_thue(user_id) WHERE user_id IS NOT NULL;

/* ---------- 4. Hợp đồng ---------- */
CREATE TABLE hop_dong (
    id                     BIGINT IDENTITY(1,1) PRIMARY KEY,
    ngay_bat_dau           DATE          NOT NULL,
    ngay_ket_thuc          DATE          NOT NULL,
    gia_thue               DECIMAL(15,2) NOT NULL,      -- BR-HD5: chốt lúc ký
    tien_coc               DECIMAL(15,2) NOT NULL,
    gia_dien               DECIMAL(15,2) NOT NULL,
    gia_nuoc               DECIMAL(15,2) NOT NULL,
    phi_dich_vu            DECIMAL(15,2) NOT NULL,
    chi_so_dien_dau        INT           NOT NULL,
    chi_so_nuoc_dau        INT           NOT NULL,
    anh_hop_dong_url       NVARCHAR(500) NULL,
    anh_hop_dong_public_id NVARCHAR(255) NULL,
    chu_tro_xac_nhan_luc   DATETIME2     NULL,
    khach_xac_nhan_luc     DATETIME2     NULL,
    trang_thai             NVARCHAR(20)  NOT NULL CONSTRAINT df_hd_trang_thai DEFAULT N'CHO_XAC_NHAN',
    phong_id               BIGINT        NOT NULL,
    khach_thue_id          BIGINT        NOT NULL,
    CONSTRAINT fk_hd_phong FOREIGN KEY (phong_id)      REFERENCES phong(id),
    CONSTRAINT fk_hd_khach FOREIGN KEY (khach_thue_id) REFERENCES khach_thue(id),
    CONSTRAINT ck_hd_trang_thai CHECK (trang_thai IN (N'CHO_XAC_NHAN', N'HIEU_LUC', N'DA_KET_THUC')),
    CONSTRAINT ck_hd_ngay CHECK (ngay_ket_thuc > ngay_bat_dau),
    CONSTRAINT ck_hd_tien CHECK (gia_thue > 0 AND tien_coc >= 0 AND gia_dien >= 0
                                 AND gia_nuoc >= 0 AND phi_dich_vu >= 0),
    CONSTRAINT ck_hd_chi_so CHECK (chi_so_dien_dau >= 0 AND chi_so_nuoc_dau >= 0),
    -- BR-HD2: HIEU_LUC phải có ảnh + 2 bên xác nhận
    CONSTRAINT ck_hd_hieu_luc CHECK (trang_thai = N'CHO_XAC_NHAN'
                                     OR (anh_hop_dong_url IS NOT NULL
                                         AND chu_tro_xac_nhan_luc IS NOT NULL
                                         AND khach_xac_nhan_luc IS NOT NULL))
);
-- BR-HD1 (1 hợp đồng / phòng, KTX tối đa so_nguoi_toi_da) và BR-HD7 (giới tính KTX)
-- kiểm tra trong HopDongService với PESSIMISTIC_WRITE trên phòng: SQL Server không ràng buộc chéo bảng được
CREATE INDEX ix_hop_dong_phong ON hop_dong(phong_id, trang_thai);

/* ---------- 5. Chỉ số điện nước (công tơ gắn với phòng) ---------- */
CREATE TABLE chi_so_dien_nuoc (
    id           BIGINT IDENTITY(1,1) PRIMARY KEY,
    thang        INT          NOT NULL,
    nam          INT          NOT NULL,
    dien_cu      INT          NOT NULL,
    dien_moi     INT          NOT NULL,
    nuoc_cu      INT          NOT NULL,
    nuoc_moi     INT          NOT NULL,
    nguoi_nhap   NVARCHAR(20) NOT NULL,
    trang_thai   NVARCHAR(20) NOT NULL CONSTRAINT df_cs_trang_thai DEFAULT N'CHO_DUYET',
    ngay_nhap    DATETIME2    NOT NULL CONSTRAINT df_cs_ngay_nhap DEFAULT SYSDATETIME(),
    nguoi_nhap_id BIGINT      NULL,
    phong_id     BIGINT       NOT NULL,
    CONSTRAINT fk_cs_phong FOREIGN KEY (phong_id) REFERENCES phong(id),
    CONSTRAINT fk_cs_nguoi_nhap FOREIGN KEY (nguoi_nhap_id) REFERENCES users(id),
    CONSTRAINT uk_cs_thang UNIQUE (phong_id, thang, nam),
    CONSTRAINT ck_cs_thang CHECK (thang BETWEEN 1 AND 12 AND nam >= 2000),
    CONSTRAINT ck_cs_gia_tri CHECK (dien_moi >= dien_cu AND nuoc_moi >= nuoc_cu AND dien_cu >= 0 AND nuoc_cu >= 0),  -- BR-CS2
    CONSTRAINT ck_cs_nguoi_nhap CHECK (nguoi_nhap IN (N'KHACH', N'CHU_TRO')),
    CONSTRAINT ck_cs_trang_thai CHECK (trang_thai IN (N'CHO_DUYET', N'DA_DUYET'))
);

/* ---------- 6. Hóa đơn ---------- */
CREATE TABLE hoa_don (
    id            BIGINT IDENTITY(1,1) PRIMARY KEY,
    thang         INT           NOT NULL,
    nam           INT           NOT NULL,
    tien_phong    DECIMAL(15,2) NOT NULL,
    tien_dien     DECIMAL(15,2) NOT NULL,
    tien_nuoc     DECIMAL(15,2) NOT NULL,
    so_nguoi_chia INT           NOT NULL CONSTRAINT df_hoa_don_so_nguoi DEFAULT 1,   -- KTX chia đều điện nước
    phi_dich_vu   DECIMAL(15,2) NOT NULL,
    phi_khac      DECIMAL(15,2) NOT NULL CONSTRAINT df_hoa_don_phi_khac DEFAULT 0,
    mo_ta_phi_khac NVARCHAR(500) NULL,
    loai_giam     NVARCHAR(20)  NULL,
    gia_tri_giam  DECIMAL(15,2) NULL,                   -- % hoặc số tiền chủ trọ nhập
    tien_giam     DECIMAL(15,2) NOT NULL CONSTRAINT df_hd_tien_giam DEFAULT 0,
    no_ky_truoc   DECIMAL(15,2) NOT NULL CONSTRAINT df_hd_no DEFAULT 0,
    tong_tien     DECIMAL(15,2) NOT NULL,
    da_tra        DECIMAL(15,2) NOT NULL CONSTRAINT df_hd_da_tra DEFAULT 0,
    trang_thai    NVARCHAR(25)  NOT NULL CONSTRAINT df_hoa_don_trang_thai DEFAULT N'CHUA_THANH_TOAN',
    ngay_lap      DATETIME2     NOT NULL CONSTRAINT df_hoa_don_ngay_lap DEFAULT SYSDATETIME(),
    hop_dong_id   BIGINT        NOT NULL,
    chi_so_id     BIGINT        NOT NULL,               -- KTX: nhiều hóa đơn dùng chung 1 chỉ số phòng
    CONSTRAINT fk_hoa_don_hop_dong FOREIGN KEY (hop_dong_id) REFERENCES hop_dong(id),
    CONSTRAINT fk_hoa_don_chi_so   FOREIGN KEY (chi_so_id)   REFERENCES chi_so_dien_nuoc(id),
    CONSTRAINT uk_hoa_don_thang  UNIQUE (hop_dong_id, thang, nam),                    -- BR-HĐ1
    CONSTRAINT ck_hoa_don_thang CHECK (thang BETWEEN 1 AND 12 AND nam >= 2000),
    CONSTRAINT ck_hoa_don_loai_giam CHECK (loai_giam IS NULL OR loai_giam IN (N'PHAN_TRAM', N'SO_TIEN')),
    CONSTRAINT ck_hoa_don_phan_tram CHECK (loai_giam <> N'PHAN_TRAM' OR gia_tri_giam BETWEEN 0 AND 100),
    -- BR-HĐ4: không giảm quá tạm tính
    CONSTRAINT ck_hoa_don_giam CHECK (tien_giam >= 0
                                      AND tien_giam <= tien_phong + tien_dien + tien_nuoc + phi_dich_vu + phi_khac),
    CONSTRAINT ck_hoa_don_phi CHECK (phi_khac >= 0 AND so_nguoi_chia > 0),
    -- BR-HĐ6
    CONSTRAINT ck_hoa_don_tong CHECK (tong_tien = tien_phong + tien_dien + tien_nuoc + phi_dich_vu
                                                  + phi_khac - tien_giam + no_ky_truoc),
    -- BR-HĐ7
    CONSTRAINT ck_hoa_don_da_tra CHECK (da_tra >= 0 AND da_tra <= tong_tien AND no_ky_truoc >= 0),
    CONSTRAINT ck_hoa_don_trang_thai CHECK (trang_thai IN (N'CHUA_THANH_TOAN', N'THANH_TOAN_MOT_PHAN',
                                                          N'DA_THANH_TOAN', N'DA_CHUYEN_NO'))
);

/* ---------- 7. Yêu cầu, thông báo ---------- */
CREATE TABLE yeu_cau (
    id             BIGINT IDENTITY(1,1) PRIMARY KEY,
    loai           NVARCHAR(20)   NOT NULL,
    noi_dung       NVARCHAR(2000) NOT NULL,
    trang_thai     NVARCHAR(20)   NOT NULL CONSTRAINT df_yc_trang_thai DEFAULT N'CHO_DUYET',
    phan_hoi       NVARCHAR(1000) NULL,
    thoi_gian      DATETIME2      NOT NULL CONSTRAINT df_yc_thoi_gian DEFAULT SYSDATETIME(),
    khach_thue_id  BIGINT         NOT NULL,
    CONSTRAINT fk_yc_khach FOREIGN KEY (khach_thue_id) REFERENCES khach_thue(id),
    CONSTRAINT ck_yc_loai CHECK (loai IN (N'SUA_THONG_TIN', N'SUA_CHUA', N'KHAC')),
    CONSTRAINT ck_yc_trang_thai CHECK (trang_thai IN (N'CHO_DUYET', N'DA_DUYET', N'TU_CHOI'))
);

CREATE TABLE thong_bao (
    id             BIGINT IDENTITY(1,1) PRIMARY KEY,
    tieu_de        NVARCHAR(255)  NOT NULL,
    noi_dung       NVARCHAR(2000) NOT NULL,
    da_doc         BIT            NOT NULL CONSTRAINT df_tb_da_doc DEFAULT 0,
    thoi_gian      DATETIME2      NOT NULL CONSTRAINT df_tb_thoi_gian DEFAULT SYSDATETIME(),
    nguoi_gui_id   BIGINT         NOT NULL,
    nguoi_nhan_id  BIGINT         NOT NULL,
    CONSTRAINT fk_tb_gui  FOREIGN KEY (nguoi_gui_id)  REFERENCES users(id),
    CONSTRAINT fk_tb_nhan FOREIGN KEY (nguoi_nhan_id) REFERENCES users(id)
);

/* ---------- 8. Chat khách vãng lai ↔ admin ---------- */
CREATE TABLE cuoc_tro_chuyen (
    id             BIGINT IDENTITY(1,1) PRIMARY KEY,
    guest_token    NVARCHAR(64)  NOT NULL,              -- lưu ở cookie trình duyệt khách
    ten_khach      NVARCHAR(100) NULL,
    so_dien_thoai  NVARCHAR(15)  NULL,
    bat_dau        DATETIME2     NOT NULL CONSTRAINT df_ctc_bat_dau DEFAULT SYSDATETIME(),
    CONSTRAINT uk_ctc_token UNIQUE (guest_token)
);

CREATE TABLE tin_nhan (
    id                  BIGINT IDENTITY(1,1) PRIMARY KEY,
    noi_dung            NVARCHAR(2000) NOT NULL,
    thoi_gian           DATETIME2      NOT NULL CONSTRAINT df_tn_thoi_gian DEFAULT SYSDATETIME(),
    tu_admin            BIT            NOT NULL,
    cuoc_tro_chuyen_id  BIGINT         NOT NULL,
    admin_id            BIGINT         NULL,            -- null nếu khách gửi
    CONSTRAINT fk_tn_ctc   FOREIGN KEY (cuoc_tro_chuyen_id) REFERENCES cuoc_tro_chuyen(id) ON DELETE CASCADE,
    CONSTRAINT fk_tn_admin FOREIGN KEY (admin_id) REFERENCES users(id),
    CONSTRAINT ck_tn_nguoi_gui CHECK ((tu_admin = 1 AND admin_id IS NOT NULL) OR (tu_admin = 0 AND admin_id IS NULL))
);

/* ---------- 9. Index cho truy vấn thường dùng ---------- */
CREATE INDEX ix_phong_trang_thai   ON phong(trang_thai);
CREATE INDEX ix_nha_tro_khu_vuc    ON nha_tro(tinh_thanh, phuong_xa);
CREATE INDEX ix_hop_dong_khach     ON hop_dong(khach_thue_id);
CREATE INDEX ix_hoa_don_trang_thai ON hoa_don(hop_dong_id, trang_thai);
CREATE INDEX ix_thong_bao_nhan     ON thong_bao(nguoi_nhan_id, da_doc);
CREATE INDEX ix_tin_nhan_ctc       ON tin_nhan(cuoc_tro_chuyen_id, thoi_gian);
GO

/* =========================================================
   DỮ LIỆU MẪU (máy dev). Mật khẩu tất cả: 123456
   ========================================================= */
DECLARE @pw NVARCHAR(255) = N'$2a$10$NmsXqLjA7v6ljffxY4fmC.iR8Ak0YJ6B/WxkjNdmnlefxZ2nAU3re';

INSERT INTO users (username, password, ho_ten, email, so_dien_thoai, vai_tro) VALUES
 (N'admin',   @pw, N'Quản trị viên', N'admin@utehome.vn',   N'0900000000', N'ADMIN'),
 (N'chutro1', @pw, N'Chủ trọ Một',   N'chutro1@utehome.vn', N'0901111111', N'CHU_TRO'),
 (N'chutro2', @pw, N'Chủ trọ Hai',   N'chutro2@utehome.vn', N'0902222222', N'CHU_TRO'),
 (N'khach1',  @pw, N'Nguyễn Văn An', N'an@student.hcmute.edu.vn', N'0903333333', N'KHACH_THUE');

DECLARE @ct1 BIGINT = (SELECT id FROM users WHERE username = N'chutro1');
DECLARE @ct2 BIGINT = (SELECT id FROM users WHERE username = N'chutro2');
DECLARE @k1  BIGINT = (SELECT id FROM users WHERE username = N'khach1');

INSERT INTO nha_tro (ten, dia_chi, phuong_xa, tinh_thanh, mo_ta, quy_dinh, ngay_chot_chi_so, chu_tro_id) VALUES
 (N'Nhà trọ Sư Phạm',    N'1 Võ Văn Ngân', N'Phường Thủ Đức',   N'TP. Hồ Chí Minh', N'Gần cổng trường HCMUTE', N'Giờ giấc tự do, không nuôi thú cưng', 5, @ct1),
 (N'Nhà trọ Linh Trung', N'5 Linh Trung',  N'Phường Linh Xuân', N'TP. Hồ Chí Minh', N'Gần chợ Thủ Đức',        N'Đóng cổng 23h',                      10, @ct2);

DECLARE @nt1 BIGINT = (SELECT id FROM nha_tro WHERE ten = N'Nhà trọ Sư Phạm');
DECLARE @nt2 BIGINT = (SELECT id FROM nha_tro WHERE ten = N'Nhà trọ Linh Trung');

INSERT INTO phong (so_phong, loai_phong, gia_thue, dien_tich, so_nguoi_toi_da, thong_tin_khac, trang_thai, ngay_co_the_vao, nha_tro_id) VALUES
 (N'101', N'TRO_THUONG', 2000000, 20, 2, N'Có máy lạnh',          N'CON_TRONG', NULL,               @nt1),
 (N'102', N'DUPLEX',     3500000, 30, 3, N'Có gác, ban công',     N'CON_TRONG', NULL,               @nt1),
 (N'103', N'SLEEPBOX',    900000,  4, 1, N'Giường tầng có rèm',   N'DANG_SUA',  NULL,               @nt1),
 (N'201', N'KTX_NAM',    1200000, 25, 6, N'Tủ đồ riêng',          N'CON_TRONG', NULL,               @nt2),
 (N'203', N'KTX_NU',     1200000, 25, 6, N'Tủ đồ riêng',          N'CON_TRONG', NULL,               @nt2),
 (N'202', N'CHDV',       4500000, 35, 2, N'Full nội thất',        N'CON_TRONG', DATEADD(DAY, 20, CAST(SYSDATETIME() AS DATE)), @nt2);

INSERT INTO khach_thue (ho_ten, gioi_tinh, cccd, so_dien_thoai, gmail, mssv, thuong_tru, tam_tru, user_id, chu_tro_id) VALUES
 (N'Nguyễn Văn An', N'NAM', N'079200000001', N'0903333333', N'an@student.hcmute.edu.vn', N'22110001',
  N'Bến Tre', N'1 Võ Văn Ngân, Thủ Đức', @k1, @ct1),
 (N'Trần Thị Bình', N'NU',  N'079200000002', N'0904444444', N'binh@gmail.com', N'22110002',
  N'Long An', NULL, NULL, @ct1),
 (N'Lê Văn Cường',  N'NAM', N'079200000003', N'0905555555', N'cuong@gmail.com', NULL,
  N'Đồng Nai', NULL, NULL, @ct2);
GO
