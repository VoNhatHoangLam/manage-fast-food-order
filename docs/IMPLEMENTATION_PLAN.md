# Kế hoạch triển khai Fast Food

Nguồn nghiệp vụ: [FASTFOOD_PROJECT_SPECIFICATION.md](FASTFOOD_PROJECT_SPECIFICATION.md). Quyết định đã chốt: Java 17, Tomcat 9, MariaDB trên XAMPP, MVC với JSP/Servlet và JDBC.

## Kiến trúc

Maven đóng gói một WAR. Tomcat 9 cung cấp Servlet 4.0 (`javax.servlet.*`) và JSP 2.3. WAR đóng gói JSTL 1.2 và MariaDB Connector/J. Servlet chuyển tiếp tới JSP trong `WEB-INF/views`; Service xử lý nghiệp vụ, quyền sở hữu và transaction; DAO dùng JDBC với `PreparedStatement`. Servlet Filter đảm nhiệm xác thực, phân quyền theo URL và CSRF từ phase xác thực. Giao diện tiếng Việt, tiền VND, với bố cục riêng cho khu bán hàng, Staff và Admin.

Schema tiến hóa theo phase. Các bảng nghiệp vụ dùng InnoDB và utf8mb4. Tiền dùng DECIMAL và BigDecimal. Giỏ hàng lưu trong HttpSession. Cấu hình kết nối lấy từ môi trường của Tomcat. Các DAO dùng chung một Connection khi tham gia cùng transaction. Xác thực và quyền sở hữu được kiểm tra tại backend. Các thao tác ghi dùng POST và token CSRF; JSP escape dữ liệu người dùng.

## Phase và tiêu chí nghiệm thu

Mỗi hàng nêu mục tiêu, phụ thuộc, công việc, ràng buộc, đầu ra và kiểm thử nghiệp vụ. Quy trình build và điều kiện dừng bên dưới áp dụng cho từng hàng.

| Phase | Chức năng | Cần | Công việc và bàn giao | Nghiệm thu |
|---:|---|---|---|---|
| 00 | Khởi tạo | — | Maven WAR, cấu hình MariaDB ngoài WAR, schema tạo DB, Servlet → Service → DAO, JSP kiểm tra kết nối, trang lỗi và README | Java 17 và Tomcat 9; WAR build/deploy được; JSP trả 200 khi DB sẵn sàng và 503 khi DB lỗi |
| 01 | Đăng ký Customer | 00 | users, form, validation, hash mật khẩu, ràng buộc username duy nhất | Tạo CUSTOMER; từ chối dữ liệu sai và username trùng; role do server gán |
| 02 | Đăng nhập, đăng xuất và phân quyền | 01 | HttpSession, xoay session ID, logout POST, Filter xác thực/role/CSRF, điều hướng mỗi role | Guest/role sai bị chặn; tài khoản khóa mất quyền ở request tiếp theo; logout hủy session |
| 03 | Quản lý danh mục | 02 | categories, seed sáu danh mục, Admin tìm kiếm, tạo, sửa, xóa | Chỉ Admin thao tác; quy tắc danh mục còn món được kiểm tra lại ở Phase 04 |
| 04 | Quản lý món | 03 | products, Admin CRUD, giá, trạng thái, xóa mềm, ảnh mặc định, upload ngoài WAR hoặc URL HTTP(S) | Chặn xóa danh mục đang có món; kiểm tra trạng thái và định dạng/kích thước ảnh |
| 05 | Xem và tìm món | 04 | Trang chủ, thực đơn, lọc danh mục, tìm theo tên, chi tiết, phân trang | Guest xem được; OUT_OF_STOCK có nhãn; món ngừng bán hoặc đã xóa bị ẩn cả khi mở URL chi tiết |
| 06 | Giỏ hàng | 02, 05 | Thêm/sửa/xóa dòng giỏ session, số lượng, ghi chú, tính tổng tại server | Chỉ Customer thao tác; khác ghi chú thành dòng riêng; chặn món không bán và số lượng sai |
| 07 | Xác nhận giá checkout | 06 | Rà soát giỏ, hiển thị giá cũ/mới, ghi nhận giá được chấp nhận | Giỏ rỗng hoặc món không bán bị chặn; giá đổi nữa phải xác nhận lại |
| 08 | Đặt đơn tiền mặt | 07 | orders, order_items, payments, order_status_history; snapshot món/danh mục/giá/liên hệ; mã đơn và trang xác nhận | Một checkout tạo ORDERED + UNPAID; gửi lặp trả cùng đơn; lỗi giữa transaction rollback và giữ giỏ |
| 09 | Thanh toán QR mô phỏng | 08 | Trang QR minh họa và POST xác nhận dùng chung nghiệp vụ checkout | Xác nhận tạo ORDERED + PAID cùng transaction; thoát trước xác nhận giữ giỏ; gửi lặp chỉ tạo một đơn |
| 10 | Lịch sử đơn cá nhân | 08 | Danh sách và chi tiết đơn Customer, snapshot và trạng thái thanh toán | Chỉ chủ đơn xem được; sửa món không làm đổi tên, giá và danh mục lịch sử |
| 11 | Customer hủy đơn | 09, 10 | Hủy theo quyền sở hữu, ghi lịch sử và hoàn tiền QR mô phỏng | Chỉ chủ đơn hủy ORDERED; QR chuyển REFUNDED, tiền mặt giữ UNPAID |
| 12 | Tra cứu đơn nội bộ | 08 | Hai bố cục Staff/Admin, danh sách, chi tiết, tìm mã, lọc và phân trang | Staff/Admin xem được mọi đơn; Customer bị chặn; xem đơn giữ nguyên trạng thái |
| 13 | Xử lý chế biến | 11, 12 | POST bắt đầu chế biến và đánh dấu sẵn sàng, dùng chung OrderService và ghi lịch sử | Chỉ ORDERED → PREPARING → READY; tranh chấp với hủy chỉ có một thao tác thành công |
| 14 | Thu tiền và bàn giao | 09, 13 | Bàn giao READY, thu tiền mặt và cập nhật hoàn thành trong cùng transaction; kiểm tra QR đã trả | Chỉ hoàn thành khi đủ tiền; ghi completed_at; submit lặp nhất quán |
| 15 | Staff/Admin hủy đơn | 11, 12 | Form nhập lý do, ghi người và thời điểm hủy, dùng chung hoàn tiền QR | Hủy được ORDERED/PREPARING/READY; chặn trạng thái kết thúc; hủy và hoàn tiền cùng transaction |
| 16 | Hồ sơ Customer | 02 | Xem/sửa họ tên và điện thoại | Chỉ sửa hồ sơ bản thân; chặn dữ liệu sai |
| 17 | Đổi mật khẩu cá nhân | 02 | Form mật khẩu hiện tại, mật khẩu mới và xác nhận; cập nhật hash | Từ chối mật khẩu hiện tại sai; đăng nhập được bằng mật khẩu mới |
| 18 | Admin quản lý Customer | 02, 10 | Danh sách, tìm kiếm, khóa/mở khóa, lịch sử mua hàng | Admin tra cứu đúng khách; khóa tác động lên phiên mở |
| 19 | Admin quản lý nhân viên | 02 | Tạo STAFF, xem, tìm, sửa và khóa/mở khóa | Chỉ Admin thao tác; role tạo mới do server gán |
| 20 | Admin reset mật khẩu nhân viên | 19 | Form reset, hash mới và xử lý phiên theo chính sách đã chốt | Mật khẩu cũ hết hiệu lực; kiểm tra đăng nhập lại và đổi mật khẩu theo chính sách |
| 21 | Admin đổi role | 19 | STAFF ↔ ADMIN, kiểm tra quyền phiên mở và bảo vệ Admin cuối | Chặn tự hạ quyền/tự khóa và tranh chấp làm mất Admin hoạt động cuối cùng |
| 22 | Dashboard và thống kê | 10, 14, 15, 18 | Bộ lọc ngày, KPI số khách/số đơn/trạng thái/món bán chạy/giá trị đơn trung bình, biểu đồ thời gian và danh mục | Doanh thu chỉ COMPLETED + PAID; danh mục lấy snapshot; kiểm tra ranh giới ngày và dữ liệu rỗng |
| 23 | Xuất CSV | 22 | Route Admin, cùng dữ liệu và bộ lọc báo cáo, UTF-8 | Khớp dữ liệu; escape dấu phẩy, ngoặc kép, xuống dòng; vô hiệu hóa công thức từ văn bản người dùng |
| 24 | Nghiệm thu hệ thống | 00–23 | Seed demo, README triển khai, checklist và kết quả kiểm thử | DB sạch chạy đủ hai luồng thanh toán, hủy, phân quyền, khóa tài khoản và báo cáo |

