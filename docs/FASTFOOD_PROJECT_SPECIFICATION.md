# ĐẶC TẢ DỰ ÁN WEBSITE BÁN FAST FOOD

**Tên dự án tạm thời:** Fast Food Ordering & Management System  
**Phiên bản đặc tả:** 1.0  
**Ngày tổng hợp:** 03/12/2026  
**Mục đích:** Tài liệu thống nhất yêu cầu giữa người dùng và AI Coding Agent trước khi xây dựng Implementation Plan.  
**Trạng thái:** Đã chốt phạm vi và các nghiệp vụ chính; thiết kế kỹ thuật chi tiết chưa được xác nhận toàn bộ.

---

## 1. Tổng quan dự án

### 1.1. Mục đích

Xây dựng website bán thức ăn nhanh để học lập trình web bằng Java Servlet, JSP và JDBC. Dự án cần có nghiệp vụ đầy đủ, code dễ đọc, dễ bảo trì, dễ kiểm thử, không sử dụng kiến trúc hoặc framework phức tạp không cần thiết.

### 1.2. Phạm vi kinh doanh

- Một cửa hàng Fast Food duy nhất, không quản lý nhiều chi nhánh.
- Khách hàng xem thực đơn, đặt món trực tuyến và đến cửa hàng nhận món.
- Cửa hàng xử lý đơn theo quy trình từ lúc khách đặt đến lúc nhận món.
- Nhân viên bán hàng xử lý đơn, không có phân hệ bếp hoặc giao hàng riêng.
- Admin quản lý thực đơn, đơn hàng, khách hàng, nhân viên, tài khoản, phân quyền và thống kê doanh thu.
- Thanh toán bằng tiền mặt tại cửa hàng hoặc QR mô phỏng; không có giao dịch tài chính thực tế.

### 1.3. Yêu cầu tổng quan đã chốt

| Thành phần | Yêu cầu |
|---|---|
| Frontend | JSP, HTML, CSS, JavaScript |
| Backend | Java Servlet + JSP |
| Cơ sở dữ liệu | MySQL hoặc MariaDB; lựa chọn cụ thể chưa chốt |
| Kiến trúc | Controller – Service – DAO (Repository/DAO) |
| Mô hình triển khai | Một ứng dụng web cho một cửa hàng |
| Ngôn ngữ giao diện | Tiếng Việt |
| Tiền tệ | VND |
| Phong cách | Lấy cảm hứng từ KFC, sử dụng thương hiệu giả lập do Agent đề xuất |
| Thiết bị | Ưu tiên máy tính; không bắt buộc responsive trên điện thoại |
| Giao diện nội bộ | Admin và Staff có giao diện hoàn toàn riêng biệt |
| Chất lượng code | Đầy đủ nghiệp vụ, rõ ràng, dễ bảo trì |
| Cách làm của Agent | Chia phase; dừng sau mỗi phase để người dùng kiểm tra và xác nhận |

## 2. Đối tượng sử dụng và phân quyền

### 2.1. Đối tượng sử dụng

- **Guest:** Người chưa đăng nhập; xem trang công khai, thực đơn, tìm kiếm, chi tiết món; đăng ký và đăng nhập. Không được thêm món vào giỏ hoặc đặt hàng.
- **Customer (`CUSTOMER`):** Khách có tài khoản; xem thực đơn, quản lý giỏ hàng, đặt hàng, thanh toán mô phỏng, xem lịch sử, hủy đơn theo điều kiện, chỉnh sửa thông tin cá nhân và đổi mật khẩu.
- **Staff (`STAFF`):** Nhân viên bán hàng; xem, tìm kiếm và xử lý đơn hàng, xác nhận nhận tiền mặt, bàn giao món và hủy đơn theo điều kiện. Không có quyền quản lý thực đơn, tạo đơn tại quầy, quản lý tài khoản hoặc xem doanh thu.
- **Admin (`ADMIN`):** Quản trị hệ thống; quản lý danh mục, món, đơn hàng, khách hàng, nhân viên, tài khoản, role, thống kê và xuất CSV.

Chỉ có ba role cố định trong hệ thống: `CUSTOMER`, `STAFF`, `ADMIN`. Guest không phải role lưu trong database.

### 2.2. Ma trận phân quyền

| Chức năng | Guest | Customer | Staff | Admin |
|---|:---:|:---:|:---:|:---:|
| Xem trang chủ, danh mục, thực đơn | Có | Có | Có* | Có* |
| Tìm kiếm, lọc và xem chi tiết món | Có | Có | Có* | Có* |
| Tự đăng ký tài khoản Customer | Có | — | — | — |
| Đăng nhập | Có | — | — | — |
| Đăng xuất | — | Có | Có | Có |
| Chỉnh sửa thông tin cá nhân, đổi mật khẩu | — | Có | Đề xuất | Đề xuất |
| Quản lý giỏ hàng | — | Có | — | — |
| Đặt món trực tuyến | — | Có | — | — |
| Thanh toán QR mô phỏng | — | Có | — | — |
| Xem lịch sử và chi tiết đơn của chính mình | — | Có | — | — |
| Hủy đơn của chính mình khi `ORDERED` | — | Có | — | — |
| Xem, tìm kiếm tất cả đơn hàng | — | — | Có | Có |
| Cập nhật trạng thái đơn | — | — | Có | Có |
| Hủy đơn chưa kết thúc, nhập lý do | — | — | Có | Có |
| Xác nhận thanh toán tiền mặt và nhận món | — | — | Có | Có |
| Quản lý danh mục và món ăn | — | — | — | Có |
| Quản lý khách hàng | — | — | — | Có |
| Quản lý nhân viên | — | — | — | Có |
| Quản lý tài khoản và role | — | — | — | Có |
| Dashboard, thống kê và xuất CSV | — | — | — | Có |

\* Các trang công khai có thể được xem bởi Staff/Admin theo phương án phân quyền đã đề xuất; điều này không cấp quyền mua hàng cho các role nội bộ.

Quyền phải được kiểm tra ở backend. Việc ẩn nút hoặc menu chỉ phục vụ trải nghiệm giao diện, không thay thế phân quyền.

## 3. Tài khoản, xác thực và quản lý người dùng

### 3.1. Đăng ký

Thông tin bắt buộc:

| Trường | Yêu cầu |
|---|---|
| Username | Bắt buộc, duy nhất |
| Mật khẩu | Bắt buộc, lưu dạng hash |
| Họ tên | Bắt buộc |
| Số điện thoại | Bắt buộc |

- Tài khoản tự đăng ký luôn có role `CUSTOMER`.
- Không cho phép người dùng chọn role khi đăng ký.
- Không yêu cầu email, OTP, xác thực email hay đăng nhập mạng xã hội.
- Kiểm tra dữ liệu ở server; báo lỗi nếu username đã tồn tại hoặc dữ liệu không hợp lệ.
- Đề xuất: nhập lại mật khẩu khi đăng ký; quy định độ dài, định dạng username, số điện thoại và mật khẩu sẽ chốt trong thiết kế kỹ thuật.

### 3.2. Đăng nhập, đăng xuất

- Đăng nhập bằng username và mật khẩu.
- Sử dụng session phía server để duy trì trạng thái đăng nhập.
- Tài khoản bị khóa không được đăng nhập hoặc tiếp tục sử dụng chức năng yêu cầu xác thực.
- Khi đăng xuất phải hủy thông tin xác thực trong session.
- Đề xuất: đăng nhập thành công điều hướng Customer về trang bán hàng, Staff về màn hình xử lý đơn, Admin về dashboard; hỗ trợ quay lại trang công khai hợp lệ nếu Guest được yêu cầu đăng nhập trước khi thêm giỏ.
- Đề xuất: xóa giỏ hàng khi logout; session hết hạn cũng làm mất giỏ hàng.

### 3.3. Tài khoản Customer

- Xem và chỉnh sửa thông tin cá nhân (họ tên, số điện thoại).
- Đổi mật khẩu.
- Đề xuất: username không sửa được; yêu cầu mật khẩu hiện tại khi đổi mật khẩu.
- Không triển khai quên mật khẩu qua email.

### 3.4. Admin quản lý Customer

- Xem danh sách và tìm kiếm tài khoản Customer.
- Khóa/mở khóa tài khoản.
- Xem lịch sử mua hàng của Customer.
- Không yêu cầu Admin tạo Customer, sửa thông tin cá nhân Customer hoặc xóa vĩnh viễn tài khoản.

### 3.5. Admin quản lý Staff và role

