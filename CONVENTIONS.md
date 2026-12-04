# Quy ước chung – UTEHome

Áp dụng cho cả Huy (Backend) và Mạnh (Frontend). Muốn đổi quy ước thì bàn với nhau trước, sửa file này rồi mới làm theo.

## 1. Đặt tên

| Thứ | Quy tắc | Ví dụ |
|-----|---------|-------|
| Package | chữ thường, gốc `vn.edu.hcmute.utehome` | `vn.edu.hcmute.utehome.services` |
| Class | PascalCase, tiếng Việt không dấu | `HopDong`, `HoaDonService`, `PhongController` |
| Field, method, biến | camelCase | `giaThue`, `lapHoaDon()` |
| Enum | HOA_GACH_DUOI | `CON_TRONG`, `DA_THUE` |
| Bảng / cột DB | để Hibernate tự sinh (snake_case) | `hop_dong_id` |
| URL | chữ thường, gạch ngang | `/chu-tro/hop-dong` |
| Template | chữ thường, gạch ngang, theo thư mục URL | `chu-tro/hop-dong/form.html` |
| Biến model danh sách | tiền tố `ds` | `dsPhong`, `dsHoaDon` |
| Biến model một đối tượng | tên entity viết thường chữ đầu | `phong`, `hopDong` |

## 2. Cấu trúc package

```
vn.edu.hcmute.utehome
├── config/        cấu hình (Security, WebSocket, Cloudinary)
├── entity/        entity + enum
├── repository/    interface JpaRepository
├── security/      JwtService, JwtFilter, UserDetailsService
├── services/      nghiệp vụ
└── controllers/   nhận request, trả template
```

Luồng gọi một chiều: **Controller → Service → Repository → Entity**. Controller không gọi thẳng Repository.

## 3. Backend

### Entity
- Dùng `@Getter @Setter @NoArgsConstructor`. **Không** dùng `@Data` (lặp vô hạn ở `toString`/`hashCode` khi có quan hệ).
- Tiền dùng `BigDecimal`, không dùng `double`/`float`.
- Enum lưu bằng `@Enumerated(EnumType.STRING)`.
- Quan hệ `@ManyToOne` đặt `fetch = FetchType.LAZY`.
- Ràng buộc dữ liệu đặt ngay trên field: `@NotBlank`, `@NotNull`, `@Positive`...

### Service
- `@Service` + `@RequiredArgsConstructor`, field `private final`. **Không** tạo interface.
- Hàm ghi nhiều bảng phải có `@Transactional`.
- Mọi thao tác trên dữ liệu của chủ trọ phải gọi `QuyenSoHuuService.kiemTra(...)` trước → sai chủ thì 403.
- Lỗi nghiệp vụ ném `IllegalStateException` kèm câu tiếng Việt hiển thị được cho người dùng.
- Không tìm thấy dữ liệu → `ResponseStatusException(HttpStatus.NOT_FOUND)`.

### Controller
- Lấy người dùng hiện tại bằng `@AuthenticationPrincipal`, **không** nhận id người dùng từ form hay URL.
- Form dùng `@Valid` + `BindingResult`; lỗi thì trả lại form.
- Sau POST thành công: `redirect:` + flash attribute `success` / `error`.
- Tiền tố URL theo vai trò: `/admin/**`, `/chu-tro/**`, `/khach-thue/**`. Trang công khai không có tiền tố.

### Nghiệp vụ bắt buộc
- Chỉ phòng `CON_TRONG` mới lập được hợp đồng; lập hợp đồng → `DA_THUE`, kết thúc → `CON_TRONG`.
- Tổng hóa đơn = tiền phòng + điện × giá điện + nước × giá nước + phí dịch vụ.
- 1 hóa đơn / hợp đồng / tháng (kiểm tra trong service **và** unique constraint ở entity).

## 4. Frontend

- Mọi trang kế thừa layout: `layout:decorate="~{layouts/web}"` hoặc `~{layouts/admin}`, nội dung đặt trong `layout:fragment="content"`.
- Phần lặp lại (navbar, footer, sidebar) để ở `templates/fragments/`.
- Form luôn dùng `th:action="@{...}"` và `th:object` / `th:field` (để có CSRF token và giữ dữ liệu khi lỗi). Không viết `action` thường.
- Form upload ảnh thêm `enctype="multipart/form-data"`.
- Hiển thị thông báo `success` / `error` ở cùng một vị trí trong layout.
- Ẩn/hiện theo vai trò bằng `sec:authorize` chỉ để giao diện gọn; quyền thật do backend kiểm tra.
- Dùng class Bootstrap 5 có sẵn trước, CSS riêng để ở `static/css/style.css`.
- Định dạng tiền: `${#numbers.formatDecimal(x, 0, 'POINT', 0, 'COMMA')} đ`.

## 5. Bảo mật

- Bí mật chỉ đọc từ biến môi trường: `DB`, `DB_USER`, `DB_PASSWORD`, `JWT_SECRET`, `CLOUDINARY_URL`. Không ghi vào code hay `application.properties`.
- Mật khẩu người dùng mã hóa bằng BCrypt.
- Giữ CSRF bật.
- Không cho đăng ký tài khoản vai trò ADMIN.

## 6. Git

- Không push thẳng lên `main`. Mỗi việc một nhánh `feature/<ten-viec>`, sửa lỗi `fix/<ten-loi>`.
- Commit message tiếng Việt, bắt đầu bằng động từ: `Thêm lập hóa đơn`, `Sửa lỗi tính tổng tiền`.
- Commit không chứa dấu vết công cụ AI (`Co-Authored-By`, `Generated with ...`).
- Trước khi tạo nhánh: `git pull origin main`. Trước khi commit: `git status` kiểm tra không có file bí mật.
- Merge qua Pull Request, người kia review.
- Sửa file dùng chung (entity, layout, `SecurityConfig`, `pom.xml`) thì báo trước.
- Trước khi tạo PR: `mvn test` phải chạy qua.