## Quy tắc triển khai liên phase

- Checkout kiểm tra lại tài khoản, giá và khả dụng trong transaction. Token duy nhất theo lần checkout và gắn với khách. Chỉ xóa phần giỏ đã đặt sau commit.
- Cập nhật đơn kiểm tra trạng thái hiện tại bằng khóa bản ghi hoặc cập nhật có điều kiện. Lưu thanh toán và lịch sử cùng transaction khi có thay đổi liên quan.
- Khi phase có logic nghiệp vụ, bổ sung JUnit 5 và test DAO trên MariaDB theo ca nghiệm thu. Chạy `mvn clean verify`, deploy WAR, kiểm tra JSP và các role liên quan trên Tomcat 9. Báo cáo ca đạt, lỗi hoặc chưa chạy, rồi **dừng chờ người dùng nghiệm thu**. Việc commit/push cần chỉ dẫn của người dùng.

## Các đề xuất cần chốt trước phase liên quan

- Phase 01–02: BCrypt, username cố định, quy tắc username/điện thoại/mật khẩu, tạo Admin đầu tiên bằng cấu hình cục bộ, session hết hạn sau 30 phút không hoạt động.
- Phase 03–06: chặn xóa danh mục còn món, xóa mềm món, một ảnh chính, gộp cùng món và ghi chú. Chốt giới hạn file, số lượng và độ dài ghi chú.
- Phase 08–15: tạo QR sau xác nhận, thu tiền mặt cùng bàn giao, lý do hủy của Customer tùy chọn, Staff tải lại danh sách thủ công.
- Phase 17–21: chốt tự sửa hồ sơ/đổi mật khẩu của Staff và Admin. Đề xuất reset bằng mật khẩu tạm và buộc đổi khi đăng nhập.
- Phase 22–23: doanh thu theo thời điểm hoàn thành, đếm đơn theo thời điểm tạo, múi giờ Asia/Ho_Chi_Minh và xuất theo bộ lọc hiện tại.
