# Hướng Dẫn Từng Bước Thực Hiện Case Study Theo Giáo Trình CNPM PTIT (Trang 178–224)

Tài liệu này hướng dẫn chi tiết cách thực hiện đầy đủ các bước trong mục **9.5 Case Study cho Pha Cài đặt** (*trang 178–224*, giáo trình *Nhập môn Công nghệ phần mềm — PTIT 2020*) trên chính project đã khởi tạo tại `d:\An_Documents\cnpm`, đồng thời tóm tắt lộ trình áp dụng cho **Bài tập dự án (Chương 6 → Chương 11)**.

```mermaid
flowchart LR
    B0["Bước 0: Chuẩn bị & Khởi động môi trường"] --> B1["Bước 1: Tổ chức thư mục & CSDL"]
    B1 --> B2["Bước 2: Code Modul 1 (Sửa phòng)"]
    B2 --> B3["Bước 3: Code Modul 2 (Đặt phòng)"]
    B3 --> B4["Bước 4: Code Modul 3 (Thống kê phòng)"]
    B4 --> B5["Bước 5: Kiểm thử đơn vị (JUnit 4)"]
    B5 --> B6["Bước 6: Kiểm thử chức năng (Blackbox)"]
```

---

## Bước 0: Chuẩn bị & Khởi động môi trường trên máy

