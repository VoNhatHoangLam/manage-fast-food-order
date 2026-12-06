# Nghiệm thu hệ thống · Phase 24

## Chuẩn bị DB demo

1. Khởi động một MariaDB cục bộ dành riêng cho demo với database `fastfood` chưa tồn tại. Từ thư mục gốc repo, dùng phpMyAdmin hoặc MariaDB CLI để nạp lần lượt `database/schema.sql`, `database/seed.sql` và `database/demo.sql`. Chọn database `fastfood` khi nạp `demo.sql`.
2. Làm theo [hướng dẫn triển khai](../README.md#triển-khai-trên-windows). Chạy `mvn clean verify`, cấu hình Tomcat kết nối tới MariaDB demo rồi triển khai `target/fastfood.war`.
3. Mở `/fastfood/`. Seed tạo sáu danh mục, hai món đang bán, một món tạm hết và ba tài khoản. Số đơn ban đầu bằng 0. Mật khẩu chung là `FastfoodDemo24!`. Chỉ dùng các tài khoản này trong môi trường demo cục bộ.

| Tên đăng nhập | Vai trò |
|---|---|
| `demo_customer` | Customer |
| `demo_staff` | Staff |
| `demo_admin` | Admin |

Để chạy đầy đủ bộ test Maven, nạp `database/schema.sql` vào MariaDB riêng cho DAO. Nếu dùng chung máy chủ với DB demo, sửa tên database trong các lệnh `CREATE DATABASE` và `USE` trên một bản sao của tệp schema. Đặt `FASTFOOD_DB_*` trỏ vào DB DAO và đặt `$env:FASTFOOD_TEST_DATABASE = 'true'` trước khi chạy `mvn clean verify` trong PowerShell.

## Checklist

Giữ phiên Customer, Staff và Admin tách biệt. Dùng **Gà giòn demo** (45.000 ₫) cho bốn đơn dưới đây và chạy trong cùng ngày theo giờ Việt Nam để có số liệu đối chiếu cố định.

| Ca | Thao tác và kết quả mong đợi |
|---|---|
| Khởi tạo và thực đơn | Nạp seed demo hai lần. Kiểm tra mỗi vai trò có một tài khoản, hai món đang bán và một món tạm hết. Guest xem menu, URL không tồn tại trả 404. |
| Phân quyền và sở hữu | Guest mở báo cáo được chuyển đến đăng nhập. Customer mở trang Staff trả 403. Customer và Staff mở báo cáo hoặc quản lý tài khoản Admin trả 403. POST thêm giỏ thiếu CSRF trả 403. Customer khác mở chi tiết đơn trả 404. |
| Tiền mặt | Đặt hai phần, kiểm tra `ORDERED` và `UNPAID`. Staff xử lý chế biến, sẵn sàng và bàn giao sau khi thu tiền. Kiểm tra `COMPLETED` và `PAID`. |
| QR mô phỏng | Thêm một phần, mở QR rồi quay lại checkout. Giỏ vẫn còn. Xác nhận QR, kiểm tra `ORDERED` và `PAID`, sau đó chế biến và bàn giao để đạt `COMPLETED`. |
| Gửi lặp | Gửi lại POST đặt đơn cùng token cho mỗi cách thanh toán. Mã đơn giữ nguyên. Gửi lại POST bàn giao và đối chiếu số lượt chuyển trạng thái trong `order_status_history`. |
| Hủy đơn | Đặt thêm một đơn tiền mặt và một đơn QR, mỗi đơn một phần. Customer hủy đơn tiền mặt khi còn `ORDERED`, thanh toán giữ `UNPAID`. Staff bắt đầu chế biến đơn QR, thử lý do chỉ gồm khoảng trắng rồi hủy với lý do hợp lệ. QR sang `REFUNDED`. Hủy đơn đã hoàn thành trả 409. |
| Khóa tài khoản | Admin khóa Customer đang có phiên. Phiên đó mở lịch sử đơn bị chuyển đến đăng nhập, đăng nhập khi khóa trả 401. Mở khóa, kiểm tra phiên cũ vẫn phải đăng nhập lại và đăng nhập mới thành công. |
| Dashboard và CSV | Admin lọc ngày hiện tại theo nhóm ngày. Kết quả có 4 đơn, 2 hoàn thành, 2 đã hủy, 3 phần Gà giòn demo và 135.000 ₫ doanh thu. Tải CSV với cùng bộ lọc và đối chiếu dữ liệu, tên tiếng Việt. Lọc một ngày chưa có đơn và thử gửi ngày sai định dạng khi xuất CSV. |

## Kết quả ngày 06/12/2026

Môi trường Windows dùng Java 17.0.12, Tomcat 9.0.117 và MariaDB 10.11.16. Kiểm thử DAO và nghiệm thu HTTP chạy trên hai DB riêng, đều tạo từ schema trống.

| Kiểm tra | Kết quả |
|---|---|
| `mvn clean verify` với MariaDB | 26/26 test đạt, gồm 17 test DAO. WAR được tạo tại `target/fastfood.war`. |
| Khóa và hạ quyền Admin đồng thời | Lần chạy đầu gặp deadlock InnoDB. Sau khi chuyển giao dịch quản lý tài khoản sang `READ COMMITTED`, test đồng thời đạt trong bộ test đầy đủ và 8 lần chạy riêng liên tiếp. |
| Nạp seed và truy cập JSP | Nạp seed demo hai lần vẫn có 6 danh mục, 3 món, 3 tài khoản và 0 đơn trước khi bắt đầu. Trang chủ và menu trả 200, URL không tồn tại trả 404. Trang chủ trả 503 sau khi dừng MariaDB tạm. |
| Checkout, bàn giao và hủy | Cả hai cách thanh toán hoàn thành được. Gửi lặp giữ nguyên mã đơn và số lượt chuyển trạng thái. Đơn tiền mặt bị hủy giữ `UNPAID`, đơn QR bị hủy chuyển `REFUNDED`. |
| Phân quyền và khóa tài khoản | Guest được chuyển đến đăng nhập. Sai vai trò và thiếu CSRF trả 403. Customer khác mở đơn trả 404. Khóa thu hồi phiên đang mở, và sau khi mở khóa đăng nhập mới thành công. |
| Dashboard và CSV | Cùng bộ lọc ngày cho 4 đơn, 2 hoàn thành, 2 đã hủy và 135.000 ₫ doanh thu. CSV UTF-8 khớp dashboard và dữ liệu đơn. Khoảng ngày trống có 0 đơn, ngày sai khi xuất trả 400. |

Các ca trên chạy qua HTTP với phiên độc lập cho từng vai trò. Chưa kiểm tra bố cục giao diện trực quan trên trình duyệt.