- Chỉ Admin được tạo tài khoản nhân viên.
- Xem, tìm kiếm và cập nhật thông tin nhân viên.
- Khóa/mở khóa tài khoản nhân viên.
- Đặt lại mật khẩu nhân viên.
- Thay đổi role trong giới hạn được thống nhất.
- Không có cơ chế tự đăng ký nhân viên hoặc role tùy chỉnh động.
- Đề xuất: chỉ cho phép đổi role giữa `STAFF` và `ADMIN`; không chuyển đổi với `CUSTOMER`. Không cho Admin tự khóa, tự hạ quyền hoặc làm mất Admin hoạt động cuối cùng. Cần chốt chính sách reset mật khẩu và quyền tự sửa hồ sơ của Staff/Admin.

### 3.6. Quy tắc định danh

| Mã | Quy tắc |
|---|---|
| ACC-01 | Username duy nhất, được bảo vệ cả bằng constraint database. |
| ACC-02 | Đăng ký chỉ tạo Customer; role phải do server quyết định. |
| ACC-03 | Staff chỉ được tạo bởi Admin. |
| ACC-04 | Tài khoản bị khóa không được thực hiện thao tác cần xác thực. |
| ACC-05 | Customer chỉ được đọc/sửa tài khoản và đơn hàng thuộc quyền của mình. |
| ACC-06 | Không lưu mật khẩu thuần văn bản hoặc trả hash mật khẩu ra view. |
| ACC-07 | Ba role cố định; không xây dựng hệ thống permission động. |

## 4. Danh mục và món ăn

### 4.1. Danh mục ban đầu

1. Gà rán
2. Burger
3. Cơm
4. Đồ ăn nhẹ
5. Tráng miệng
6. Nước uống

Admin có thể quản lý danh mục. Mỗi món chỉ thuộc một danh mục. Không có danh mục combo hoặc nghiệp vụ combo.

### 4.2. Thông tin món ăn

Thông tin tối thiểu dự kiến: mã/ID món, tên món, danh mục, mô tả, giá bán, hình ảnh và trạng thái kinh doanh. Có thêm thông tin phục vụ xóa mềm và thời gian tạo/cập nhật khi cần.

- Một món có một giá bán duy nhất; không có size, topping hay phụ phí tùy chọn.
- Customer được chọn số lượng và nhập ghi chú cho món.
- Admin được tạo, xem, sửa, quản lý trạng thái và xóa mềm món.
- Hình ảnh hỗ trợ cả upload file lên server và nhập URL.
- Đề xuất: mỗi món có một ảnh chính, có ảnh mặc định khi thiếu; chưa có yêu cầu gallery nhiều ảnh.

### 4.3. Trạng thái món

| Trạng thái | Ý nghĩa | Hiển thị công khai | Có thể đặt |
|---|---|---|:---:|
| `AVAILABLE` | Đang bán | Có | Có |
| `OUT_OF_STOCK` | Tạm hết hàng | Có, kèm thông báo hết hàng | Không |
| `DISCONTINUED` | Ngừng kinh doanh | Không | Không |
| Đã xóa mềm | Không còn trong danh sách món hoạt động | Không | Không |

Tên enum và quy tắc hiển thị là cách thể hiện đã được đề xuất cho ba trạng thái đã chốt. Xóa mềm là cơ chế lưu dữ liệu, không nhất thiết là một giá trị trong enum trạng thái. Admin chủ động cập nhật tình trạng món, không trừ kho định lượng và không có quản lý nguyên liệu.

### 4.4. Danh sách và tìm kiếm

- Guest/Customer xem danh sách món, lọc theo danh mục, tìm kiếm và xem chi tiết.
- Đề xuất: tìm theo tên, lọc theo khoảng giá nếu cần, phân trang từ backend và sắp xếp theo giá/tên; bộ lọc và cách sắp xếp cụ thể chưa chốt.
- Không trả về món đã xóa hoặc ngừng kinh doanh trên trang công khai.

### 4.5. Quy tắc dữ liệu món

| Mã | Quy tắc |
|---|---|
| PRD-01 | Mỗi món thuộc đúng một danh mục. |
| PRD-02 | Mỗi món có một giá bán, không có size/topping. |
| PRD-03 | Chỉ món đang bán và chưa xóa mới được đặt. |
| PRD-04 | Admin có thể nhập URL hoặc upload ảnh. |
| PRD-05 | Xóa mềm món đã xuất hiện trong đơn; bảo toàn lịch sử. Đề xuất dùng xóa mềm thống nhất cho tất cả món. |
| PRD-06 | Giá và tên món đã lưu trong đơn không thay đổi theo thực đơn hiện tại. |
| PRD-07 | Đề xuất không xóa danh mục còn chứa món; cần chốt cơ chế quản lý/xóa danh mục. |

## 5. Giỏ hàng

### 5.1. Chức năng

- Chỉ Customer đã đăng nhập được thêm món vào giỏ hàng.
- Giỏ hàng lưu trong `HttpSession`, không tạo bảng giỏ hàng trong database.
- Thêm món với số lượng và ghi chú tùy chọn.
- Xem danh sách món, đơn giá, số lượng, ghi chú, thành tiền và tổng tiền.
- Sửa số lượng, chỉnh sửa ghi chú và xóa món (đề xuất chi tiết thao tác để hoàn thiện chức năng giỏ hàng).
- Các món giống nhau nhưng khác ghi chú phải hiển thị thành các dòng riêng biệt.
- Đề xuất: nếu cùng món và cùng ghi chú thì gộp số lượng; nếu sửa ghi chú làm hai dòng trùng nhau thì gộp tương tự.

### 5.2. Cấu trúc dòng giỏ hàng (đề xuất)

- Định danh dòng giỏ hàng.
- ID món.
- Tên và hình ảnh để hiển thị, nếu cần.
- Giá đã hiển thị cho khách tại lần xác nhận gần nhất.
- Số lượng nguyên dương.
- Ghi chú cho món.

Không sử dụng size hoặc topping làm khóa phân biệt dòng giỏ hàng.

### 5.3. Giá và khả dụng

Giá mỗi dòng = đơn giá món × số lượng.

Tổng tiền = tổng thành tiền của tất cả các dòng.

Không tính phí giao hàng, VAT riêng, mã giảm giá hay phí tùy chỉnh. Không dùng số thực dấu phẩy động để tính tiền.

- Backend luôn kiểm tra giá và trạng thái món hiện tại trước khi tạo đơn.
- Nếu giá thay đổi trong khi món còn trong giỏ, thông báo giá cũ và giá mới, yêu cầu khách xác nhận lại giá trước khi đặt. Không tự ý dùng giá cũ hoặc giá mới mà bỏ qua xác nhận.
- Nếu giá tiếp tục thay đổi sau lần xác nhận, yêu cầu xác nhận lại; không tạo đơn với mức giá chưa được khách chấp nhận.
- Nếu món hết hàng, ngừng kinh doanh hoặc bị xóa, đề xuất chặn checkout và yêu cầu loại bỏ món không hợp lệ.
- Giỏ rỗng hoặc số lượng không hợp lệ thì không thể tạo đơn.
- Không tin tưởng giá, tổng tiền hoặc quyền do client gửi lên.
- Giỏ chỉ được làm trống sau khi tạo đơn thành công; nếu lỗi phải giữ lại để khách thử lại.

### 5.4. Vòng đời session (đề xuất)

Giỏ mất khi session hết hạn hoặc Customer đăng xuất. Không đồng bộ giỏ giữa nhiều thiết bị, không lưu lại giỏ lâu dài trong DB. Không để giỏ của tài khoản cũ chuyển sang tài khoản mới trong cùng trình duyệt.

## 6. Đơn hàng và nhận món tại cửa hàng

### 6.1. Luồng đặt hàng

1. Guest xem thực đơn; phải đăng nhập Customer trước khi thêm món.
2. Customer chọn món, số lượng, ghi chú rồi thêm vào giỏ.
3. Customer mở giỏ và tiến hành checkout.
4. Hệ thống kiểm tra tài khoản, giỏ, giá và tình trạng món.
5. Nếu có thay đổi giá, khách xác nhận lại trước khi tiếp tục.
6. Customer chọn tiền mặt tại cửa hàng hoặc QR mô phỏng.
7. Hệ thống tạo đơn và dữ liệu thanh toán, lưu thông tin chi tiết tại thời điểm mua.
8. Đơn mới có trạng thái `ORDERED`; trả mã đơn duy nhất cho khách.
9. Nhân viên xử lý đơn, bắt đầu chế biến, đánh dấu món sẵn sàng.
10. Customer đến cửa hàng, cung cấp mã đơn hàng, thanh toán tiền mặt nếu cần và nhận món.
11. Staff/Admin xác nhận hoàn thành; doanh thu được ghi nhận nếu đơn đã thanh toán.

Không có địa chỉ giao hàng, phí giao hàng, shipper hoặc lựa chọn thời gian lấy món. Cửa hàng xử lý theo khả năng phục vụ để khách nhận món sớm nhất có thể.

