# UTEHome – Website quản lý chuỗi nhà trọ

Spring Boot 4.2 · Java 17 · Thymeleaf · Bootstrap 5 · Spring Data JPA · Spring Security + JWT · WebSocket STOMP · Cloudinary

## Chạy dự án

Đặt biến môi trường trước khi chạy: `DB`, `DB_PASSWORD`, `JWT_SECRET`, `CLOUDINARY_URL` (không ghi thẳng vào code).

```bash
mvn spring-boot:run   # chạy
mvn test              # test
mvn clean package     # đóng gói
```

## Phân công

### Mạnh – Frontend (Thymeleaf + Bootstrap)
| Việc | Ghi chú |
|------|---------|
| Thymeleaf + Bootstrap + Layout | `layouts/web`, `layouts/admin`, header/footer/sidebar dùng chung |
| Home | Trang chủ, danh sách và tìm kiếm phòng trống |
| Login / Register UI | Form đăng nhập, đăng ký, hiển thị lỗi |
| Tenant | Giao diện khách thuê: thông tin, hợp đồng, hóa đơn của mình |
| Admin Users | Giao diện quản lý tài khoản |
| Room UI | Danh sách, thêm/sửa phòng, xem chi tiết, hiển thị ảnh |
| Test giao diện | Kiểm tra hiển thị, form, responsive trên các trang |

### Huy – Backend
| Việc | Ghi chú |
|------|---------|
| Entity + Repository | `User`, `NhaTro`, `Phong`, `KhachThue`, `HopDong`, `HoaDon` |
| Service | `@Service` + `@RequiredArgsConstructor`, không dùng interface |
| Controller | Nối service với template Thymeleaf, đặt URL và biến model |
| Security + JWT | Đăng nhập, phân quyền theo vai trò; chủ trọ chỉ thao tác dữ liệu của mình, sai → 403 |
| Admin Building + Cloudinary | Quản lý nhà trọ, upload ảnh |
| Contract | Chỉ phòng **Còn trống** mới lập được; hợp đồng đổi trạng thái phòng |
| Invoice | Tổng = tiền phòng + điện×giá + nước×giá + phí dịch vụ; **1 hóa đơn / hợp đồng / tháng** |
| WebSocket Chat | STOMP, chat giữa chủ trọ và khách thuê |

### Phối hợp
- Huy làm **Entity** trước để Mạnh biết tên field khi viết template.
- Thống nhất trước cho mỗi trang: URL, tên biến model (`th:object`, `th:each`) và tên field của form.
- Trong lúc chờ backend, Mạnh dựng template với dữ liệu giả; Huy viết controller để nối vào.
- Huy viết test cho nghiệp vụ hợp đồng và hóa đơn.

## Quy trình Git
1. Không push thẳng lên `main`. Mỗi việc một nhánh: `feature/<ten-viec>` (ví dụ `feature/hoa-don`).
2. Trước khi bắt đầu: `git pull origin main`.
3. Xong việc: push nhánh, tạo Pull Request, người kia review rồi mới merge.
4. Sửa file dùng chung (entity, layout, `SecurityConfig`, `pom.xml`) thì báo trước cho người kia để tránh conflict.
