# Phần mềm Quản lý Đặt phòng Khách sạn (Hotel Management System)

Dự án Java (Swing + JDBC + MySQL + JUnit 4) được xây dựng theo Case Study **Mục 9.5: Case Study cho Pha Cài đặt** (trang 178–224) và thiết kế **Mục 8.5** (trang 134–149) trong giáo trình *Nhập môn Công nghệ phần mềm — PTIT (2020)*.

---

## 1. Cấu trúc thư mục dự án

Tổ chức theo đúng **Hình 9.5 (trang 179)** của giáo trình, đồng thời bổ sung đầy đủ các màn hình giao diện bài tập sinh viên (`view.booking`, `view.stat.room`), JUnit test còn thiếu (`ClientDaoTest`, `BillDaoTest`) và script CSDL:

```text
cnpm/
├── pom.xml                          # Cấu hình Maven (Java 8, MySQL Connector/J, JUnit 4)
├── .project / .classpath            # Metadata import trực tiếp vào Eclipse
├── config/
│   └── db.properties                # Cấu hình kết nối MySQL (URL, user, password, db.pool.*)
├── resources/
│   └── logback.xml                  # Cấu hình logging (console + logs/hotel.log)
├── docs/
│   └── BlackboxTestCases.md         # Kế hoạch & kịch bản kiểm thử hộp đen (Mục 9.5.3)
├── sql/
│   ├── hotel_schema.sql             # Tạo database `hotel` và 9 bảng theo Hình 8.10
│   ├── hotel_data_junit.sql         # Bộ dữ liệu chuẩn khớp 100% các JUnit test (Mục 9.5.2)
│   └── hotel_data_blackbox.sql      # Bộ dữ liệu mẫu cho kiểm thử hộp đen (Mục 9.5.3)
└── src/
    ├── model/                       # 10 lớp thực thể (Entity)
    │   ├── Hotel.java
    │   ├── Room.java
    │   ├── RoomStat.java
    │   ├── User.java
    │   ├── Client.java
    │   ├── Service.java
    │   ├── UsedService.java
    │   ├── BookedRoom.java
    │   ├── Booking.java
    │   └── Bill.java
    ├── dao/                         # Lớp truy cập dữ liệu (DAO)
    │   ├── DAO.java                 # Lớp cha: lấy connection từ pool, transaction theo thread
    │   ├── ConnectionPool.java      # HikariCP connection pool
    │   ├── DataAccessException.java # Lỗi CSDL (phân biệt với "không có dữ liệu")
    │   ├── UserDAO.java
    │   ├── RoomDAO.java
    │   ├── ClientDAO.java
    │   ├── BookingDAO.java
    │   ├── RoomStatDAO.java
    │   └── BillDAO.java
    ├── service/                     # Tầng nghiệp vụ giữa View và DAO
    │   ├── BusinessException.java   # Vi phạm quy tắc nghiệp vụ (hiển thị cho người dùng)
    │   ├── UserService.java
    │   ├── RoomService.java
    │   ├── ClientService.java
    │   ├── BookingService.java
    │   └── StatService.java
    ├── view/
    │   ├── common/BackgroundTask.java # Chạy service bằng SwingWorker, không chặn EDT
    │   ├── user/                    # Giao diện đăng nhập & trang chủ theo vai trò
    │   │   ├── LoginFrm.java        # (Main class khởi chạy ứng dụng)
    │   │   ├── ManagerHomeFrm.java
    │   │   └── SellerHomeFrm.java
    │   ├── room/                    # Modul 1: Sửa thông tin phòng
    │   │   ├── ManageRoomFrm.java
    │   │   ├── SearchRoomFrm.java
    │   │   └── EditRoomFrm.java
    │   ├── booking/                 # Modul 2: Đặt phòng (đã hoàn thiện bài tập giao diện)
    │   │   ├── SearchFreeRoomFrm.java
    │   │   ├── SearchClientFrm.java
    │   │   ├── AddClientFrm.java
    │   │   └── ConfirmFrm.java
    │   └── stat/room/               # Modul 3: Thống kê phòng theo doanh thu
    │       ├── SelectStatFrm.java
    │       ├── RoomStatFrm.java
    │       └── RoomDetailFrm.java
    └── test/unit/                   # 5 lớp kiểm thử đơn vị JUnit 4
        ├── RoomDaoTest.java
        ├── ClientDaoTest.java
        ├── BookingDaoTest.java
        ├── RoomStatDaoTest.java
        └── BillDaoTest.java
```

---

## 2. Các điểm đã hoàn thiện & sửa lỗi so với bản in giáo trình