Toàn bộ công cụ cần thiết đã được cài đặt sẵn trong `C:\Users\OS\tools\`:
- **JDK 17**: `C:\Users\OS\tools\jdk-17` (`JAVA_HOME`)
- **Apache Maven 3.9.16**: `C:\Users\OS\tools\maven` (`MAVEN_HOME`)
- **MySQL 8.4.11 Server**: `C:\Users\OS\tools\mysql` (`MYSQL_HOME`, cổng `3306`, user `root`, mật khẩu rỗng)

### Checklist thao tác trước khi bắt đầu
1. **Khởi động MySQL Server**: Chạy file [start_mysql.bat](file:///d:/An_Documents/cnpm/start_mysql.bat) (cửa sổ MySQL sẽ chạy thu nhỏ trên thanh tác vụ).
   - *Lưu ý*: Sau mỗi lần khởi động lại máy hoặc khởi động lại phiên làm việc, cần chạy lại `start_mysql.bat` trước khi chạy app/test. Khi dùng xong có thể tắt bằng [stop_mysql.bat](file:///d:/An_Documents/cnpm/stop_mysql.bat).
2. **Kiểm tra cấu hình kết nối CSDL** trong [db.properties](file:///d:/An_Documents/cnpm/config/db.properties):
   ```properties
   db.url=jdbc:mysql://localhost:3306/hotel?autoReconnect=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Ho_Chi_Minh
   db.driver=com.mysql.cj.jdbc.Driver
   db.user=root
   db.password=
   ```
3. **Mở project trong IDE (tùy chọn nếu muốn tự gõ / debug)**:
   - **Eclipse**: `File → Import → Existing Projects into Workspace` → chọn `d:\An_Documents\cnpm` (đã có sẵn [.project](file:///d:/An_Documents/cnpm/.project), [.classpath](file:///d:/An_Documents/cnpm/.classpath) và thư mục `lib/`).
   - **IntelliJ IDEA / VS Code**: `Open Folder` → chọn `d:\An_Documents\cnpm` (tự nhận [pom.xml](file:///d:/An_Documents/cnpm/pom.xml)).

---

## Bước 1: Tổ chức cấu trúc dự án & Tạo CSDL (Mục 9.5.1a — trang 179–180)

### 1.1. Tổ chức package theo đúng mô hình MVC (Hình 9.5, trang 179)

| Package | Vai trò trong kiến trúc MVC | Các lớp tương ứng trong project |
|---|---|---|
| `model` | Tầng thực thể (Entity) | `Hotel`, `Room`, `RoomStat`, `User`, `Client`, `Service`, `UsedService`, `BookedRoom`, `Booking`, `Bill` |
| `dao` | Tầng điều khiển / truy cập CSDL (DAO) | `DAO`, `UserDAO`, `RoomDAO`, `ClientDAO`, `BookingDAO`, `RoomStatDAO`, `BillDAO` |
| `view.user` | Tầng biên — Đăng nhập & Trang chủ | `LoginFrm`, `ManagerHomeFrm`, `SellerHomeFrm` |
| `view.room` | Tầng biên — Quản lý & Sửa phòng | `ManageRoomFrm`, `SearchRoomFrm`, `EditRoomFrm` |
| `view.booking` | Tầng biên — Đặt phòng *(bài tập SV)* | `SearchFreeRoomFrm`, `SearchClientFrm`, `AddClientFrm`, `ConfirmFrm` |
| `view.stat.room` | Tầng biên — Thống kê phòng *(bài tập SV)* | `SelectStatFrm`, `RoomStatFrm`, `RoomDetailFrm` |
| `test.unit` | Kiểm thử đơn vị JUnit 4 | `RoomDaoTest`, `ClientDaoTest`, `BookingDaoTest`, `RoomStatDaoTest`, `BillDaoTest` |

### 1.2. Tạo cơ sở dữ liệu MySQL (theo Hình 8.10, trang 136)
1. Mở [hotel_schema.sql](file:///d:/An_Documents/cnpm/sql/hotel_schema.sql) để xem cấu trúc 9 bảng (`tblHotel`, `tblRoom`, `tblUser`, `tblClient`, `tblBooking`, `tblBookedRoom`, `tblService`, `tblUsedService`, `tblBill`) và đầy đủ khóa ngoại (`FOREIGN KEY`).
2. Nạp schema + dữ liệu mẫu vào MySQL bằng 1 trong 2 cách:
   - Chạy [init_db_junit.bat](file:///d:/An_Documents/cnpm/init_db_junit.bat) *(dùng cho bước JUnit Test)*.
   - Hoặc chạy dòng lệnh:
     ```powershell
     cmd /c '"C:\Users\OS\tools\mysql\bin\mysql.exe" -u root --default-character-set=utf8mb4 < d:\An_Documents\cnpm\sql\hotel_schema.sql'
     ```
3. Kiểm tra lớp kết nối dùng chung [DAO.java](file:///d:/An_Documents/cnpm/src/dao/DAO.java): sử dụng biến tĩnh `public static Connection con;` để toàn bộ các lớp DAO dùng chung 1 kết nối JDBC (đặc biệt quan trọng để JUnit có thể dùng chung 1 transaction và `rollback()`).

---

## Bước 2: Cài đặt Modul 1 — Sửa thông tin phòng (Mục 9.5.1b — trang 180–193)

Thực hiện đúng thứ tự từ dưới lên: **Model → DAO → View**.

1. **Tầng Model**:
   - Tạo [Room.java](file:///d:/An_Documents/cnpm/src/model/Room.java) (`id`, `name`, `type`, `price`, `des`) và [User.java](file:///d:/An_Documents/cnpm/src/model/User.java) (`id`, `username`, `password`, `name`, `position`), đều `implements Serializable`.
2. **Tầng DAO**:
   - [UserDAO.java](file:///d:/An_Documents/cnpm/src/dao/UserDAO.java): viết `checkLogin(User user)`.
   - [RoomDAO.java](file:///d:/An_Documents/cnpm/src/dao/RoomDAO.java): viết `searchRoom(String key)` và `updateRoom(Room rm)`.
3. **Tầng View**:
   - [LoginFrm.java](file:///d:/An_Documents/cnpm/src/view/user/LoginFrm.java): màn hình đăng nhập, điều hướng theo `position` (`manager` → `ManagerHomeFrm`, `seller` → `SellerHomeFrm`).
   - [ManagerHomeFrm.java](file:///d:/An_Documents/cnpm/src/view/user/ManagerHomeFrm.java): trang chủ Quản lý với 3 nút (*Hotel management*, *Room management*, *View statistic*).
   - [ManageRoomFrm.java](file:///d:/An_Documents/cnpm/src/view/room/ManageRoomFrm.java): menu quản lý phòng (*Add room*, *Edit room*, *Delete room*).
   - [SearchRoomFrm.java](file:///d:/An_Documents/cnpm/src/view/room/SearchRoomFrm.java): tìm phòng theo từ khóa, hiển thị lên `JTable`, click dòng mở `EditRoomFrm`.
   - [EditRoomFrm.java](file:///d:/An_Documents/cnpm/src/view/room/EditRoomFrm.java): hiển thị thông tin phòng (`ID` không cho sửa), sửa & bấm `Update` để lưu xuống CSDL.

> [!IMPORTANT]
> **Các lỗi trong bản in giáo trình cần lưu ý khi tự code lại:**
> 1. `UserDAO.checkLogin()` (trang 183): sách chỉ `SELECT position` nhưng lại gọi `rs.getString("name")` → **phải sửa** thành `SELECT id, name, position` và set đủ `id`, `name`, `position`.
> 2. `LoginFrm.java` (trang 184–186): thiếu import `Box`, `BoxLayout`, `Component`, `Dimension`; gọi `new ManagerHomeFrm()` thiếu tham số `user` → **phải sửa** thành `new ManagerHomeFrm(user)` và `new SellerHomeFrm(user)`.
> 3. `RoomDAO.updateRoom()` (trang 184): luôn `return true` kể cả khi ID phòng không tồn tại → **phải sửa** thành `return ps.executeUpdate() > 0;`.

---

## Bước 3: Cài đặt Modul 2 — Đặt phòng khách sạn (Mục 9.5.1c — trang 194–197)

Trong giáo trình, phần này chỉ in tầng DAO và giao tầng View làm bài tập cho sinh viên. Quy trình đầy đủ:

1. **Tầng Model**:
   - [Client.java](file:///d:/An_Documents/cnpm/src/model/Client.java), [BookedRoom.java](file:///d:/An_Documents/cnpm/src/model/BookedRoom.java), [Booking.java](file:///d:/An_Documents/cnpm/src/model/Booking.java).
   - Lưu ý khởi tạo sẵn `this.bookedRoom = new ArrayList<BookedRoom>();` trong constructor của `Booking` để tránh `NullPointerException`.
2. **Tầng DAO**:
   - Bổ sung `searchFreeRoom(Date checkin, Date checkout)` vào [RoomDAO.java](file:///d:/An_Documents/cnpm/src/dao/RoomDAO.java) với điều kiện phòng không trùng lịch: `id NOT IN (SELECT idroom FROM tblBookedRoom WHERE checkout > ? AND checkin < ?)`.
   - Tạo [ClientDAO.java](file:///d:/An_Documents/cnpm/src/dao/ClientDAO.java): `searchClient(String key)` và `addClient(Client client)` (dùng `Statement.RETURN_GENERATED_KEYS` để lấy ID tự tăng).
   - Tạo [BookingDAO.java](file:///d:/An_Documents/cnpm/src/dao/BookingDAO.java): `addBooking(Booking b)` xử lý trong **1 Transaction duy nhất**:
     1. Tắt auto-commit (`setAutoCommit(false)`).
     2. Chèn vào `tblBooking`, lấy `idbooking` sinh ra.
     3. Với từng phòng trong `bookedRoom`, kiểm tra lại phòng còn trống hay không; nếu bị trùng → `rollback()` và trả về `false`; nếu trống → chèn vào `tblBookedRoom`.
     4. Commit khi chạy thật (và giữ nguyên chưa commit nếu đang nằm trong transaction của JUnit để JUnit `rollback()`).
3. **Tầng View *(bài tập sinh viên — đã hoàn thiện theo Hình 8.13 & trang 220–221)***:
   - [SellerHomeFrm.java](file:///d:/An_Documents/cnpm/src/view/user/SellerHomeFrm.java) → [SearchFreeRoomFrm.java](file:///d:/An_Documents/cnpm/src/view/booking/SearchFreeRoomFrm.java) → [SearchClientFrm.java](file:///d:/An_Documents/cnpm/src/view/booking/SearchClientFrm.java) *(hoặc thêm mới qua [AddClientFrm.java](file:///d:/An_Documents/cnpm/src/view/booking/AddClientFrm.java))* → [ConfirmFrm.java](file:///d:/An_Documents/cnpm/src/view/booking/ConfirmFrm.java).

---

## Bước 4: Cài đặt Modul 3 — Xem thống kê phòng theo doanh thu (Mục 9.5.1d — trang 198–200)

1. **Tầng Model**:
   - [RoomStat.java](file:///d:/An_Documents/cnpm/src/model/RoomStat.java) kế thừa `Room`, bổ sung `totalDay`, `totalIncome`, `fillRate`.
   - Cài đặt phương thức tính số ngày ở `BookedRoom.getTotalDay()` và tổng tiền `BookedRoom.getTotal()`, `Booking.getTotal()`.
2. **Tầng DAO**:
   - [RoomStatDAO.java](file:///d:/An_Documents/cnpm/src/dao/RoomStatDAO.java): `getRoomStat(Date startDate, Date endDate)` sử dụng `DATEDIFF(LEAST(checkout, endDate), GREATEST(checkin, startDate))` để cắt đúng phần ngày ở giao với khoảng thống kê, lọc `ischeckin = 1`, sắp xếp giảm dần theo doanh thu và số ngày.
   - Bổ sung `getBookingOfRoom(int idroom, Date startDate, Date endDate)` vào [BookingDAO.java](file:///d:/An_Documents/cnpm/src/dao/BookingDAO.java) để xem chi tiết từng lần khách thuê của 1 phòng.
   - Hoàn thiện thêm [BillDAO.java](file:///d:/An_Documents/cnpm/src/dao/BillDAO.java) cho đủ bộ 7 lớp DAO của Hình 9.5.
3. **Tầng View *(bài tập sinh viên — đã hoàn thiện theo Hình 8.15 & trang 223–224)***:
   - `ManagerHomeFrm` → [SelectStatFrm.java](file:///d:/An_Documents/cnpm/src/view/stat/room/SelectStatFrm.java) *(chọn đối tượng `Room`, kiểu `By revenue`)* → [RoomStatFrm.java](file:///d:/An_Documents/cnpm/src/view/stat/room/RoomStatFrm.java) → click 1 phòng mở [RoomDetailFrm.java](file:///d:/An_Documents/cnpm/src/view/stat/room/RoomDetailFrm.java).

### Biên dịch kiểm tra sau khi hoàn tất cả 3 Modul
```powershell
cd d:\An_Documents\cnpm
mvn compile
```
Kết quả mong đợi: `BUILD SUCCESS` (35 file biên dịch không lỗi).

---

## Bước 5: Kiểm thử đơn vị — JUnit 4 Test (Mục 9.5.2 — trang 200–216)

### 5.1. Lập kế hoạch kiểm thử đơn vị (trang 200–201)
Mỗi phương thức DAO phải có cả **test case chuẩn (standard)** và **test case ngoại lệ (exception)**:

| Lớp test | Phương thức DAO kiểm thử | Số test case |
|---|---|---:|
| [RoomDaoTest.java](file:///d:/An_Documents/cnpm/src/test/unit/RoomDaoTest.java) | `searchRoom()`, `updateRoom()`, `searchFreeRoom()` | 12 |
| [ClientDaoTest.java](file:///d:/An_Documents/cnpm/src/test/unit/ClientDaoTest.java) | `searchClient()`, `addClient()` | 3 |
| [BookingDaoTest.java](file:///d:/An_Documents/cnpm/src/test/unit/BookingDaoTest.java) | `addBooking()`, `getBookingOfRoom()` | 12 |
| [RoomStatDaoTest.java](file:///d:/An_Documents/cnpm/src/test/unit/RoomStatDaoTest.java) | `getRoomStat()` | 3 |
| [BillDaoTest.java](file:///d:/An_Documents/cnpm/src/test/unit/BillDaoTest.java) | `getBillByBooking()`, `addBill()` | 3 |
| **Tổng cộng** | | **33** |

### 5.2. Nguyên tắc bắt buộc khi viết JUnit cho hàm ghi CSDL (`INSERT`/`UPDATE`/`DELETE`)
Mọi test làm thay đổi CSDL (`testUpdateRoom`, `testAddClient`, `testAddBooking*`, `testAddBill`) phải bọc trong Transaction Rollback để giữ CSDL sạch như ban đầu:
```java
Connection con = DAO.con;
try {
    con.setAutoCommit(false);
    // Thực thi DAO & Assert kết quả
} finally {
    if (con != null && !con.getAutoCommit()) {
        con.rollback();
        con.setAutoCommit(true);
    }
}
```

### 5.3. Thực hiện chạy JUnit Test
1. Đảm bảo MySQL đang chạy (`start_mysql.bat`).
2. Nạp bộ dữ liệu chuẩn JUnit bằng cách chạy [init_db_junit.bat](file:///d:/An_Documents/cnpm/init_db_junit.bat) *(gồm 10 phòng `101`–`205`, khách `Pierre`, `Tom`, các lượt đặt phòng khớp chính xác các con số `400`, `950`, `570`, `380`, `1350`, `1200`, `1050`, `600` trong sách)*.
3. Chạy [run_tests.bat](file:///d:/An_Documents/cnpm/run_tests.bat) hoặc chạy lệnh:
   ```powershell
   cd d:\An_Documents\cnpm
   mvn test
   ```
4. **Kết quả đạt yêu cầu**: `Tests run: 33, Failures: 0, Errors: 0, Skipped: 0 — BUILD SUCCESS`.

---

## Bước 6: Kiểm thử chức năng — Blackbox Test (Mục 9.5.3 — trang 216–224)

### 6.1. Nạp dữ liệu kiểm thử hộp đen & Mở ứng dụng
1. Chạy [init_db_blackbox.bat](file:///d:/An_Documents/cnpm/init_db_blackbox.bat) để nạp đúng các bảng mẫu trong giáo trình (trang 217–223): khách sạn `Metropole`, 6 phòng `101`–`203`, 4 khách hàng Việt Nam (`Lê Văn An`, `Trần Tiến Anh`, `Cao Thanh Thanh`, `Hoàng Thị Luyến`).
2. Chạy [run_app.bat](file:///d:/An_Documents/cnpm/run_app.bat) để mở cửa sổ `Login`.

### 6.2. Thực hành 3 Kịch bản chuẩn & Đối chiếu CSDL

#### Kịch bản 1 — Sửa thông tin phòng (trang 217–218)
1. Đăng nhập: `username = manager`, `password = manager` → bấm **Login**.
2. Tại `Manager's home`, bấm **Room management** → bấm **Edit room**.
3. Tại `Search room to edit`, nhập từ khóa `2` → bấm **Search** → bảng hiện các phòng có chứa số `2` (`102`, `201`, `202`, `203`).
4. Click vào dòng phòng `102` → `Edit a room` hiện ra (`Room ID = 2` bị khóa không sửa được).
5. Đổi `Price` từ `1000` thành `1200` → bấm **Update** → thông báo `The room is successfully updated!` → bấm **OK** quay về `Manager's home`.
6. **Kiểm tra CSDL sau test**:
   ```powershell
   mysql -u root hotel -e "SELECT id, name, type, price, des FROM tblRoom;"
   ```
   Xác nhận chỉ dòng phòng `102` đổi giá thành `1200`, các bảng khác không đổi.

