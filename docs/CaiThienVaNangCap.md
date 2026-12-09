# Danh Sách Các Mục Cần Cải Thiện & Nâng Cấp

Tài liệu tổng hợp kết quả rà soát mã nguồn của **Hotel Management System (PTIT CNPM)**, chia thành 5 nhóm ưu tiên để làm lộ trình cải thiện và nâng cấp.

---

## 1. Bảo mật & Toàn vẹn dữ liệu (Ưu tiên cao)

- [ ] **Băm mật khẩu thay vì lưu plaintext**
  - **Vấn đề:** `src/dao/UserDAO.java` (dòng 24–27) so sánh trực tiếp `password = ?` trong SQL và `sql/hotel_schema.sql` (dòng 32) lưu mật khẩu dạng thô.
  - **Đề xuất:** Sử dụng **BCrypt** (hoặc Argon2/PBKDF2) khi tạo tài khoản và xác thực đăng nhập.
- [ ] **Chống tranh chấp đồng thời (Race Condition) khi đặt phòng**
  - **Vấn đề:** `src/dao/BookingDAO.java` (dòng 76–98) kiểm tra phòng trống bằng `SELECT` rồi mới `INSERT` mà không khóa dòng, nên 2 nhân viên đặt cùng phòng cùng thời điểm vẫn có thể gây double-booking.
  - **Đề xuất:** Khóa dòng trên `tblRoom` bằng `SELECT id FROM tblRoom WHERE id = ? FOR UPDATE` trước khi kiểm tra trùng lịch và chèn `tblBookedRoom` trong cùng transaction.
- [ ] **Bổ sung validation ở tầng DAO**
  - **Vấn đề:** `src/dao/BookingDAO.java` (dòng 71) chỉ kiểm tra `checkin`/`checkout != null`, chưa chặn `checkin >= checkout` hoặc `price < 0`, `saleoff < 0`.
  - **Đề xuất:** Kiểm tra đầy đủ điều kiện hợp lệ ở tầng DAO/Service trước khi thực thi SQL.

---

## 2. Lỗi logic nghiệp vụ & Độ chính xác tính toán (Ưu tiên cao)

- [ ] **Đồng nhất công thức tính doanh thu giữa thống kê tổng và chi tiết**
  - **Vấn đề:** `src/dao/RoomStatDAO.java` (dòng 38) tính `SUM(DATEDIFF(...) * b.price)`, bỏ qua `tblBookedRoom.saleoff`, `tblBooking.saleoff` và `tblUsedService`. Trong khi đó `src/view/stat/room/RoomDetailFrm.java` (dòng 69) gọi `b.getTotal()` có trừ giảm giá, gây lệch số liệu giữa hai màn hình khi có khuyến mãi.
  - **Đề xuất:** Thống nhất một công thức tính doanh thu dùng chung giữa SQL thống kê và tầng Model/Service.
- [ ] **Chuyển kiểu tiền tệ từ `float` sang `BigDecimal` / `DECIMAL`**
  - **Vấn đề:** Toàn bộ các cột tiền tệ (`price`, `saleoff`, `amount`) trong `sql/hotel_schema.sql` và các lớp `model` (`Room`, `Booking`, `BookedRoom`, `UsedService`, `Bill`) đang dùng `FLOAT`, dễ sai số dấu phẩy động khi cộng dồn số tiền lớn.
  - **Đề xuất:** Đổi sang `DECIMAL(12,2)` trong MySQL và `BigDecimal` trong Java.
- [ ] **Chuẩn hóa xử lý ngày giờ sang `java.time` và `Timestamp`**
  - **Vấn đề:**
    - `RoomDAO`, `BookingDAO`, `RoomStatDAO` format `java.util.Date` thành chuỗi qua `SimpleDateFormat` thay vì dùng `PreparedStatement.setTimestamp(...)`.
    - `src/dao/BookingDAO.java` (dòng 178–179) đọc cột `DATETIME` bằng `rs.getDate(...)` làm mất phần giờ/phút.
  - **Đề xuất:** Dùng `LocalDate` / `LocalDateTime`, `ps.setTimestamp(...)` và `rs.getTimestamp(...)`.
- [ ] **Cập nhật động tổng tiền & chặn giảm giá vượt tổng trên `ConfirmFrm`**
  - **Vấn đề:** `src/view/booking/ConfirmFrm.java` (dòng 99–104) không cập nhật lại `Estimated total` khi sửa `Sale-off` và chưa chặn `saleoff > total`.
  - **Đề xuất:** Gắn `DocumentListener` cho `txtSaleoff` để cập nhật tổng tiền theo thời gian thực và kiểm tra `0 <= saleoff <= total`.
- [ ] **Dùng `Savepoint` khi rollback trong external transaction**
  - **Vấn đề:** `src/dao/BookingDAO.java` (dòng 73–86) gọi `con.rollback()` trực tiếp ngay cả khi `externalTransaction = true`, có thể hủy luôn các thao tác trước đó của caller.
  - **Đề xuất:** Tạo `Savepoint` trước khi insert booking và chỉ `con.rollback(savepoint)` khi lỗi xảy ra trong external transaction.

---

## 3. Kiến trúc, Kết nối CSDL & Hiệu năng (Ưu tiên trung bình)

- [ ] **Thay thế `static Connection con` bằng Connection Pool**
  - **Vấn đề:** `src/dao/DAO.java` (dòng 10–36) dùng một biến kết nối tĩnh duy nhất cho toàn ứng dụng: không an toàn đa luồng, không kiểm tra kết nối còn sống (`isValid`), dễ lỗi khi MySQL ngắt kết nối idle.
  - **Đề xuất:** Tích hợp **HikariCP** và mở/đóng connection theo từng thao tác qua `try-with-resources`.