1. **`UserDAO.checkLogin()`**: Sửa câu SQL từ `SELECT position ...` thành `SELECT id, name, position ...` và gán đầy đủ `user.setId(...)`, `user.setName(...)`, `user.setPosition(...)` (bản in giáo trình bị thiếu cột `id`, `name` nên gọi `rs.getString("name")` sẽ lỗi).
2. **`LoginFrm`**: Bổ sung các import bị thiếu (`Box`, `BoxLayout`, `Component`, `Dimension`) và truyền tham số `user` khi khởi tạo `ManagerHomeFrm(user)` và `SellerHomeFrm(user)`.
3. **`RoomDAO.updateRoom()`**: Trả về `affectedRows > 0` thay vì luôn trả về `true`, giúp kiểm thử trường hợp phòng chưa tồn tại trong CSDL chính xác.
4. **`BookingDAO.addBooking()`**: Tự động phát hiện transaction bên ngoài (`!con.getAutoCommit()`), nhờ vậy vừa **commit thật** khi chạy ứng dụng Swing, vừa **rollback sạch** khi chạy JUnit mà không cần comment/uncomment `con.commit()` thủ công như giáo trình.
5. **Hoàn thiện toàn bộ các lớp tầng giao diện bài tập sinh viên**: `SellerHomeFrm`, `SearchFreeRoomFrm`, `SearchClientFrm`, `AddClientFrm`, `ConfirmFrm`, `SelectStatFrm`, `RoomStatFrm`, `RoomDetailFrm`.
6. **Hoàn thiện đầy đủ các lớp Model & Test trong Hình 9.5**: `Hotel`, `Service`, `UsedService`, `Bill`, `BookedRoom`, `Booking`, `Client`, `RoomStat`, `BillDAO`, `ClientDaoTest`, `BillDaoTest`.
7. **Kiến trúc & hiệu năng**:
   - Bỏ `static Connection con`; mỗi thao tác DAO mượn connection từ **HikariCP** và trả lại bằng `try-with-resources`. Nhiều thao tác cần chung transaction dùng `DAO.beginTransaction()` / `commitTransaction()` / `rollbackTransaction()` (gắn theo thread).
   - Logging bằng **SLF4J + Logback**; DAO ném `DataAccessException` khi lỗi CSDL thay vì `printStackTrace()` rồi trả về `false`/danh sách rỗng.
   - Tầng `service/` chứa quy tắc nghiệp vụ; các Form gọi service qua `SwingWorker` (`BackgroundTask`) nên giao diện không bị đơ khi truy vấn.
   - `RoomStatDAO` dùng `LEFT JOIN` + `GROUP BY` thay cho subquery tương quan; thêm index `idx_bookedroom_room_dates`, `idx_room_name`, `idx_client_name` trong `hotel_schema.sql` (CSDL cũ cần chạy lại `init_db`).

---

## 3. Hướng dẫn cài đặt và chạy

### Môi trường đã cài đặt sẵn trên máy
- **Eclipse Temurin JDK 17**: `C:\Users\OS\tools\jdk-17` (`JAVA_HOME`)
- **Apache Maven 3.9.16**: `C:\Users\OS\tools\maven` (`MAVEN_HOME`)
- **MySQL 8.4.11 Community Server**: `C:\Users\OS\tools\mysql` (`MYSQL_HOME`, cổng `3306`, user `root`, mật khẩu rỗng)
- Thư viện JAR cho Eclipse/IDE đã chép sẵn trong `lib/` (`mysql-connector-j-8.4.0.jar`, `HikariCP-5.1.0.jar`, `slf4j-api-2.0.16.jar`, `logback-classic-1.5.12.jar`, `logback-core-1.5.12.jar`, `junit-4.13.2.jar`, `hamcrest-core-1.3.jar`).

### Chạy nhanh bằng file `.bat`
1. **Khởi động MySQL Server** (nếu chưa chạy): double-click `start_mysql.bat` (dừng bằng `stop_mysql.bat`).
2. **Nạp dữ liệu mẫu**:
   - Chạy `init_db_junit.bat` để nạp dữ liệu kiểm thử đơn vị (khớp 33/33 JUnit tests).
   - Chạy `init_db_blackbox.bat` để nạp dữ liệu kiểm thử hộp đen theo trang 217–224.
3. **Chạy ứng dụng giao diện Swing**: double-click `run_app.bat` (hoặc `mvn compile exec:java`).
4. **Chạy kiểm thử đơn vị JUnit 4**: double-click `run_tests.bat` (hoặc `mvn test`).

### Chạy trên Eclipse / IntelliJ IDEA / VS Code
- Import thư mục `d:\An_Documents\cnpm` (Maven Project hoặc Existing Eclipse Project) và run file `src/view/user/LoginFrm.java`.
- **Tài khoản mẫu:**
  - Quản lý (Manager): `manager` / `manager` → Modul **Sửa thông tin phòng** & **Thống kê phòng theo doanh thu**
  - Nhân viên bán hàng (Seller): `seller` / `seller` → Modul **Đặt phòng**
