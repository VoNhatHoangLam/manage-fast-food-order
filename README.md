# Fast Food Ordering & Management System

Java 17, Tomcat 9 hoặc Tomcat 8.5.99 trong XAMPP, JSP/Servlet 3.1 và MariaDB. Xem [kế hoạch triển khai](docs/IMPLEMENTATION_PLAN.md).

## Triển khai trên Windows

1. Mở XAMPP Control Panel và Start module **MySQL** để chạy MariaDB. Import [database/schema.sql](database/schema.sql) rồi [database/seed.sql](database/seed.sql) bằng phpMyAdmin hoặc lệnh `SOURCE` trong MariaDB CLI. Hai tệp tạo schema, sáu danh mục và 12 món mẫu. Để có tài khoản demo, xem [nghiệm thu trên DB demo](docs/ACCEPTANCE.md).
2. Kiểm tra `java -version` và `mvn -v` đều dùng Java 17. Tại thư mục dự án, chạy `mvn clean verify`.
3. Trong PowerShell, thay đường dẫn Tomcat và thông tin tài khoản MariaDB cho phù hợp. Dùng tài khoản local có quyền kết nối vào database `fastfood`.

   ```powershell
   $tomcatDir = 'D:\apache-tomcat-9.0.x'
   $env:FASTFOOD_DB_URL = 'jdbc:mariadb://127.0.0.1:3306/fastfood?connectTimeout=3000&socketTimeout=5000'
   $env:FASTFOOD_DB_USER = 'fastfood_local'
   # Nhập mật khẩu khi được hỏi. Bỏ trống nếu tài khoản local dùng mật khẩu rỗng.
   $env:FASTFOOD_DB_PASSWORD = Read-Host 'MariaDB password' -MaskInput
   Copy-Item 'target\fastfood.war' (Join-Path $tomcatDir 'webapps\fastfood.war')
   & (Join-Path $tomcatDir 'bin\catalina.bat') run
   ```

   `Read-Host -MaskInput` cần PowerShell 7.2 trở lên. Trên Windows PowerShell 5.1 có thể nhập mật khẩu qua `(Get-Credential -UserName $env:FASTFOOD_DB_USER -Message 'MariaDB').GetNetworkCredential().Password`. Biến môi trường phải nằm trong tiến trình khởi chạy Tomcat.

   Với Tomcat tích hợp XAMPP, đặt `$tomcatDir = 'C:\xampp\tomcat'` (đổi theo nơi cài XAMPP). Đặt `JAVA_HOME` trỏ tới JDK 17 trước khi chạy `catalina.bat`. Nếu đã triển khai bản WAR cũ, dừng Tomcat trước khi chép đè `webapps\fastfood.war`. Chỉ chạy một Tomcat trên cổng 8080.

   Để khởi động bằng XAMPP Control Panel, đóng Control Panel đang mở. Sau khi đặt `JAVA_HOME` và các biến `FASTFOOD_DB_*` và chép WAR, chạy `& 'C:\xampp\xampp-control.exe'` từ cùng cửa sổ PowerShell rồi bấm **Start** ở dòng **Tomcat**. Nếu Tomcat chạy dưới dạng Windows Service, cấu hình Java và biến môi trường cho service rồi khởi động lại service.
