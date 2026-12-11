# Báo cáo Phần 3 — Kiến trúc, Kết nối CSDL & Hiệu năng

Branch: `feat/phan-3-architecture` (tách từ `main` tại `5712b31`).

---

## 1. Thay `static Connection con` bằng Connection Pool (HikariCP)

**Trước:** `DAO.java` giữ một `static Connection con` dùng chung toàn ứng dụng. Cách này không an toàn khi nhiều luồng cùng dùng và dễ lỗi khi MySQL tự ngắt kết nối nhàn rỗi.

**Đã làm:**
- Thêm `src/dao/ConnectionPool.java`: dùng HikariCP 5.1.0, chỉ khởi tạo khi được gọi lần đầu và an toàn đa luồng.
  - Cấu hình đọc theo thứ tự ưu tiên: system property, sau đó `config/db.properties`, sau đó giá trị mặc định.
  - Các tham số tùy chọn mới: `db.pool.maxSize` (mặc định 10), `db.pool.minIdle` (1), `db.pool.connectionTimeoutMs` (5000).
  - `initializationFailTimeout = -1`: ứng dụng vẫn mở được khi MySQL chưa chạy. Lỗi chỉ báo khi thực sự truy vấn.
  - Bật cache PreparedStatement và đóng pool khi JVM tắt.
- Viết lại `src/dao/DAO.java`:
  - `getConnection()`: nếu thread hiện tại đang có transaction thì trả về connection của transaction đó. Connection này được bọc lại nên lệnh `close()` không đóng nó. Nếu không có transaction thì mượn một connection từ pool.
  - `beginTransaction()`, `commitTransaction()`, `rollbackTransaction()`: transaction gắn với `ThreadLocal`, dùng khi nhiều thao tác DAO cần chung một transaction (ví dụ JUnit rollback).
  - `currentTransactionConnection()`: để test chạy SQL trực tiếp trong transaction.
- Tất cả DAO (`UserDAO`, `RoomDAO`, `ClientDAO`, `BookingDAO`, `RoomStatDAO`, `BillDAO`) đều mở và đóng connection theo từng thao tác bằng `try-with-resources`.
- `BookingDAO.addBooking` vẫn giữ khóa dòng `FOR UPDATE` và cơ chế `Savepoint` khi chạy trong transaction bên ngoài.

## 2. Logging chuẩn & xử lý ngoại lệ rõ ràng

**Trước:** các DAO đều `catch (Exception e) { e.printStackTrace(); }` rồi trả về `false` hoặc danh sách rỗng. Giao diện không phân biệt được lỗi DB với trường hợp "không có dữ liệu".

**Đã làm:**
- Dùng SLF4J 2.0.16 với Logback 1.5.12. Cấu hình ở `resources/logback.xml`:
  - ghi ra console và ra file `logs/hotel.log` (xoay vòng theo ngày hoặc khi đạt 10MB, giữ 14 ngày);
  - log của Hikari chỉ hiện từ mức WARN.
- Thêm `dao/DataAccessException` (unchecked). DAO ném lỗi này khi gặp lỗi kỹ thuật như `SQLException`, kèm thông tin về thao tác và tham số.
- Quy ước trả về:
  - Dữ liệu đầu vào không hợp lệ: trả về `false` hoặc danh sách rỗng, như trước.
  - Vi phạm ràng buộc CSDL (FK không tồn tại, trùng username): trả về `false` và ghi log mức WARN.
  - Các lỗi CSDL khác: ném `DataAccessException`.
- Bỏ toàn bộ `printStackTrace()` trong các DAO.

## 3. Tách tầng Service & không chạy truy vấn DB trên EDT

**Trước:** các Form Swing gọi DAO trực tiếp ngay trên Event Dispatch Thread.