- [ ] **Bổ sung Logging chuẩn & xử lý ngoại lệ rõ ràng**
  - **Vấn đề:** Các DAO đều `catch (Exception e) { e.printStackTrace(); }` và âm thầm trả về `false` hoặc danh sách rỗng, khiến UI không phân biệt được lỗi DB với "không có dữ liệu".
  - **Đề xuất:** Tích hợp **SLF4J + Logback** và ném exception nghiệp vụ/hệ thống có ngữ cảnh rõ ràng.
- [ ] **Tách tầng Service & tránh chạy truy vấn DB trên EDT**
  - **Vấn đề:** Các Form Swing gọi trực tiếp DAO ngay trên Event Dispatch Thread (EDT), vi phạm phân tầng và có thể gây đơ giao diện.
  - **Đề xuất:** Tách tầng `service/` chứa nghiệp vụ và chạy tác vụ DB bất đồng bộ bằng `SwingWorker`.
- [ ] **Tối ưu truy vấn SQL & thêm Index**
  - **Vấn đề:** `src/dao/RoomStatDAO.java` (dòng 33–43) dùng 2 correlated subquery lặp lại trên `tblBookedRoom`; `sql/hotel_schema.sql` chưa có index cho các cột hay lọc.
  - **Đề xuất:** Viết lại truy vấn thống kê bằng `LEFT JOIN` + `GROUP BY`, đồng thời thêm composite index `idx_bookedroom_room_dates (idroom, ischeckin, checkin, checkout)` và index cho `tblRoom(name)`, `tblClient(name)`.

---

## 4. Chức năng còn thiếu & Trải nghiệm UI/UX (Đã hoàn thành)

- [x] **Hoàn thiện các chức năng đang `"under construction"`**
  - Quản lý khách sạn (`src/view/hotel/ManageHotelFrm.java`, `HotelDAO`, `HotelService`).
  - Thêm phòng, Sửa phòng, Xóa phòng (`src/view/room/ManageRoomFrm.java`, `EditRoomFrm.java`, `RoomDAO`, `RoomService`).
  - Quản lý danh mục dịch vụ (`src/view/service/ManageServiceFrm.java`, `ServiceDAO`, `ServiceService`).
  - Hủy đặt phòng (`src/view/booking/ManageBookingFrm.java`, `BookingDAO.cancelBooking`, `BookingService`).
  - Các báo cáo thống kê khác trong `src/view/stat/room/SelectStatFrm.java` (Phòng theo doanh thu / số ngày ở / tỷ lệ lấp đầy, Dịch vụ, Khách hàng, Doanh thu theo tháng/quý/năm, Khách sạn kèm biểu đồ `SimpleBarChartPanel`).
  - Luồng **Check-in / Check-out / Ghi nhận dịch vụ sử dụng / Thanh toán hóa đơn** trên UI (`src/view/booking/ManageBookingFrm.java` kết nối với `BillService`/`BillDAO`, `ServiceService`/`ServiceDAO`, `BookingService`/`BookingDAO`).
- [x] **Hỗ trợ đặt nhiều phòng trong cùng một booking trên UI**
  - Nâng cấp `src/view/booking/SearchFreeRoomFrm.java` với giỏ phòng đã chọn (thêm/gỡ nhiều phòng, kiểm tra trùng phòng, tổng tiền tạm tính trực tiếp trước khi sang bước chọn khách hàng).
- [x] **Cải thiện Validation & UX**
  - Kiểm tra định dạng email, số điện thoại, CCCD trong `ClientService` & `src/view/booking/AddClientFrm.java`.
  - Thay ô nhập ngày dạng text `dd/MM/yyyy` bằng **DatePicker** (`src/view/common/DatePickerField.java`).
  - Đổi thao tác click đơn trên `JTable` sang double-click hoặc nút xác nhận chọn để tránh bấm nhầm.
  - Nâng cấp toàn bộ giao diện Swing với **FlatLaf 3.5.4** và hệ thống thiết kế thống nhất (`ThemeManager`, `UIHelper`, `SimpleBarChartPanel`).

---

## 5. Build, Script & Kiểm thử (Đã hoàn thành)

- [x] **Nâng cấp `pom.xml` lên Java 17 LTS** (`14c97a9`): tách phạm vi biên dịch `main`/`test`, đặt `junit` ở `<scope>test</scope>`, cập nhật các plugin Maven và cấu hình `Main-Class` cho `maven-jar-plugin`.
- [x] **Chuẩn hóa script Windows & bổ sung script Linux/macOS** (`8261964`): bỏ đường dẫn hardcode trong 6 file `.bat`, hỗ trợ biến môi trường `MYSQL_USER`/`MYSQL_PASSWORD`, bổ sung fallback `javac` + `JUnitCore`, thêm `run_app.sh`, `run_tests.sh` (`--model-only`) và `init_db.sh`.
- [x] **Refactor & mở rộng Unit Test** (`8608a9b`): tạo `DaoTestSupport.java` dùng chung cho transaction rollback, refactor 5 lớp `*DaoTest.java`, bổ sung `UserDaoTest.java` và `ModelCalculationTest.java` (pure unit test không cần MySQL).
- [ ] *(Tùy chọn mở rộng về sau)*: Chuyển sang **JUnit 5** và dùng **H2 / Testcontainers** để chạy toàn bộ DAO test độc lập không cần cài MySQL thủ công.