### 6.2. Trạng thái đơn hàng — ĐÃ CHỐT

| Giá trị | Tên hiển thị tiếng Việt | Ý nghĩa |
|---|---|---|
| `ORDERED` | Đã đặt hàng | Đơn đã được tạo, cửa hàng chưa bắt đầu chế biến. |
| `PREPARING` | Đang chế biến | Nhân viên đã bắt đầu chế biến món. |
| `READY` | Chờ nhận món | Món đã sẵn sàng, chờ khách đến nhận. |
| `COMPLETED` | Đã hoàn thành | Khách đã nhận món và thanh toán đầy đủ. |
| `CANCELLED` | Đã hủy | Đơn đã bị hủy hợp lệ, không tiếp tục xử lý. |

Đơn ở `ORDERED` cho đến khi bắt đầu chế biến, kể cả nhân viên đã xem hoặc biết về đơn. Không phân biệt đơn chưa xem với đơn đã tiếp nhận nhưng chưa chế biến. Không có bước xác nhận trung gian, không yêu cầu trường `acknowledged_at`.

```mermaid
flowchart TD
    A[ORDERED - Đã đặt hàng] -->|Staff/Admin bắt đầu chế biến| B[PREPARING - Đang chế biến]
    B -->|Staff/Admin chuẩn bị xong| C[READY - Chờ nhận món]
    C -->|Staff/Admin giao món và đã thanh toán| D[COMPLETED - Đã hoàn thành]
    A -->|Customer sở hữu đơn hoặc Staff/Admin hủy| E[CANCELLED - Đã hủy]
    B -->|Staff/Admin hủy| E
    C -->|Staff/Admin hủy| E
```

Enum Java:

```java
public enum OrderStatus {
    ORDERED,
    PREPARING,
    READY,
    COMPLETED,
    CANCELLED
}
```

### 6.3. Bảng chuyển trạng thái

| Trạng thái hiện tại | Trạng thái tiếp theo | Người thực hiện | Điều kiện |
|---|---|---|---|
| `ORDERED` | `PREPARING` | Staff/Admin | Bắt đầu chế biến |
| `ORDERED` | `CANCELLED` | Customer | Là chủ sở hữu đơn |
| `ORDERED` | `CANCELLED` | Staff/Admin | Nhập lý do hủy |
| `PREPARING` | `READY` | Staff/Admin | Chế biến xong |
| `PREPARING` | `CANCELLED` | Staff/Admin | Nhập lý do hủy |
| `READY` | `COMPLETED` | Staff/Admin | Khách nhận món và đơn đã thanh toán |
| `READY` | `CANCELLED` | Staff/Admin | Nhập lý do hủy, ví dụ khách không đến nhận |
| `COMPLETED` | — | Không ai | Trạng thái kết thúc |
| `CANCELLED` | — | Không ai | Trạng thái kết thúc |

Không chuyển ngược, không bỏ qua trạng thái và không khôi phục đơn đã hủy. Chỉ hành động chuyển trạng thái hợp lệ mới được ghi nhận.

### 6.4. Quyền hủy đơn — ĐÃ CHỐT

**Customer chỉ được hủy đơn của chính mình khi đơn đang `ORDERED`.**

| Trạng thái | Customer sở hữu đơn | Staff/Admin |
|---|:---:|:---:|
| `ORDERED` | Có | Có |
| `PREPARING` | Không | Có |
| `READY` | Không | Có |
| `COMPLETED` | Không | Không |
| `CANCELLED` | Không | Không |

- Nút hủy của Customer chỉ hiển thị với đơn `ORDERED`.
- Backend bắt buộc kiểm tra lại quyền sở hữu và trạng thái hiện tại.
- Staff/Admin phải nhập lý do khi hủy.
- Nếu đơn QR đã thanh toán thì tự động chuyển thành `REFUNDED` (hoàn tiền mô phỏng). Nếu chưa thanh toán thì giữ `UNPAID`.
- Lưu người thực hiện và thời gian hủy; lý do hủy của Customer có bắt buộc hay không chưa chốt (đề xuất không bắt buộc).
- Khi khách không đến nhận, Staff/Admin hủy thủ công và ghi lý do; không có yêu cầu tự động hủy theo thời gian.

### 6.5. Lịch sử đơn hàng

Customer xem danh sách và chi tiết các đơn của chính mình, bao gồm mã đơn, thời điểm đặt, món, số lượng, ghi chú, đơn giá khi đặt, tổng tiền, trạng thái đơn, phương thức/trạng thái thanh toán. Trạng thái cập nhật khi xem lại lịch sử; không yêu cầu thông báo thời gian thực cho Customer.

Staff/Admin xem danh sách tất cả đơn, tìm kiếm bằng mã đơn, lọc theo trạng thái, mở chi tiết và thực hiện thao tác được phép.

### 6.6. Bảo toàn dữ liệu lịch sử

Lưu snapshot cần thiết ở thời điểm đặt hàng: tên món, đơn giá, số lượng, ghi chú, thành tiền và thông tin danh mục tại thời điểm bán. Đề xuất lưu tên và số điện thoại người đặt tại thời điểm mua để phục vụ nhận món và tránh phụ thuộc vào hồ sơ hiện tại.

- Thay đổi tên, giá, danh mục hoặc xóa mềm món không làm thay đổi đơn đã tạo.
- Không sửa nội dung đơn sau khi đặt; chỉ cập nhật trạng thái và dữ liệu thanh toán theo nghiệp vụ.
- Mã đơn phải duy nhất; định dạng cụ thể chưa chốt (ví dụ `FF000125`).
- Đề xuất lưu lịch sử chuyển trạng thái với trạng thái trước/sau, thời gian, người thao tác và lý do nếu có.

### 6.7. Tính nhất quán và xử lý đồng thời

- Tạo đơn, chi tiết đơn và thông tin thanh toán phải được thực hiện nguyên tử trong một database transaction.
- Không tạo nhiều đơn vì nhấn nút đặt hàng nhiều lần (đề xuất dùng checkout token/idempotency key duy nhất).
- Khi Customer hủy đồng thời với Staff bắt đầu chế biến, chỉ một thao tác được thành công.
- Sử dụng cập nhật có điều kiện hoặc khóa dòng trong transaction; kiểm tra số dòng cập nhật.
- Thay đổi trạng thái, lịch sử và hoàn tiền mô phỏng (nếu có) cùng một transaction.

Ví dụ minh họa cập nhật trạng thái có điều kiện (không phải schema SQL cuối cùng):

```sql
UPDATE orders
SET status = 'PREPARING'
WHERE id = ? AND status = 'ORDERED';
```

Nếu không cập nhật được dòng nào, trả thông báo đơn đã thay đổi hoặc thao tác không còn hợp lệ; không ghi lịch sử thành công sai lệch.

## 7. Thanh toán

### 7.1. Phương thức

| Giá trị đề xuất | Tên hiển thị | Ý nghĩa |
|---|---|---|
| `CASH` | Tiền mặt tại cửa hàng | Customer trả tiền khi đến nhận món. |
| `MOCK_QR` | Thanh toán QR mô phỏng | Customer xác nhận trên màn hình mô phỏng, không chuyển tiền thật. |

Không triển khai VNPay, MoMo, ngân hàng, thẻ tín dụng, webhook thanh toán thật hoặc nhập thông tin tài chính thật.

### 7.2. Trạng thái thanh toán

| Giá trị | Ý nghĩa |
|---|---|
| `UNPAID` | Chưa thanh toán |
| `PAID` | Đã thanh toán |
| `REFUNDED` | Đã hoàn tiền mô phỏng |

Trạng thái thanh toán độc lập với trạng thái đơn. Ví dụ: một đơn `PREPARING` có thể là `UNPAID` (tiền mặt) hoặc `PAID` (QR).

### 7.3. Tiền mặt

- Khi tạo đơn: `ORDERED` + `UNPAID`.
- Nhân viên xử lý đơn bình thường cho đến `READY`.
- Khách đến nhận, nhân viên nhận tiền và xác nhận thanh toán.
- Chỉ chuyển sang `COMPLETED` nếu đã thanh toán đầy đủ.
- Đề xuất: gộp thao tác xác nhận nhận tiền và hoàn thành đơn vào cùng transaction, tránh đơn tiền mặt đã thu tiền nhưng sau đó lại bị hủy. Không xây dựng hoàn tiền mặt ngoài quy trình này.

### 7.4. QR mô phỏng