**Đã làm:**
- Thêm package `src/service/`:
  - `BusinessException`: lỗi nghiệp vụ, nội dung hiển thị thẳng cho người dùng.
  - `UserService.login`
  - `RoomService`: `searchRoom`, `searchFreeRoom`, `updateRoom`
  - `ClientService`: `searchClient`, `addClient`
  - `BookingService`: `confirmBooking` kiểm tra `0 <= saleoff <= subtotal`; ngoài ra có `getBookingOfRoom`
  - `StatService.getRoomStat`
- Thêm `src/view/common/BackgroundTask.java`, dùng `SwingWorker` để chạy service ở luồng nền. Trong lúc chạy:
  - hiện con trỏ chờ và tạm khóa các nút liên quan để tránh bấm hai lần;
  - kết quả được trả về EDT;
  - cách báo lỗi thống nhất: `BusinessException` hiện thông báo thường, `DataAccessException` hiện dialog "Database Error" và ghi log ERROR, lỗi khác hiện dialog lỗi và ghi log.
- Đã chuyển 9 Form sang dùng service thông qua `BackgroundTask`: `LoginFrm`, `SearchFreeRoomFrm`, `SearchClientFrm`, `AddClientFrm`, `ConfirmFrm`, `SearchRoomFrm`, `EditRoomFrm`, `RoomStatFrm`, `RoomDetailFrm`.
  - Không còn Form nào import trực tiếp `dao.*`.
  - `RoomDetailFrm` hiện khung trước, sau đó tải dữ liệu ở nền.
  - `EditRoomFrm` chỉ ghi giá trị mới vào đối tượng `room` khi cập nhật thành công.

## 4. Tối ưu truy vấn SQL & thêm Index

**Đã làm:**
- `RoomStatDAO.getRoomStat` không còn dùng 2 subquery tương quan cho mỗi phòng. Truy vấn mới dùng `LEFT JOIN tblBookedRoom` + `LEFT JOIN tblBooking` + `GROUP BY`. Tiền dịch vụ được tổng hợp trước theo `idbookedroom` trong một bảng dẫn xuất, nên phép join không bị nhân dòng. Công thức doanh thu giữ nguyên như Phần 2.
- `sql/hotel_schema.sql` có thêm:
  - `idx_bookedroom_room_dates (idroom, ischeckin, checkin, checkout)` trên `tblBookedRoom`
  - `idx_room_name (name)` trên `tblRoom`
  - `idx_client_name (name)` trên `tblClient`
- Kiểm tra bằng `EXPLAIN`: truy vấn kiểm tra phòng trống và truy vấn thống kê đều dùng `idx_bookedroom_room_dates` (`ref`, `Using index`).
- **Lưu ý:**
  - Tìm kiếm `name LIKE '%key%'` có ký tự `%` ở đầu nên không dùng được B-tree index trên `name`. Index chỉ có ích cho tìm theo tiền tố hoặc sắp xếp.
  - CSDL đã tạo từ trước cần chạy lại `init_db` để có các index mới.

## 5. Build, thư viện & script

- `pom.xml`:
  - thêm `HikariCP 5.1.0`, `slf4j-api 2.0.16`, `logback-classic 1.5.12`;
  - thêm thư mục `resources/` vào phần build resources.
- `lib/`: thêm 4 file jar tương ứng, tải từ Maven Central và đã đối chiếu SHA-1.
- `.classpath` cho Eclipse: thêm các jar mới và source folder `resources`.
- `run_app.sh`, `run_app.bat`: classpath đổi thành `target/classes:resources:lib/*`.
- `run_tests.sh`, `run_tests.bat`: thêm `resources` vào classpath và thêm các test mới vào danh sách chạy. Tùy chọn `--model-only` chạy thêm `ServiceTest`, không cần MySQL.
- `.gitignore`: bỏ qua `logs/`.
- `README.md`: cập nhật cấu trúc thư mục, danh sách thư viện và mô tả kiến trúc mới.

## 6. Kiểm thử