#### Kịch bản 2 — Đặt phòng (trang 219–221)
1. Đăng nhập: `username = seller`, `password = seller` → bấm **Book room**.
2. Nhập `Check-in = 30/04/2020`, `Check-out = 01/05/2020` → bấm **Search** → hiện đúng 2 phòng trống là `201` và `202`.
3. Click chọn phòng `202` → mở màn hình `Search client`.
4. Nhập từ khóa `An` → bấm **Search** → hiện 3 khách hàng (`Lê Văn An`, `Trần Tiến Anh`, `Cao Thanh Thanh`).
5. Click chọn dòng `Lê Văn An` → màn hình `Confirm booking` hiển thị thông tin khách + phòng `202` (`30/04/2020` – `01/05/2020`, giá `1000`).
6. Bấm **Confirm** → thông báo `Booking successfully!` → bấm **OK** quay về `Seller's home`.
7. **Kiểm tra CSDL sau test**:
   ```powershell
   mysql -u root hotel -e "SELECT * FROM tblBooking; SELECT * FROM tblBookedRoom;"
   ```
   Xác nhận đã thêm 1 dòng mới ở `tblBooking` (`idclient = 1`) và 1 dòng mới ở `tblBookedRoom` (`idroom = 5`, `2020-04-30` → `2020-05-01`).