- Hiển thị thông tin số tiền và mã QR minh họa với nhãn rõ ràng: không thực hiện giao dịch thật.
- Khi khách nhấn xác nhận thanh toán hợp lệ, thanh toán luôn thành công; không mô phỏng thất bại của cổng thanh toán.
- Đề xuất: tạo đơn `ORDERED` và payment `PAID` cùng transaction sau khi khách xác nhận QR; nếu thoát màn hình trước khi xác nhận thì chưa tạo đơn, giữ giỏ hàng. Thời điểm tạo đơn chính xác cần chốt trước khi triển khai checkout.
- Khi đơn đã thanh toán QR bị hủy hợp lệ, tự động cập nhật `REFUNDED`, không chuyển tiền thật.
- Không cho client tự khai báo `PAID` hay `REFUNDED`; server quyết định dựa vào thao tác hợp lệ.

### 7.5. Tổ hợp trạng thái hợp lệ theo luồng đề xuất

| Order status | CASH | MOCK_QR |
|---|---|---|
| `ORDERED` / `PREPARING` / `READY` | `UNPAID` | `PAID` |
| `COMPLETED` | `PAID` | `PAID` |
| `CANCELLED` | `UNPAID` | `REFUNDED` |

Bảng này giả định chọn phương án tạo đơn QR sau xác nhận và hoàn thành đơn tiền mặt trong cùng transaction thu tiền. Không dùng bảng để áp đặt phương án chưa được xác nhận.

## 8. Phân hệ Staff

Giao diện dành riêng cho nhân viên bán hàng, ưu tiên thao tác nhanh, rõ trạng thái. Không dùng chung layout quản trị Admin.

Chức năng:

- Đăng nhập/đăng xuất.
- Xem danh sách đơn hàng, tìm theo mã đơn, lọc theo trạng thái.
- Xem thông tin món, số lượng, ghi chú, tổng tiền, phương thức và trạng thái thanh toán.
- Bắt đầu chế biến (`ORDERED` → `PREPARING`).
- Đánh dấu chuẩn bị xong (`PREPARING` → `READY`).
- Xác nhận khách nhận món, xác nhận thanh toán tiền mặt khi cần (`READY` → `COMPLETED`).
- Hủy đơn chưa kết thúc với lý do bắt buộc.
- Không quản lý danh mục, món, tài khoản, doanh thu; không tạo đơn tại quầy.

Đề xuất UI: bảng đơn hàng có tab lọc trạng thái, tìm kiếm mã đơn, thao tác từ danh sách hoặc chi tiết. Cách cập nhật đơn mới (reload thủ công hoặc polling) chưa chốt. Việc cho Staff tự sửa hồ sơ/đổi mật khẩu chưa chốt.

## 9. Phân hệ Admin

Admin có giao diện riêng, đề xuất sidebar và dashboard quản trị.

| Module | Chức năng |
|---|---|
| Dashboard | Thống kê tổng quan và biểu đồ |
| Danh mục | Xem, tìm kiếm, tạo, sửa, quản lý/xóa theo quy tắc tham chiếu |
| Món ăn | Xem, tìm kiếm, lọc, tạo, sửa, quản lý giá, ảnh, trạng thái, xóa mềm |
| Đơn hàng | Xem, tìm kiếm, lọc, chi tiết, cập nhật trạng thái, thu tiền, hủy hợp lệ |
| Khách hàng | Xem/tìm kiếm, khóa/mở khóa, xem lịch sử mua hàng |
| Nhân viên | Tạo, xem, tìm kiếm, cập nhật, khóa/mở khóa, reset mật khẩu, đổi role theo chính sách |
| Tài khoản và phân quyền | Quản lý ba role cố định, không tạo permission động |
| Thống kê | Lọc dữ liệu, xem chỉ số, biểu đồ, xuất CSV |

Không cung cấp màn hình size, topping, combo, kho nguyên liệu hoặc chi nhánh.

## 10. Thống kê và báo cáo

### 10.1. Các chỉ số đã chốt

| Chỉ số | Định nghĩa/cách tính đề xuất |
|---|---|
| Tổng doanh thu | Tổng giá trị đơn `COMPLETED` và `PAID`. Đây là điều kiện ghi nhận đã chốt. |
| Tổng số đơn | Đếm tất cả đơn được tạo trong khoảng thời gian, bao gồm đơn hủy. |
| Số đơn theo trạng thái | Đếm đơn theo trạng thái hiện tại, trong phạm vi bộ lọc. |
| Món bán chạy nhất | Tổng số lượng món trong đơn hoàn thành và đã thanh toán. |
| Doanh thu theo ngày/tháng/năm | Nhóm các đơn đủ điều kiện ghi nhận doanh thu theo thời gian. |
| Số lượng khách hàng | Đếm tài khoản có role Customer; cần chốt có thêm chỉ số khách mới/đang hoạt động không. |
| Giá trị đơn trung bình | Tổng doanh thu / số đơn hoàn thành và đã thanh toán; nếu mẫu số bằng 0 thì hiển thị 0 hoặc không có dữ liệu. |
| Doanh thu theo danh mục | Tổng thành tiền món theo danh mục tại thời điểm bán, chỉ tính đơn đủ điều kiện. |

Đơn QR đã thanh toán nhưng chưa hoàn thành không được tính vào doanh thu. Đơn hủy và đơn hoàn tiền mô phỏng không tính doanh thu.

### 10.2. Thời gian thống kê và bộ lọc

Đề xuất sử dụng thời điểm hoàn thành đơn để tính doanh thu; tổng số đơn và số đơn theo trạng thái sử dụng thời điểm tạo. Cần ghi rõ trên giao diện để tránh nhầm lẫn. Đề xuất thống nhất múi giờ `Asia/Ho_Chi_Minh`, định dạng ngày và tiền VND phù hợp giao diện tiếng Việt. Thời điểm ghi nhận doanh thu (tạo hay hoàn thành) chưa được người dùng chốt riêng.

### 10.3. Xuất CSV

- Admin được xuất báo cáo dưới dạng CSV.
- Không yêu cầu xuất Excel/PDF.
- Đề xuất CSV phản ánh bộ lọc hiện tại, tiêu đề cột rõ ràng, UTF-8 hỗ trợ tiếng Việt; cân nhắc BOM để mở bằng Excel, escape đúng dấu phẩy/ngoặc kép/dòng mới và ngăn CSV formula injection ở cột chứa dữ liệu người dùng.
- Chưa chốt xuất riêng từng loại báo cáo hay một báo cáo tổng hợp; cần thiết kế trước phase báo cáo.

## 11. Kiến trúc và nguyên tắc kỹ thuật

### 11.1. Kiến trúc đã chốt

Controller – Service – DAO, sử dụng Java Servlet, JSP, HTML, CSS, JavaScript và cơ sở dữ liệu quan hệ MySQL/MariaDB.

Đề xuất triển khai dạng layered monolith kết hợp MVC, một Maven project đóng gói WAR, chạy trên Tomcat. Không chia thành frontend SPA và REST backend độc lập; không sử dụng Spring Boot, Hibernate/JPA, microservices hoặc framework DI nếu người dùng không thay đổi phạm vi.

```mermaid
flowchart TD
    B[Browser] --> F[Servlet Filters]
    F --> C[Controller - Servlet]
    C --> S[Service - Business Logic]
    S --> D[DAO - JDBC]
    D --> DB[(MySQL / MariaDB)]
    C --> V[JSP - JSTL / EL]
    V -->|HTML response| B
```

| Tầng | Trách nhiệm | Không được làm |
|---|---|---|
| Filter | Encoding UTF-8, xác thực, phân quyền, CSRF | Thực thi nghiệp vụ đặt hàng |
| Controller | Đọc và kiểm tra hình thức request, gọi Service, forward/redirect, trả JSON khi cần | SQL, tự tính tiền, tự quyết định chuyển trạng thái |
| Service | Validation nghiệp vụ, phân quyền trên dữ liệu, tính tiền, điều phối DAO và transaction | Phụ thuộc trực tiếp vào JSP hoặc HTML |
| DAO | Thực thi SQL qua JDBC, ánh xạ kết quả | Điều hướng UI, quyết định nghiệp vụ |
| Model | Biểu diễn thực thể và đối tượng nghiệp vụ | Truy cập DB hoặc phụ thuộc Servlet |
| DTO | Truyền dữ liệu phù hợp nhu cầu từng tầng khi cần | Chứa hash mật khẩu trong dữ liệu trả view |
| JSP | Hiển thị bằng JSTL/EL, form và JavaScript | SQL, logic nghiệp vụ, gọi DAO trực tiếp |

Không tạo interface, abstract class hoặc pattern chỉ để tăng số lượng lớp. Đề xuất constructor injection thủ công, interface ở nơi có lợi cho kiểm thử/thay thế implementation; chưa chốt chính sách cụ thể.

### 11.2. Luồng request mẫu