### Unit test (JUnit 4)
- `DaoTestSupport` dùng `DAO.beginTransaction()` / `rollbackTransaction()`. `UserDaoTest` và `RoomStatDaoTest` dùng `connection()` thay cho `DAO.con`.
- Test mới:
  - `ConnectionPoolTest`:
    - 100 lần gọi liên tiếp, nhiều hơn kích thước pool, mà không bị rò connection;
    - 60 truy vấn chạy song song trên 20 thread;
    - transaction chỉ thuộc về thread hiện tại: thread khác không thấy thay đổi chưa commit.
  - `ServiceTest` (không cần DB): kiểm tra từ chối sale-off âm hoặc lớn hơn tổng tiền, ngày trả phòng không sau ngày nhận phòng, từ khóa rỗng, giá phòng âm, thiếu số CCCD, khoảng thống kê ngược.
  - `RoomStatDaoTest.testRoomStatWithMultipleBookingsAndServicesDoesNotDuplicateRows`: một phòng có 2 lượt ở, trong đó một lượt dùng 2 dịch vụ. Kết quả đúng 3 ngày và 325.
- **Kết quả: 67/67 test pass** (56 test cũ + 11 test mới), chạy được cả bằng `mvn test` lẫn bằng `run_tests.sh` theo cách javac + JUnitCore.

### Smoke test giao diện (chạy trên các Form Swing thật với dữ liệu JUnit)
| Kịch bản | Kết quả |
|---|---|
| Đăng nhập sai mật khẩu → "Incorrect username and/or password!" | PASS |
| Đăng nhập manager → mở `ManagerHomeFrm` | PASS |
| `RoomStatFrm` 01/04–31/12/2020 → 10 phòng, doanh thu cao nhất 1370.00 | PASS |
| Khoảng ngày ngược → "End date must be after start date!" | PASS |
| `RoomDetailFrm` tổng = 1370.00, khớp số liệu thống kê | PASS |
| `SearchFreeRoomFrm` → 10 phòng trống | PASS |
| `ConfirmFrm` sale-off > tổng → bị từ chối | PASS |
| `ConfirmFrm` hợp lệ → "Booking successfully!", quay về `SellerHomeFrm` | PASS |
| MySQL không chạy: EDT không bị chặn (EDT phản hồi trong khoảng 11ms), hiện dialog "Database Error" | PASS |

## 6b. Kiểm chứng lại ngày 11/12/2026

Các số liệu ở mục 6 (67/67 test, EDT phản hồi khoảng 11 ms) là số tự báo cáo lúc làm Phần 3, không có output lưu lại, và code đã đổi nhiều ở Phần 4. Đã chạy lại trên code hiện tại (sau khi gộp `origin/main`):

- Unit test: **OK (81 tests)**.
- Smoke test trên giao diện thật: **16/16 đạt** (15 kịch bản trong một lần chạy, kịch bản MySQL không chạy chạy riêng).
- Độ trễ EDT khi MySQL không chạy: chậm nhất **98 ms** trong 101 lần thăm dò (không phải 11 ms).

Log, ảnh chụp, đối chiếu CSDL và cách chạy lại nằm trong `docs/smoke-test/`.

---

## 7. Danh sách file thay đổi

- **Mới:**
  - `src/dao/ConnectionPool.java`, `src/dao/DataAccessException.java`
  - `src/service/*.java` (6 file)
  - `src/view/common/BackgroundTask.java`
  - `src/test/unit/ConnectionPoolTest.java`, `src/test/unit/ServiceTest.java`
  - `resources/logback.xml`
  - `lib/HikariCP-5.1.0.jar`, `lib/slf4j-api-2.0.16.jar`, `lib/logback-classic-1.5.12.jar`, `lib/logback-core-1.5.12.jar`
- **Sửa:**
  - `src/dao/*.java` (7 file)
  - 9 Form trong `src/view/`
  - `src/test/unit/DaoTestSupport.java`, `UserDaoTest.java`, `RoomStatDaoTest.java`
  - `sql/hotel_schema.sql`, `pom.xml`, `.classpath`, `.gitignore`, `README.md`
  - `run_app.sh`, `run_app.bat`, `run_tests.sh`, `run_tests.bat`