4. Mở [http://localhost:8080/fastfood/](http://localhost:8080/fastfood/). Nếu MariaDB sẵn sàng và schema đã được nạp, trang chủ Giòn Lửa hiển thị danh mục và món công khai.

## Kiểm tra lỗi

- Nếu trang trả 503, kiểm tra module MariaDB trong XAMPP, port, tên database, tài khoản và quyền truy cập. Khởi động lại Tomcat nếu đã sửa biến môi trường.
- URL `/fastfood/khong-ton-tai` trả HTTP 404 và trang lỗi tiếng Việt.
- Có thể kiểm tra trạng thái và nội dung phản hồi bằng `curl.exe -i http://localhost:8080/fastfood/`.

## Nghiệm thu đăng ký và xác thực (Phase 01–02)

Import lại `database/schema.sql` để thêm bảng `users` vào database Phase 00. Build và deploy lại WAR theo hướng dẫn trên.

- Mở `/fastfood/register`, nhập username (3–32 chữ cái ASCII, chữ số hoặc dấu gạch dưới), họ tên, điện thoại (9–15 chữ số, có thể bắt đầu bằng `+`), mật khẩu và xác nhận. Mật khẩu cần ít nhất 8 ký tự và tối đa 72 byte UTF-8. Username không phân biệt hoa thường.
- Đăng nhập tại `/fastfood/login`. Customer về trang chủ, Staff về `/fastfood/staff`, Admin về `/fastfood/admin`. Các trang nội bộ hiện dùng để nghiệm thu xác thực và phân quyền.
- Kiểm tra Customer mở `/fastfood/staff` và Staff mở `/fastfood/admin` đều nhận 403. Guest mở khu vực cần đăng nhập được điều hướng tới form đăng nhập. Dùng nút **Đăng xuất** rồi mở lại một trang cần xác thực để kiểm tra phiên đã kết thúc.

Để tạo Admin đầu tiên trên DB local, đăng ký một tài khoản riêng bằng form rồi chạy lệnh dưới bằng tài khoản quản trị MariaDB. Thay `admin_local` bằng username thật của tài khoản vừa tạo.

```sql
UPDATE fastfood.users
SET role = 'ADMIN'
WHERE username = 'admin_local' AND role = 'CUSTOMER' AND account_status = 'ACTIVE';
```

Để nghiệm thu quyền Staff, làm tương tự với tài khoản thử riêng và đặt `role = 'STAFF'`. Để kiểm tra khóa tài khoản, đặt `account_status = 'LOCKED'` cho tài khoản thử đang đăng nhập rồi tải lại trang cần xác thực. Đặt lại `ACTIVE` để mở khóa.

`mvn clean verify` chạy kiểm thử Service. Để chạy thêm kiểm thử tích hợp DAO, trỏ các biến `FASTFOOD_DB_*` vào MariaDB **dành riêng cho kiểm thử** đã import schema và đặt `$env:FASTFOOD_TEST_DATABASE = 'true'` trước khi chạy lệnh Maven.

## Nghiệm thu danh mục và thực đơn (Phase 03–05)

1. Import lại schema và chạy tệp seed để thêm bảng cùng danh mục mẫu. Deploy WAR mới.
2. Đăng nhập Admin, mở `/fastfood/admin/categories` và `/fastfood/admin/products`. Thử thêm danh mục, tạo món, đổi giá và trạng thái. Có thể tải JPEG/PNG tối đa 5 MiB và 4.096 pixel mỗi chiều hoặc nhập URL HTTP(S). Món có ảnh mặc định khi bỏ trống.
3. Ảnh tải lên mặc định nằm tại `CATALINA_BASE/fastfood-uploads`. Có thể đặt `FASTFOOD_UPLOAD_DIR` thành thư mục có quyền ghi bên ngoài `webapps`. Dữ liệu ảnh được giữ khi triển khai lại WAR.
4. Mở `/fastfood/menu` khi chưa đăng nhập. Thử tìm theo tên, chọn danh mục và chuyển trang khi có hơn 12 kết quả. Món tạm hết vẫn hiển thị, kèm nhãn. Món ngừng kinh doanh hoặc đã xóa mềm trả 404 ở URL chi tiết và ảnh tải lên công khai.
5. Thử xóa danh mục vẫn có món tham chiếu. MariaDB chặn thao tác này cả khi món đã xóa mềm để bảo toàn quan hệ dữ liệu.

## Nghiệm thu đặt đơn và thanh toán mô phỏng (Phase 08–09)

1. Import lại `database/schema.sql` để thêm bảng đơn hàng, chi tiết, thanh toán và lịch sử trạng thái. Deploy WAR mới.
2. Đăng nhập Customer, thêm món vào giỏ và mở `/fastfood/checkout`. Nếu giá đã đổi, xác nhận giá mới trước khi chọn cách thanh toán.
3. Chọn **Đặt đơn · Trả tiền khi nhận** và kiểm tra mã đơn. Đơn ở trạng thái `ORDERED`, với thanh toán `CASH` và `UNPAID`.
4. Tạo giỏ mới và mở **Thanh toán QR mô phỏng**. Quay lại checkout trước khi xác nhận để kiểm tra giỏ vẫn còn. Sau khi xác nhận, đơn ở trạng thái `ORDERED`, với thanh toán `MOCK_QR` và `PAID`.

## Nghiệm thu lịch sử và hủy đơn (Phase 10–11)

1. Đăng nhập Customer và mở `/fastfood/orders`. Mở chi tiết một đơn rồi đổi tên, giá hoặc danh mục của món trong Admin. Khi tải lại chi tiết, thông tin món và giá lúc đặt vẫn giữ nguyên.
2. Đăng nhập một Customer khác và mở URL chi tiết của đơn vừa xem. Ứng dụng trả 404.
3. Hủy đơn tiền mặt và đơn QR khi còn ở trạng thái **Đã đặt**. Cả hai đơn chuyển **Đã hủy**. Tiền mặt vẫn **Chưa thanh toán** và QR chuyển **Đã hoàn tiền mô phỏng**.

## Nghiệm thu tra cứu và chế biến (Phase 12–13)

1. Đăng nhập Staff và mở `/fastfood/staff/orders`, sau đó đăng nhập Admin và mở `/fastfood/admin/orders`. Cả hai thấy đơn của các Customer khác nhau. Tìm bằng mã đơn đầy đủ, lọc trạng thái và chuyển trang khi có hơn 20 kết quả. Mở chi tiết và xác nhận trạng thái đơn giữ nguyên. Customer truy cập mỗi URL nội bộ sẽ nhận 403.
2. Trong chi tiết đơn **Đã đặt**, chọn **Bắt đầu chế biến**, rồi chọn **Đánh dấu sẵn sàng**. Kiểm tra `order_status_history` có hai lượt chuyển hợp lệ với người thao tác và trạng thái thanh toán vẫn giữ nguyên.
3. Mở cùng một đơn **Đã đặt** trong hai phiên Staff và Customer. Gửi thao tác bắt đầu chế biến và hủy gần như đồng thời. Chỉ một thao tác thành công.

## Nghiệm thu bàn giao và hủy đơn nội bộ (Phase 14–15)

1. Đưa một đơn tiền mặt và một đơn QR đã thanh toán đến trạng thái **Sẵn sàng nhận**. Với đơn tiền mặt, kiểm tra số tiền rồi chọn **Đã thu đủ … và bàn giao**. Với đơn QR, chọn **Xác nhận đã bàn giao**. Cả hai đơn chuyển **Đã hoàn thành**, có thời điểm hoàn thành và thanh toán **Đã thanh toán**. Gửi lại cùng yêu cầu bàn giao không tạo thêm bản ghi lịch sử.
2. Đăng nhập Staff hoặc Admin và hủy đơn ở từng trạng thái **Đã đặt**, **Đang chế biến** và **Sẵn sàng nhận**. Lý do chỉ gồm khoảng trắng hoặc dài quá 500 ký tự bị từ chối. Kiểm tra thời điểm hủy trên chi tiết và lý do, người thao tác trong `order_status_history`.
3. Đơn QR đã trả tiền chuyển **Đã hoàn tiền mô phỏng** khi bị hủy. Đơn tiền mặt chưa thu vẫn **Chưa thanh toán**. Thử gửi yêu cầu hủy cho đơn đã hoàn thành hoặc đã hủy và xác nhận thao tác bị từ chối.

## Nghiệm thu hồ sơ và quản lý tài khoản (Phase 16–21)

Chạy lại [database/schema.sql](database/schema.sql) trước khi triển khai WAR mới. Schema bổ sung phiên bản xác thực và trạng thái yêu cầu đổi mật khẩu cho các tài khoản hiện có. Phiên đăng nhập từ WAR cũ cần đăng nhập lại.

1. Mở **Hồ sơ** từ khu vực của Customer, Staff hoặc Admin, sửa họ tên và số điện thoại rồi tải lại. Hệ thống từ chối tên rỗng và điện thoại sai định dạng. Tên đăng nhập được giữ cố định.
2. Mở **Đổi mật khẩu**, thử mật khẩu hiện tại sai hoặc xác nhận sai. Sau khi đổi hợp lệ, đăng nhập lại bằng mật khẩu mới. Mật khẩu cũ và các phiên cũ hết hiệu lực.
3. Trong **Khách hàng**, tìm theo tên đăng nhập, họ tên hoặc điện thoại. Mở chi tiết để xem lịch sử mua hàng và thử khóa khách đang đăng nhập trong một trình duyệt khác. Phiên bị thu hồi và khách cần đăng nhập lại sau khi được mở khóa.
4. Trong **Nhân viên**, tạo tài khoản Staff và kiểm tra tìm kiếm, cập nhật thông tin, khóa và mở khóa. Khách và Staff nhận 403 khi truy cập các trang quản lý này.
5. Trong chi tiết nhân viên, nhập và xác nhận mật khẩu tạm. Mật khẩu cũ và các phiên cũ hết hiệu lực ngay ở yêu cầu tiếp theo. Sau khi đăng nhập bằng mật khẩu tạm, tài khoản chỉ có thể đổi mật khẩu hoặc đăng xuất. Sau khi đổi, đăng nhập lại bằng mật khẩu mới.
6. Mở phiên cho một Staff, rồi dùng Admin để nâng lên Admin và hạ lại xuống Staff. Quyền thay đổi từ yêu cầu tiếp theo trong cùng phiên. Dùng hai Admin thử khóa và hạ quyền lẫn nhau đồng thời. Chỉ một thao tác thành công, và Admin không thể tự khóa hay tự hạ quyền.

## Nghiệm thu dashboard và xuất CSV (Phase 22–23)

1. Đăng nhập Admin và mở `/fastfood/admin/dashboard` hoặc chọn **Báo cáo**. Mặc định hiển thị 30 ngày gần nhất, gồm hôm nay theo giờ Việt Nam. Số khách là tổng tài khoản Customer hiện có, kể cả tài khoản bị khóa.
2. Lọc một ngày có đơn tạo hôm trước rồi hoàn thành trong ngày. Doanh thu chỉ tính đơn `COMPLETED` và `PAID` theo ngày hoàn thành. Số đơn và số đơn theo trạng thái dựa trên ngày tạo, gồm cả đơn đã hủy. Chuyển nhóm ngày, tháng, năm để đối chiếu tổng doanh thu. Lọc khoảng rỗng để kiểm tra các số liệu về đơn và doanh thu bằng 0.
3. Đổi danh mục của một món đã bán và kiểm tra doanh thu vẫn nằm ở danh mục lúc đặt. Đối chiếu món bán chạy theo số phần và giá trị đơn trung bình theo các đơn đủ điều kiện ghi nhận doanh thu.
4. Chọn **Tải CSV** sau khi áp dụng bộ lọc. Đối chiếu khoảng ngày, cách nhóm và các dòng với dashboard. Kiểm tra tên tiếng Việt, dấu phẩy, dấu ngoặc kép và xuống dòng. Tên bắt đầu bằng ký tự công thức được xuất dưới dạng văn bản.
5. Thử mở `/fastfood/admin/reports` và `/fastfood/admin/reports/export` với Staff và Customer để kiểm tra HTTP 403. Khách chưa đăng nhập được chuyển đến trang đăng nhập.