```mermaid
sequenceDiagram
    participant B as Browser
    participant F as Filter
    participant C as CheckoutServlet
    participant S as OrderService
    participant D as DAO
    participant DB as Database
    B->>F: POST /checkout
    F->>C: Xác thực và phân quyền
    C->>S: placeOrder(...)
    S->>D: Kiểm tra tài khoản, món, giá
    D->>DB: Truy vấn trong transaction
    DB-->>D: Dữ liệu hiện tại
    D-->>S: Dữ liệu kiểm tra
    Note over S: Kiểm tra giá đã xác nhận và tính tổng
    S->>D: Tạo đơn, chi tiết, payment
    D->>DB: INSERT / COMMIT
    D-->>S: Kết quả
    S-->>C: Đơn đã tạo
    C-->>B: Redirect tới chi tiết đơn
```

Ví dụ trên minh họa luồng thành công. Các nhánh lỗi, xung đột giá và checkout QR phải được mô tả trong Implementation Plan chi tiết.

### 11.3. Session, authentication và authorization

- Sử dụng `HttpSession` cho danh tính người đăng nhập và giỏ hàng Customer.
- Sử dụng Servlet Filter để bảo vệ URL theo role; Service kiểm tra quyền sở hữu tài nguyên và các điều kiện nghiệp vụ.
- Đổi session ID khi đăng nhập thành công; invalidate session khi đăng xuất.
- Không lưu mật khẩu, hash, kết nối DB hoặc tài nguyên JDBC vào session.
- Khi tài khoản bị khóa hoặc đổi role trong lúc đang đăng nhập, kiểm tra ở request được bảo vệ tiếp theo (đề xuất) và áp dụng quyền mới hoặc buộc đăng nhập lại; không tin role cũ trong session mãi mãi.
- Cookie session dùng HttpOnly; Secure khi triển khai HTTPS; cấu hình SameSite phù hợp. Không đưa session ID vào URL.
- Session timeout đề xuất 30 phút không hoạt động, chưa chốt.

### 11.4. JDBC và transaction

- Sử dụng `PreparedStatement` với tham số cho dữ liệu đầu vào; tên cột sắp xếp hoặc identifier động phải theo whitelist, không ghép trực tiếp input vào SQL.
- Đóng `Connection`, `PreparedStatement`, `ResultSet` bằng try-with-resources hoặc cơ chế quản lý tài nguyên tương đương.
- Không giữ một `Connection` duy nhất lâu dài trong DAO/Service/Servlet singleton; không chia sẻ kết nối giữa request.
- Servlet và các dependency dùng chung phải an toàn khi xử lý nhiều request; dữ liệu từng request đặt ở biến cục bộ hoặc ngữ cảnh phù hợp, không đặt trong field mutable dùng chung.
- Với nghiệp vụ nhiều DAO, các DAO phải dùng cùng `Connection` thuộc transaction do Service điều phối (hoặc qua transaction helper). DAO không tự commit/close kết nối do bên ngoài sở hữu.
- Rollback khi có lỗi; kiểm tra kết quả UPDATE và xử lý lỗi trùng khóa/xung đột rõ ràng.
- Sử dụng engine hỗ trợ transaction và foreign key (InnoDB).
- Đề xuất HikariCP; DriverManager hoặc Tomcat JNDI là lựa chọn chưa chốt.

### 11.5. Bảo mật, validation và xử lý lỗi

- Hash mật khẩu bằng thuật toán chuyên dụng, đề xuất BCrypt hoặc PBKDF2; không dùng MD5/SHA đơn thuần để lưu mật khẩu.
- Chỉ dùng GET cho đọc dữ liệu; POST cho thay đổi dữ liệu và các thao tác nhạy cảm. Áp dụng Post/Redirect/Get khi phù hợp để hạn chế submit lại form.
- Dùng CSRF token cho request thay đổi trạng thái (kể cả form và Fetch API).
- Escape dữ liệu người dùng trước khi hiển thị HTML; với JSP dùng `c:out` hoặc cơ chế phù hợp ngữ cảnh, không xem EL mặc định là đủ chống XSS.
- Validate phía server: ID, enum, chuỗi, số lượng, giá, khoảng ngày, ghi chú, role và trạng thái. Client validation chỉ hỗ trợ UX.
- Kiểm tra quyền truy cập trực tiếp bằng ID để tránh đọc/sửa đơn của người khác (IDOR).
- Upload ảnh: kiểm tra định dạng, kích thước, nội dung thực; tên file do server tạo, chống path traversal; lưu ngoài WAR, không cho thực thi file. Không chấp nhận SVG/HTML không tin cậy. Giới hạn cụ thể chưa chốt.
- URL ảnh: chỉ chấp nhận giao thức HTTP(S) phù hợp; đề xuất không tự fetch URL từ server để tránh SSRF. Escape URL theo ngữ cảnh hiển thị.
- Không lưu mật khẩu DB, secret hoặc dữ liệu tài khoản thật vào Git. Cung cấp cấu hình mẫu và hướng dẫn cấu hình cục bộ.
- Log lỗi hữu ích nhưng không lộ stack trace, mật khẩu hoặc thông tin kết nối trên UI.
- Có trang/thông báo 403, 404, 500; mã phản hồi và lỗi validation phù hợp từng loại request.
- Giới hạn độ dài dữ liệu, số lượng món và giá tối đa trước khi triển khai; không tự đặt chính sách nghiệp vụ quá phức tạp.

## 12. Technology Stack đề xuất — chưa chốt vòng khảo sát kỹ thuật

| Thành phần | Phương án đề xuất | Trạng thái |
|---|---|---|
| Java | Java 17 | Chưa xác nhận |
| Build tool | Maven | Chưa xác nhận |
| Packaging | WAR | Chưa xác nhận |
| Web server | Tomcat 10.1.x | Chưa xác nhận |
| Servlet API | Jakarta Servlet 6.0 nếu dùng Tomcat 10.1 | Phụ thuộc Tomcat |
| JSP | JSP 3.1 nếu dùng Tomcat 10.1 | Phụ thuộc Tomcat |
| Template tag | JSTL 3.0 và EL nếu dùng stack Jakarta trên | Chưa xác nhận |
| DB | MariaDB trên XAMPP hoặc MySQL | Chưa chọn cụ thể |
| JDBC driver | Driver tương ứng DB được chọn | Chưa chọn phiên bản |
| Connection | HikariCP | Chưa xác nhận |
| Authentication | HttpSession | Phù hợp yêu cầu session, đã định hướng |
| Authorization | Servlet Filter + Service checks | Nguyên tắc kỹ thuật |
| Password hashing | BCrypt | Chưa xác nhận thư viện |
| Frontend | HTML5, CSS3, Vanilla JS, JSP | Đã chốt công nghệ nền tảng |
| CSS | CSS thuần, tự xây dựng | Chưa xác nhận |
| Chart | Chart.js | Chưa xác nhận |
| Icon | Font Awesome | Chưa xác nhận |
| JavaScript request | Form truyền thống + Fetch API khi cần | Chưa xác nhận |
| Test | JUnit 5, DAO integration test, checklist thủ công | Chưa xác nhận |
| Version control | Git | Đề xuất |
| Deployment | Tomcat và DB chạy trực tiếp trên máy | Chưa xác nhận |
| IDE | VS Code hoặc IntelliJ IDEA | Không bắt buộc |

Nếu chọn Java 17 và Tomcat 10.1, sử dụng namespace `jakarta.servlet.*`, không trộn với `javax.servlet.*`. Với JSTL 3.0, có thể sử dụng tag URI `jakarta.tags.core`. Phiên bản dependency cụ thể và khả năng tương thích cần xác minh theo môi trường thực tế trước khi code; tài liệu này không khóa phiên bản Maven dependency.

## 13. Thiết kế database sơ bộ

### 13.1. Phạm vi schema

Dự kiến 7 bảng nghiệp vụ. Đây là thiết kế khái niệm, chưa phải schema SQL chính thức.

| Bảng | Vai trò | Thuộc tính sơ bộ (chưa chốt kiểu dữ liệu) |
|---|---|---|
| `users` | Tài khoản ba role | id, username, password_hash, full_name, phone, role, account_status, created_at, updated_at |
| `categories` | Danh mục món | id, name, description, created_at, updated_at; thông tin trạng thái/xóa nếu cần |
| `products` | Món ăn | id, category_id, name, description, price, image_type, image_path_or_url, status, deleted_at, created_at, updated_at |
| `orders` | Đơn hàng | id, order_code, customer_id, customer_name_snapshot, customer_phone_snapshot, status, total_amount, checkout_token, created_at, updated_at, completed_at, cancelled_at |
| `order_items` | Chi tiết đơn | id, order_id, product_id, product_name_snapshot, category_id_at_order, category_name_snapshot, unit_price, quantity, note, line_total |
| `payments` | Thanh toán của đơn | id, order_id, method, status, amount, paid_at, refunded_at, confirmed_by nếu cần |
| `order_status_history` | Lịch sử trạng thái | id, order_id, from_status, to_status, changed_by, reason, changed_at |

