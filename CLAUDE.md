# UTEHome – Website quản lý chuỗi nhà trọ

## Stack
Spring Boot 4.2.0, Java 17, Thymeleaf + Layout Dialect, Bootstrap 5,
Spring Data JPA, Spring Security + JWT (jjwt 0.12), WebSocket STOMP, Cloudinary, Lombok.

## Quy ước
- Package gốc: vn.edu.hcmute.utehome
- Tầng: entity → repository → services → controllers → templates (Thymeleaf)
- Service dùng @Service + constructor injection (@RequiredArgsConstructor), không dùng interface
- View nằm ở src/main/resources/templates, layout: ~{layouts/web} hoặc ~{layouts/admin}
- Bí mật đọc từ biến môi trường: DB, DB_PASSWORD, JWT_SECRET, CLOUDINARY_URL. KHÔNG hard-code

## Nghiệp vụ bắt buộc
- Chỉ phòng Còn trống mới lập được hợp đồng; hợp đồng đổi trạng thái phòng
- Tổng hóa đơn = tiền phòng + điện×giá + nước×giá + phí dịch vụ; 1 hóa đơn/hợp đồng/tháng
- Chủ trọ chỉ thao tác dữ liệu của mình (sai → 403)

## Lệnh
- Chạy: mvn spring-boot:run
- Test: mvn test
- Đóng gói: mvn clean package

## Git
- Commit KHÔNG để lại dấu vết Claude: không thêm dòng "Co-Authored-By: Claude", không ghi "Generated with Claude Code" trong commit message hay PR