#### Kịch bản 3 — Thống kê phòng theo doanh thu (trang 222–224)
> [!TIP]
> Trong `hotel_data_blackbox.sql`, các lượt đặt tháng 4–5/2020 có `ischeckin = 0` (chưa nhận phòng). Để thử kịch bản thống kê có doanh thu tháng 5/2020, bạn có thể chạy [init_db_junit.bat](file:///d:/An_Documents/cnpm/init_db_junit.bat) (đã có `ischeckin = 1` cho tháng 4–6/2020) hoặc cập nhật `ischeckin = 1` cho các lượt đã check-in trước khi test.

1. Đăng nhập `manager` / `manager` → bấm **View statistic**.
2. Chọn `Statistic object = Room` → danh sách kiểu thống kê tự cập nhật thành *By revenue*, *By occupied days*, *By fill rate*.
3. Chọn `Statistic type = By revenue` → bấm **View statistic**.
4. Nhập `Start date = 01/05/2020`, `End date = 30/05/2020` → bấm **View** → kiểm tra danh sách phòng sắp xếp giảm dần theo doanh thu và số ngày.
5. Click vào dòng phòng đứng đầu (ví dụ `101`) → `Room detail statistic` hiển thị chi tiết từng lượt khách thuê và dòng `Total`.
6. Bấm **OK** → quay về `Manager's home`. CSDL không thay đổi gì sau khi test.

> Xem thêm danh sách đầy đủ 11 trường hợp kiểm thử hộp đen (chuẩn & ngoại lệ) tại [BlackboxTestCases.md](file:///d:/An_Documents/cnpm/docs/BlackboxTestCases.md).

---

## Phụ lục: Áp dụng quy trình PDF cho Bài tập Dự án (Chương 6 → Chương 11)

Nếu bạn cần làm **đồ án / bài tập lớn** cho một đề tài mới trong **Chương 11** (ví dụ: *11.1 Quản lý rạp chiếu phim*, *11.2 Quản lý đăng ký tín chỉ*, *11.3 Quản lý thư viện*, v.v.), hãy lặp lại đúng 4 pha trong giáo trình:

| Pha | Mục mẫu trong PDF | Sản phẩm cần hoàn thành |
|---|---|---|
| **1. Xác định yêu cầu** | Mục 6.10 *(tr. 75–91)* | Mô tả bài toán bằng ngôn ngữ tự nhiên; Biểu đồ Use Case tổng quan; Phân rã chi tiết các Use Case |
| **2. Phân tích hướng đối tượng** | Mục 7.8 *(tr. 103–119)* | Kịch bản (Scenario chuẩn & ngoại lệ); Trích danh từ & Biểu đồ lớp thực thể; Phân tích chi tiết từng modul (trích lớp MVC + Biểu đồ tuần tự phân tích) |
| **3. Thiết kế** | Mục 8.5 *(tr. 134–149)* | Biểu đồ lớp thực thể thiết kế (có kiểu dữ liệu, quan hệ thành phần); Biểu đồ thiết kế CSDL (ERD); Thiết kế tĩnh & động (Class Diagram + Sequence Diagram) cho từng modul |
| **4. Cài đặt & Kiểm thử** | Mục 9.5 *(tr. 178–224)* | Cấu trúc thư mục chuẩn Hình 9.5; Code Model → DAO → View; Lập kế hoạch & viết JUnit Test (`test.unit`); Lập kế hoạch & chạy Blackbox Test |