Không có bảng size, topping, combo, kho hoặc giỏ hàng. Không cần bảng `roles` / `permissions` nếu dùng role cố định. Phương án một bảng `users` và một bảng `payments` riêng vẫn là đề xuất thiết kế, chưa được xác nhận riêng.

### 13.2. ERD khái niệm

```mermaid
erDiagram
    USERS ||--o{ ORDERS : places
    CATEGORIES ||--o{ PRODUCTS : contains
    ORDERS ||--|{ ORDER_ITEMS : includes
    PRODUCTS ||--o{ ORDER_ITEMS : referenced_by
    ORDERS ||--|| PAYMENTS : has
    ORDERS ||--o{ ORDER_STATUS_HISTORY : tracks
    USERS ||--o{ ORDER_STATUS_HISTORY : changes
```

Giải thích:

- Một danh mục có nhiều món; một món thuộc đúng một danh mục.
- Một Customer có thể tạo nhiều đơn; mỗi đơn thuộc một Customer.
- Mỗi đơn có ít nhất một dòng chi tiết; một món có thể xuất hiện ở nhiều dòng của các đơn khác nhau.
- Theo phương án QR/tiền mặt đơn giản, một đơn có đúng một bản ghi thanh toán, được tạo cùng đơn.
- Một đơn có nhiều sự kiện thay đổi trạng thái; người thực hiện là một tài khoản phù hợp.
- Snapshot danh mục không phụ thuộc việc danh mục hiện tại của món đã đổi. Quan hệ FK cho snapshot cần chốt theo chính sách xóa danh mục; không cho cascade delete làm mất lịch sử.

### 13.3. Ràng buộc và index đề xuất

- PK trên tất cả bảng; FK phù hợp quan hệ; ưu tiên bảo toàn dữ liệu lịch sử, không cascade delete đơn hoặc chi tiết đơn khi xóa dữ liệu thực đơn/tài khoản.
- UNIQUE cho username, order_code, payment.order_id, checkout_token nếu chọn phương án idempotency. Xác định rõ quy tắc phân biệt hoa thường username.
- Giá và tổng tiền không âm; số lượng nguyên dương; giá bán tối thiểu (cho phép 0 hay không) cần chốt.
- Constraint/validation cho role, product status, order status, payment method/status.
- Index cho FK và truy vấn thường dùng: đơn theo customer/time, đơn theo trạng thái/thời gian, món theo danh mục/trạng thái, lịch sử theo order, truy vấn doanh thu theo thời điểm hoàn thành.
- Đề xuất DB `DECIMAL` với scale phù hợp VND và Java `BigDecimal`; không dùng `float`/`double` cho tiền. Có thể chọn `long` nếu toàn hệ thống dùng đơn vị đồng, nhưng phải thống nhất một phương án.
- UTF-8 (`utf8mb4`) để hỗ trợ tiếng Việt; collation tìm kiếm và định danh cần thống nhất.
- Schema SQL, kiểu cột, độ dài, tên constraint, migration, dữ liệu mẫu và query báo cáo chi tiết thuộc bước thiết kế tiếp theo.

## 14. Giao diện, trang và định tuyến dự kiến

### 14.1. Yêu cầu giao diện đã chốt

- Website bán hàng mang phong cách Fast Food lấy cảm hứng từ KFC: đỏ, trắng, đen là phương án màu đề xuất; ảnh món rõ, thẻ món, thanh điều hướng danh mục và giỏ hàng.
- Thương hiệu giả lập do AI Agent đề xuất; không yêu cầu sao chép logo, hình ảnh hoặc nhận diện thương hiệu KFC.
- Tiếng Việt và giá VND; ưu tiên desktop, không bắt buộc mobile responsive.
- Staff và Admin có layout hoàn toàn riêng; không chỉ dùng chung một dashboard rồi ẩn menu theo role.
- Các màn hình cần có trạng thái rỗng, lỗi, thông báo thành công, xác nhận thao tác nhạy cảm và nhãn trạng thái dễ hiểu.

### 14.2. Danh sách màn hình và URL sơ bộ

URL dưới đây chỉ là đề xuất để mô tả phạm vi trang, chưa phải hợp đồng routing cuối cùng. GET hiển thị hoặc lấy dữ liệu, POST thực hiện thay đổi; toàn bộ URL tính từ context path của ứng dụng.

| Nhóm | Trang / chức năng | URL dự kiến |
|---|---|---|
| Public | Trang chủ | `/` |
| Public | Thực đơn, tìm kiếm, lọc | `/menu` |
| Public | Chi tiết món | `/products/detail?id=...` |
| Auth | Đăng nhập | `/login` |
| Auth | Đăng ký | `/register` |
| Auth | Đăng xuất (POST) | `/logout` |
| Customer | Giỏ hàng | `/cart` |
| Customer | Thêm, sửa, xóa dòng giỏ (POST) | `/cart/add`, `/cart/update`, `/cart/remove` |
| Customer | Checkout, xác nhận giá | `/checkout`, `/checkout/confirm-price` |
| Customer | QR mô phỏng, xác nhận (POST) | `/checkout/qr`, `/checkout/qr/confirm` |
| Customer | Lịch sử đơn | `/orders` |
| Customer | Chi tiết đơn | `/orders/detail?id=...` |
| Customer | Hủy đơn (POST) | `/orders/cancel` |
| Customer | Hồ sơ và đổi mật khẩu | `/account/profile`, `/account/password` |
| Staff | Trang làm việc, danh sách đơn | `/staff/orders` |
| Staff | Chi tiết đơn | `/staff/orders/detail?id=...` |
| Staff | Chuyển trạng thái, hủy, hoàn thành (POST) | `/staff/orders/start`, `/staff/orders/ready`, `/staff/orders/cancel`, `/staff/orders/complete` |
| Admin | Dashboard | `/admin/dashboard` |
| Admin | Danh mục | `/admin/categories` |
| Admin | Món ăn | `/admin/products` |
| Admin | Đơn hàng | `/admin/orders` |
| Admin | Khách hàng | `/admin/customers` |
| Admin | Nhân viên/tài khoản | `/admin/employees` |
| Admin | Thống kê và CSV | `/admin/reports`, `/admin/reports/export` |

Các thao tác CRUD của Admin, reset mật khẩu, khóa tài khoản, đổi role và cập nhật trạng thái sẽ có route POST được liệt kê đầy đủ trong thiết kế chi tiết. Các controller Staff/Admin phải gọi cùng nghiệp vụ OrderService để tránh hai cách xử lý trạng thái khác nhau.

### 14.3. Bố cục gợi ý

**Customer:** header có thương hiệu, menu, đăng nhập/tài khoản, giỏ hàng; trang chủ và thực đơn có khu vực danh mục, danh sách món; trang chi tiết, giỏ và checkout rõ tổng tiền và thông báo giá thay đổi; trang lịch sử hiển thị trạng thái và chỉ có nút hủy khi được phép.

**Staff:** layout riêng, ưu tiên danh sách đơn và mã đơn; tab trạng thái, tìm kiếm, chi tiết món và ghi chú, các nút bắt đầu chế biến, sẵn sàng, hoàn thành, hủy phù hợp trạng thái.

**Admin:** layout riêng với sidebar, dashboard, bảng danh sách, form quản lý, bộ lọc, biểu đồ và xuất báo cáo.

Hình thức giỏ hàng (trang riêng/sidebar/cả hai), thư viện CSS, polling đơn mới, phân trang và chi tiết wireframe vẫn cần xác nhận.

## 15. Cấu trúc project sơ bộ

```text
fastfood/
├── pom.xml
├── README.md
├── AGENTS.md
├── .gitignore
├── docs/
│   ├── REQUIREMENTS.md
│   ├── BUSINESS_RULES.md
│   ├── ARCHITECTURE.md
│   ├── DATABASE_DESIGN.md
│   ├── UI_DESIGN.md
│   ├── IMPLEMENTATION_PLAN.md
│   ├── TEST_PLAN.md
│   └── PROGRESS.md
├── database/
│   ├── schema.sql
│   └── seed.sql
└── src/
    ├── main/
    │   ├── java/com/fastfood/
    │   │   ├── config/
    │   │   ├── controller/
    │   │   │   ├── auth/
    │   │   │   ├── customer/
    │   │   │   ├── staff/
    │   │   │   └── admin/
    │   │   ├── service/
    │   │   ├── dao/
    │   │   ├── model/
    │   │   ├── dto/
    │   │   ├── enums/
    │   │   ├── filter/
    │   │   ├── exception/
    │   │   └── util/
    │   ├── resources/
    │   │   └── database.properties.example
    │   └── webapp/
    │       ├── assets/
    │       │   ├── css/
    │       │   ├── js/
    │       │   └── images/
    │       └── WEB-INF/
    │           ├── web.xml
    │           └── views/
    │               ├── auth/
    │               ├── customer/
    │               ├── staff/
    │               ├── admin/
    │               ├── common/
    │               └── error/
    └── test/
        └── java/com/fastfood/
```

Đây là cấu trúc đề xuất, không bắt buộc tạo thư mục rỗng hoặc tất cả file tài liệu ngay. JSP đặt trong `WEB-INF/views` để không truy cập trực tiếp bỏ qua controller. Assets tĩnh có thể truy cập công khai; ảnh upload động lưu ngoài WAR theo đề xuất. Cấu hình thực có secret phải được nạp từ biến môi trường hoặc file local không commit.

## 16. Kiểm thử và định hướng Implementation Plan

### 16.1. Nhóm test case nghiệp vụ tối thiểu

Đây là checklist nghiệm thu sơ bộ, chưa thay thế TEST_PLAN.md. Phương thức kiểm thử tự động/chạy test sẽ được chốt ở vòng kỹ thuật.

| ID | Kịch bản | Kết quả mong đợi |
|---|---|---|
| T-A01 | Đăng ký thông tin hợp lệ | Tạo Customer với mật khẩu hash |
| T-A02 | Username trùng, dữ liệu thiếu/sai | Không tạo tài khoản, báo lỗi phù hợp |
| T-A03 | Guest thêm giỏ, Staff truy cập Admin, Customer truy cập Staff | Từ chối hoặc chuyển đăng nhập đúng quy tắc |
| T-A04 | Tài khoản bị khóa đăng nhập/truy cập tiếp | Không sử dụng được chức năng bảo vệ |
| T-A05 | Customer truy cập đơn của người khác | Từ chối ở backend |
| T-P01 | Admin tạo/sửa danh mục và món | Dữ liệu hợp lệ được cập nhật |
| T-P02 | Món hết hàng/ngừng bán/đã xóa | Không thể đặt, kể cả gọi POST trực tiếp |
| T-P03 | Upload ảnh hợp lệ và file không hợp lệ | Chấp nhận ảnh hợp lệ, từ chối file nguy hiểm |
| T-C01 | Thêm cùng món khác ghi chú | Hai dòng riêng biệt |
| T-C02 | Thêm/sửa/xóa giỏ, số lượng không hợp lệ | Tổng đúng, dữ liệu sai bị từ chối |
| T-C03 | Giá thay đổi khi món trong giỏ | Yêu cầu xác nhận; không checkout với giá chưa chấp nhận |
| T-C04 | Món ngừng bán trước checkout | Chặn đặt món không hợp lệ |
| T-C05 | Checkout giỏ rỗng hoặc client sửa tổng tiền | Từ chối giỏ rỗng; tính giá đúng tại server |
| T-O01 | Tạo đơn tiền mặt | Một đơn ORDERED, payment UNPAID |
| T-O02 | Xác nhận QR mô phỏng | Đơn ORDERED, payment PAID |
| T-O03 | Hai lần submit cùng checkout | Chỉ một đơn được tạo |
| T-O04 | Staff chuyển ORDERED → PREPARING → READY → COMPLETED | Hợp lệ khi có thanh toán đầy đủ |
| T-O05 | Bỏ qua hoặc chuyển ngược trạng thái | Từ chối |
| T-O06 | Customer hủy đơn của mình đang ORDERED | CANCELLED |
| T-O07 | Customer hủy khi PREPARING/READY/COMPLETED/CANCELLED | Từ chối cả UI và request trực tiếp |
| T-O08 | Staff hủy trước khi kết thúc, có/không lý do | Thành công khi có lý do hợp lệ; nếu thiếu thì từ chối |
| T-O09 | Khách không đến nhận đơn READY | Staff/Admin hủy thủ công có lý do |
| T-O10 | Customer hủy cùng lúc Staff bắt đầu chế biến | Chỉ một thao tác thành công, dữ liệu nhất quán |
| T-O11 | Lỗi khi tạo chi tiết đơn hoặc payment | Rollback, không có đơn dở dang, giữ giỏ |
| T-O12 | Admin đổi tên, giá, danh mục hoặc xóa mềm món | Lịch sử đơn và giá cũ được giữ |
| T-PAY01 | Hủy đơn QR đã thanh toán | CANCELLED và REFUNDED cùng transaction |
| T-PAY02 | Hủy đơn tiền mặt chưa thanh toán | CANCELLED và UNPAID |
| T-PAY03 | Hoàn thành đơn chưa thanh toán | Không hợp lệ nếu chưa xác nhận thu tiền theo luồng tiền mặt |
| T-R01 | Báo cáo có đơn hoàn thành, hủy và QR đã trả nhưng chưa hoàn thành | Doanh thu chỉ gồm COMPLETED + PAID |
| T-R02 | Báo cáo theo danh mục sau khi đổi danh mục món | Doanh thu lịch sử vẫn đúng theo danh mục lúc bán |
| T-R03 | Xuất CSV | Chỉ Admin, đúng bộ lọc và dữ liệu (theo phương án đề xuất) |
| T-S01 | POST không CSRF token, SQL injection, XSS, IDOR | Không gây thay đổi trái phép hoặc thực thi dữ liệu độc hại |

Bổ sung test đối với các lựa chọn kỹ thuật sau khi chốt: session timeout/logout, thay đổi role, bảo vệ Admin cuối cùng, thoát QR trước xác nhận, date range, báo cáo rỗng, kiểm thử dữ liệu đồng thời và cấu hình triển khai.

### 16.2. Định hướng chia phase — ĐỀ XUẤT

Người dùng đã chốt yêu cầu chia phase và dừng để kiểm tra. Thứ tự dưới đây là phương án đã thảo luận, cập nhật theo việc bỏ size/topping và trạng thái cũ. Mỗi phase dự kiến hoàn thiện chức năng xuyên suốt các tầng liên quan (Vertical Slice), thay vì hoàn thành toàn bộ backend rồi mới làm frontend; cách chia chính xác chưa được duyệt.

| Phase | Mục tiêu | Kết quả nghiệm thu sơ bộ |
|---|---|---|
| 0 – Project Foundation | Thiết lập Maven/Tomcat/DB, cấu trúc, tài liệu, cấu hình, schema nền | Build/deploy được, DB kết nối được, hướng dẫn chạy rõ ràng |
| 1 – Authentication & Authorization | Đăng ký, đăng nhập, đăng xuất, role, Filter | Role đúng, session hợp lệ, request trái quyền bị chặn |
| 2 – Admin Product Management | CRUD danh mục, món, giá, trạng thái, ảnh, xóa mềm | Admin quản lý thực đơn; khách/Staff không có quyền quản trị |
| 3 – Customer Storefront | Trang chủ, thực đơn, tìm kiếm, lọc, chi tiết | Guest và Customer xem đúng dữ liệu công khai |
| 4 – Shopping Cart | Giỏ session, số lượng, ghi chú, xác nhận giá | Customer quản lý giỏ, giá/tình trạng được kiểm tra |
| 5 – Checkout & Payment | Tạo đơn, chi tiết snapshot, tiền mặt, QR | Tạo đơn ORDERED đúng tiền, transaction và chống trùng |
| 6 – Order Management | Staff/Admin xử lý đơn, thanh toán, nhận món, hủy | Tuân thủ 5 trạng thái, quyền chuyển/hủy, xử lý đồng thời |
| 7 – Customer Account & Orders | Hồ sơ, đổi mật khẩu, lịch sử, hủy đơn cá nhân | Customer chỉ xem đơn của mình, chỉ hủy ORDERED |
| 8 – Admin User Management | Quản lý khách, nhân viên, khóa, reset, role | Đúng quyền, không gây mất quyền quản trị theo chính sách đã chốt |
| 9 – Dashboard & Reporting | Các chỉ số thống kê, biểu đồ, CSV | Doanh thu đúng điều kiện, báo cáo và export đúng dữ liệu |
| 10 – Integration & Testing | Tích hợp, kiểm thử hệ thống, bảo mật, tài liệu chạy | Các luồng chính và ngoại lệ đạt tiêu chí, tài liệu hoàn chỉnh |

Phase 5–7 cần có màn hình/endpoint tối thiểu để kiểm thử kết quả phase trước, không triển khai vượt phạm vi phase; kế hoạch chính thức phải mô tả phụ thuộc và cách bàn giao cụ thể.

### 16.3. Cấu trúc bắt buộc của mỗi phase trong kế hoạch chính thức

- Objective: mục tiêu và phạm vi.
- Dependencies: phase và kết quả đầu vào cần có.
- Tasks: công việc cụ thể theo tầng/module.
- Constraints: quy tắc nghiệp vụ, kiến trúc, thư viện, bảo mật.
- Deliverables: file, chức năng, schema/migration, tài liệu cần bàn giao.
- Acceptance Criteria: tiêu chí kiểm chứng được.
- Testing: test case và lệnh build/test phù hợp môi trường.
- Stop condition: kết thúc phase và chờ xác nhận, không tự triển khai phase sau.

### 16.4. Quy trình AI Agent — yêu cầu dừng đã chốt

1. Đọc đặc tả, AGENTS.md, Implementation Plan và trạng thái tiến độ (khi các tài liệu này được tạo).
2. Kiểm tra code và môi trường hiện có trước khi sửa; không ghi đè thay đổi của người dùng.
3. Chỉ thực hiện các task của phase được giao; không tự mở rộng chức năng.
4. Build, chạy test, kiểm tra acceptance criteria; không tuyên bố đã chạy test nếu chưa thực hiện được.
5. Sửa lỗi trong phạm vi phase; báo cáo lỗi/môi trường còn cản trở nếu không thể xử lý.
6. Cập nhật PROGRESS.md (theo phương án quản lý tài liệu đề xuất).
7. Báo cáo mục tiêu đã đạt, file thay đổi, lệnh đã chạy, test pass/fail/chưa chạy, cách kiểm tra thủ công, vấn đề còn tồn tại, quyết định cần người dùng xem xét.
8. **DỪNG. Không chuyển sang phase tiếp theo cho đến khi người dùng xác nhận nghiệm thu hoặc giao phase mới.**

Agent không tự động commit/push khi chưa có chính sách Git được người dùng xác nhận. Khi người dùng yêu cầu sửa phase hiện tại, chỉ sửa và nghiệm thu lại phase đó.

## 17. Các quyết định còn mở trước Implementation Plan chính thức

Vòng khảo sát nghiệp vụ đã được trả lời. Vòng khảo sát kỹ thuật 33 câu đã được đưa ra nhưng chưa nhận được bộ câu trả lời; các thay đổi sau đó chỉ chốt việc bỏ size/topping, bỏ CONFIRMED, đổi PENDING thành ORDERED và giới hạn hủy đơn Customer. Vì vậy các phương án dưới đây vẫn là đề xuất, không được coi là đã được người dùng phê duyệt.

| # | Quyết định | Phương án đề xuất trước đây hoặc đã cập nhật |
|---|---|---|
| 1 | Java và Tomcat | Java 17 + Tomcat 10.1 |
| 2 | Project ban đầu | Maven Web Application mới; cần biết có code sẵn không |
| 3 | DB cụ thể | MariaDB trên XAMPP, hoặc MySQL |
| 4 | Deployment | Chạy Tomcat và DB trực tiếp trên máy |
| 5 | Interface cho DAO/Service | Chỉ ở nơi thực sự cần |
| 6 | Dependency | Khởi tạo thủ công, constructor injection khi cần |
| 7 | JDBC connection | HikariCP connection pool |
| 8 | Tổ chức Servlet | Một Servlet theo chức năng hoặc nhóm URL nhỏ |
| 9 | URL mapping | Annotation `@WebServlet`, `@WebFilter` |
| 10 | Tên code/comment | Tên tiếng Anh; comment tiếng Việt khi cần |
| 11 | CSS | CSS thuần |
| 12 | Request | HTML form kết hợp Fetch API khi cần |
| 13 | Giỏ hàng UI | Trang riêng và sidebar |
| 14 | Staff UI | Bảng đơn + tab trạng thái |
| 15 | Đơn mới Staff | Polling Fetch API mỗi 10 giây |
| 16 | Phân trang/lọc | Backend |
| 17 | Schema tài khoản | Một bảng `users` |
| 18 | Hash mật khẩu | BCrypt |
| 19 | Session timeout | 30 phút không hoạt động |
| 20 | Upload ảnh | Lưu ngoài WAR, DB lưu đường dẫn hoặc URL |
| 21 | Lịch sử trạng thái | Lưu đầy đủ chuyển trạng thái, người, thời gian, lý do |
| 22 | Kiểu tiền Java | BigDecimal |
| 23 | Hủy đơn Staff/Admin | Hủy mọi trạng thái chưa kết thúc, có lý do — đã thể hiện trong bảng trạng thái mới, phù hợp trao đổi gần nhất |
| 24 | Đổi role | STAFF ↔ ADMIN, bảo vệ Admin cuối cùng |
| 25 | Giá size | Không còn áp dụng — đã chốt loại bỏ size/topping |
| 26 | Logout | Xóa giỏ hàng |
| 27 | Staff/Admin tự sửa hồ sơ | Cho phép đổi mật khẩu và sửa thông tin |
| 28 | Thời điểm tính doanh thu | Theo thời điểm hoàn thành đơn |
| 29 | Seed data | Dữ liệu mẫu đủ danh mục, món, tài khoản, đơn, báo cáo; không có size/topping |
| 30 | Kiểm thử | JUnit Service + DAO integration test + checklist thủ công |
| 31 | Git | Agent không tự commit, người dùng kiểm tra và commit |
| 32 | Tài liệu | Tách các file Markdown theo nội dung (hiện tại chỉ tạo bản tổng hợp này) |
| 33 | Chia phase | Vertical Slice hoàn chỉnh từng nhóm chức năng |

Các chi tiết khác cần chốt hoặc quy định rõ trong thiết kế: chính sách username/phone/mật khẩu; lý do hủy của Customer; cách tạo Admin đầu tiên và reset mật khẩu; quy tắc xóa danh mục; ảnh đơn hoặc nhiều ảnh, giới hạn file; gộp dòng giỏ; giới hạn số lượng và độ dài ghi chú; checkout token, thời điểm tạo đơn QR, gộp thanh toán tiền mặt với hoàn thành; định dạng mã đơn; cấu trúc CSV; kiểu và constraint schema; thời gian và bộ lọc báo cáo; phiên bản dependency; công cụ kiểm thử.

Không cần khảo sát lại những điều đã chốt ở các mục nghiệp vụ. Chỉ làm rõ các lựa chọn còn mở có ảnh hưởng đến thiết kế hoặc triển khai.

## 18. Ngoài phạm vi dự án

- Size, topping, combo hoặc tùy biến món ngoài số lượng và ghi chú.
- Trạng thái đơn trung gian xác nhận riêng; không đưa lại `PENDING` hay `CONFIRMED` vào vòng đời đơn.
- Đặt giờ nhận món, giao hàng tận nơi, phí ship, địa chỉ giao hàng, shipper, bản đồ.
- Nhiều cửa hàng, nhiều chi nhánh, marketplace, phân hệ bếp riêng.
- Quản lý nguyên liệu, công thức, định lượng kho, tự động trừ tồn kho.
- Đặt món tại quầy, quản lý ca làm, chấm công hoặc tiền lương nhân viên.
- Thanh toán thật, hoàn tiền thật, lưu thông tin thẻ hoặc kết nối ngân hàng.
- Voucher, khuyến mãi, điểm thành viên, yêu thích, đánh giá món.
- Quên mật khẩu qua email, xác thực email, OTP, OAuth/social login.
- Role/permission động; tự đăng ký Staff; quyền Staff quản lý thực đơn hoặc doanh thu.
- Theo dõi đơn thời gian thực dành cho Customer, thông báo SMS/email/push; tự động hủy khi khách không đến nhận.
- Export PDF/Excel; ứng dụng mobile; yêu cầu tối ưu giao diện mobile bắt buộc.
- Framework/kiến trúc ngoài phạm vi Servlet/JSP/JDBC nếu chưa được người dùng cho phép.

---

## 19. Tóm tắt chốt phạm vi

Website bán Fast Food cho một cửa hàng, dùng Java Servlet + JSP + MySQL/MariaDB theo kiến trúc Controller – Service – DAO, ba role cố định. Guest chỉ xem thực đơn, Customer đăng nhập mới có giỏ Session, mỗi món một giá với số lượng và ghi chú, đặt trước lấy tại cửa hàng; thanh toán tiền mặt hoặc QR mô phỏng. Staff xử lý đơn; Admin quản lý thực đơn, người dùng, đơn và thống kê CSV. Vòng đời đơn chính thức là `ORDERED → PREPARING → READY → COMPLETED`, có nhánh `CANCELLED`; Customer chỉ được hủy đơn thuộc sở hữu của mình khi còn `ORDERED`. Doanh thu chỉ tính đơn đã hoàn thành và đã thanh toán. Agent phải triển khai theo từng phase và dừng sau mỗi phase để người dùng nghiệm thu.

Tài liệu này là bản tổng hợp hiện trạng yêu cầu, không phải schema hoàn chỉnh, bản code, thiết kế UI cuối cùng hoặc Implementation Plan đã duyệt. Bước tiếp theo là chốt những quyết định kỹ thuật còn mở, sau đó mới lập kế hoạch triển khai chi tiết.
