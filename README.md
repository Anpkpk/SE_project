<div align="center">

# Phần Mềm Quản Lý Đặt Phòng Khách Sạn
### Hotel Management System

Ứng dụng desktop quản lý vận hành khách sạn xây dựng bằng **Java 17 LTS**, **Swing + FlatLaf**, **HikariCP** và **MySQL 8 (InnoDB)** theo kiến trúc phân tầng **4 lớp** (`View → Service → DAO → Model`).

<p>
  <img src="https://img.shields.io/badge/Java-17%20LTS-ED8B00?style=flat-square&logo=openjdk&logoColor=white" alt="Java 17 LTS">
  <img src="https://img.shields.io/badge/UI-Swing%20%2B%20FlatLaf-4A90E2?style=flat-square" alt="Swing + FlatLaf">
  <img src="https://img.shields.io/badge/Database-MySQL%208%20(InnoDB)-4479A1?style=flat-square&logo=mysql&logoColor=white" alt="MySQL 8">
  <img src="https://img.shields.io/badge/Pool-HikariCP-2ECC71?style=flat-square" alt="HikariCP">
  <img src="https://img.shields.io/badge/Build-Maven-C71A36?style=flat-square&logo=apachemaven&logoColor=white" alt="Maven">
  <img src="https://img.shields.io/badge/Tests-81%20Unit%20%2B%2016%20Smoke-2EA44F?style=flat-square" alt="Tests">
</p>

<p>
  <a href="#tổng-quan">Tổng quan</a> &nbsp;&middot;&nbsp;
  <a href="#kiến-trúc-hệ-thống">Kiến trúc</a> &nbsp;&middot;&nbsp;
  <a href="#tính-năng">Tính năng</a> &nbsp;&middot;&nbsp;
  <a href="#cài-đặt">Cài đặt</a> &nbsp;&middot;&nbsp;
  <a href="#sử-dụng">Sử dụng</a> &nbsp;&middot;&nbsp;
  <a href="#cấu-trúc-dự-án">Cấu trúc</a> &nbsp;&middot;&nbsp;
  <a href="#chi-tiết-các-tầng--nguyên-lý">Nguyên lý</a> &nbsp;&middot;&nbsp;
  <a href="#cấu-hình">Cấu hình</a> &nbsp;&middot;&nbsp;
  <a href="#kiểm-thử--chất-lượng">Kiểm thử</a> &nbsp;&middot;&nbsp;
  <a href="#báo-cáo--tài-liệu">Tài liệu</a> &nbsp;&middot;&nbsp;
  <a href="#xử-lý-sự-cố">Sự cố</a>
</p>

</div>

---

## Tổng quan

**Phần mềm Quản lý Đặt phòng Khách sạn** số hóa toàn bộ quy trình vận hành nội bộ — từ quản lý danh mục khách sạn, phòng, dịch vụ cho tới đặt nhiều phòng, lễ tân (nhận phòng, ghi nhận dịch vụ, hủy đơn, thanh toán nhiều đợt) và hệ thống báo cáo thống kê doanh thu đa chiều kèm biểu đồ.

Hệ thống tập trung giải quyết các bài toán cốt lõi trong thực tế:

- **Chống đặt trùng & chống bế tắc (*double-booking* & *deadlock*):** Mô hình khoảng thời gian nửa mở $[t_{\text{in}}, t_{\text{out}})$, giao dịch ACID + Savepoint và khóa bi quan mức dòng theo thứ tự mã phòng tăng dần.
- **Chính xác tuyệt đối về tiền tệ & thống kê:** Sử dụng `BigDecimal` / `DECIMAL(12,2)`, lưu ảnh chụp đơn giá tại thời điểm giao dịch, cắt số ngày theo kỳ và không tính lặp giảm giá hay dịch vụ qua nhiều kỳ.
- **Bảo mật & trải nghiệm hiện đại:** Băm mật khẩu **PBKDF2-HMAC-SHA256** (muối 16 byte, 65.536 vòng lặp), 100% truy vấn tham số hóa, giao diện **FlatLaf** và thực thi CSDL bất đồng bộ qua `SwingWorker`.

---

## Kiến trúc hệ thống

```text
                   Người dùng (Quản lý / Nhân viên)
                                  │
                                  ▼
           ┌──────────────────────────────────────────────┐
           │            1. TẦNG GIAO DIỆN (View)          │
           │  • Java Swing + FlatLaf (Responsive UI)      │
           │  • BackgroundTask (SwingWorker — off EDT)    │
           │  • Thẻ KPI, Biểu đồ cột & DatePicker         │
           └──────────────────────┬───────────────────────┘
                                  │ gọi nghiệp vụ
                                  ▼
           ┌──────────────────────────────────────────────┐
           │           2. TẦNG NGHIỆP VỤ (Service)        │
           │  • Kiểm tra quy tắc & định dạng (Regex)      │
           │  • Điều phối giao dịch & phân loại lỗi       │
           │  • BusinessException vs. DataAccessException │
           └──────────────────────┬───────────────────────┘
                                  │ đọc / ghi dữ liệu
                                  ▼
           ┌──────────────────────────────────────────────┐
           │       3. TẦNG TRUY CẬP DỮ LIỆU (DAO)         │
           │  • HikariCP Connection Pool + ThreadLocal TX │
           │  • PreparedStatement + LIKE Wildcard Escape  │
           │  • SELECT ... FOR UPDATE (chống deadlock)    │
           │  • SLF4J + Logback Logging                   │
           └──────────────────────┬───────────────────────┘
                                  │ JDBC / SQL
                                  ▼
           ┌──────────────────────────────────────────────┐
           │          4. CƠ SỞ DỮ LIỆU (MySQL 8)          │
           │  • 9 bảng quan hệ InnoDB (chuẩn hóa 3NF)     │
           │  • DECIMAL(12,2) + Composite B+ Tree Index   │
           └──────────────────────────────────────────────┘
                     ▲
                     │ dùng chung xuyên suốt 4 tầng
           ┌─────────┴────────────────────────────────────┐
           │            TẦNG THỰC THỂ (Model)             │
           │  • 11 lớp miền nghiệp vụ (đóng gói tính tiền)│
           └──────────────────────────────────────────────┘
```

---

## Tính năng

| Phân hệ | Vai trò | Mô tả chi tiết |
| :--- | :---: | :--- |
| **Đăng nhập & Phân quyền** | Tất cả | Xác thực PBKDF2, tự động nâng cấp mật khẩu cũ, điều hướng theo vai trò (RBAC). |
| **Quản lý Khách sạn** | Quản lý | Xem, thêm, cập nhật tên, địa chỉ, hạng sao (1–5) và mô tả khách sạn. |
| **Quản lý Phòng** `★` | Quản lý | Tìm gần đúng theo tên, thêm, sửa thông tin/đơn giá, chặn xóa phòng đã có lịch sử. |
| **Danh mục Dịch vụ** | Quản lý | Thêm, sửa, xóa dịch vụ đi kèm (đơn vị tính, đơn giá); bảo toàn giá giao dịch cũ. |
| **Đặt phòng nhiều phòng** `★` | Bán hàng | Tìm phòng trống, giỏ nhiều phòng tính tạm tính tức thời, chống trùng lịch & deadlock. |
| **Quản lý Khách hàng** | Bán hàng | Tìm theo tên, thêm mới kèm kiểm tra hợp lệ giấy tờ tùy thân, SĐT và email. |
| **Lễ tân: Check-in & Dịch vụ** | Lễ tân | Tra cứu đơn theo mã/tên/trạng thái; check-in từng phòng hoặc cả đơn; thêm/gỡ dịch vụ. |
| **Hủy đơn đặt phòng** | Lễ tân | Hủy nguyên tử (xóa con → cha) chỉ khi đơn chưa check-in và chưa có hóa đơn. |
| **Trả phòng & Thanh toán** | Lễ tân | Bảng kê chi tiết, hỗ trợ đặt cọc & thanh toán nhiều đợt (Tiền mặt / Thẻ / CK / Ví). |
| **Thống kê Phòng** `★` | Quản lý | Số ngày thuê, doanh thu, tỷ lệ lấp đầy cắt theo kỳ $[S, E)$ và xem chi tiết lượt thuê. |
| **Báo cáo Mở rộng** | Quản lý | 4 báo cáo: Dịch vụ, Khách hàng, Doanh thu tháng/quý/năm, Khách sạn kèm KPI & biểu đồ. |

> [!NOTE]
> Các mục đánh dấu `★` là 3 phân hệ cốt lõi theo giáo trình; các mục còn lại là phần mở rộng nhằm hoàn thiện quy trình vận hành thực tế.

---

## Cài đặt

### Yêu cầu hệ thống

- **JDK 17+** (khuyến nghị Eclipse Temurin 17 LTS)
- **Apache Maven 3.8+** *(hoặc biên dịch trực tiếp bằng `javac`/`java` với thư viện sẵn trong `lib/`)*
- **MySQL Server 8.0+**

### Các bước cài đặt

```bash
# 1. Clone repository
git clone https://github.com/Anpkpk/SE_project.git
cd SE_project

# 2. Cấu hình kết nối MySQL (tạo file local để không ảnh hưởng cấu hình mặc định)
cp config/db.properties config/db.local.properties
# Chỉnh sửa db.url, db.user, db.password trong config/db.local.properties

# 3. Khởi tạo cơ sở dữ liệu (Linux / macOS)
./init_db.sh junit        # Bộ dữ liệu cho 81 Unit Tests (mặc định)
# ./init_db.sh blackbox   # Hoặc bộ dữ liệu mẫu cho demo / kiểm thử hộp đen
```

<details>
<summary><strong>Hướng dẫn nhanh cho Windows (.bat)</strong></summary>

```bat
start_mysql.bat          :: Khởi động MySQL Server (nếu dùng bản portable)
init_db_junit.bat        :: Nạp dữ liệu kiểm thử đơn vị
init_db_blackbox.bat     :: Hoặc nạp dữ liệu demo / kiểm thử hộp đen
```

</details>

### Thư viện chính

| Thư viện | Vai trò |
| :--- | :--- |
| `flatlaf` | Giao diện desktop phẳng, hiện đại cho Java Swing |
| `mysql-connector-j` | Trình điều khiển JDBC kết nối MySQL 8 |
| `HikariCP` | Connection Pool hiệu năng cao, quản lý tái sử dụng kết nối |
| `slf4j-api` & `logback-classic` | Ghi nhật ký hệ thống ra console và `logs/hotel.log` |
| `junit` (JUnit 4) | Khung kiểm thử đơn vị tự động |

---

## Sử dụng

### 1. Khởi chạy ứng dụng

```bash
# Linux / macOS
./run_app.sh

# Windows
run_app.bat

# Hoặc chạy trực tiếp bằng Maven trên mọi hệ điều hành
mvn compile exec:java
```

### 2. Tài khoản đăng nhập mẫu

| Vai trò | Tên đăng nhập | Mật khẩu | Chức năng chính |
| :--- | :---: | :---: | :--- |
| **Quản lý** | `manager` | `manager` | Khách sạn, Phòng, Dịch vụ, Thống kê & Báo cáo, giám sát Lễ tân |
| **Bán hàng / Lễ tân** | `seller` | `seller` | Đặt phòng, Khách hàng, Check-in, Dịch vụ, Hủy đơn, Thanh toán |

### 3. Chạy kiểm thử tự động

```bash
# Chạy nhanh 21 Unit Tests thuần (KHÔNG cần MySQL)
./run_tests.sh --model-only

# Chạy toàn bộ 81 Unit Tests (cần đã nạp hotel_data_junit.sql)
./run_tests.sh        # hoặc: mvn test

# Chạy riêng một lớp kiểm thử
./run_tests.sh test.unit.BookingDaoTest
```

*(Trên Windows dùng `run_tests.bat`)*

---

## Cấu trúc dự án

```text
cnpm/
├── pom.xml                          # Cấu hình Maven (Java 17 & dependencies)
├── init_db.sh / init_db_*.bat       # Script khởi tạo CSDL đa nền tảng
├── run_app.sh / run_app.bat         # Script biên dịch và chạy ứng dụng
├── run_tests.sh / run_tests.bat     # Script chạy kiểm thử tự động
│
├── config/                          # Cấu hình kết nối CSDL
│   ├── db.properties                # Cấu hình mặc định (URL, user, password, pool)
│   └── db.local.properties          # Ghi đè cục bộ (không theo dõi bởi Git)
│
├── resources/
│   └── logback.xml                  # Cấu hình ghi nhật ký (console + logs/hotel.log)
│
├── sql/                             # Kịch bản cơ sở dữ liệu
│   ├── hotel_schema.sql             # 9 bảng InnoDB + ràng buộc + composite index
│   ├── hotel_data_junit.sql         # Bộ dữ liệu chuẩn cho 81 Unit Tests
│   └── hotel_data_blackbox.sql      # Bộ dữ liệu mẫu cho demo & kiểm thử hộp đen
│
├── src/                             # Mã nguồn chính
│   ├── model/                       # 11 lớp thực thể & công thức tính tiền đóng gói
│   ├── dao/                         # Tầng truy cập dữ liệu, HikariCP, Transaction
│   ├── service/                     # 8 lớp nghiệp vụ + BusinessException
│   ├── util/                        # PasswordUtil (PBKDF2-HMAC-SHA256)
│   ├── view/                        # Giao diện Swing + FlatLaf
│   │   ├── common/                  # BackgroundTask, DatePicker, SimpleBarChartPanel, Theme
│   │   ├── user/                    # LoginFrm, ManagerHomeFrm, SellerHomeFrm
│   │   ├── hotel/                   # ManageHotelFrm
│   │   ├── room/                    # ManageRoomFrm, SearchRoomFrm, EditRoomFrm
│   │   ├── service/                 # ManageServiceFrm
│   │   ├── booking/                 # SearchFreeRoomFrm, SearchClientFrm, AddClientFrm, ConfirmFrm, ManageBookingFrm
│   │   └── stat/                    # SelectStatFrm, RoomStatFrm, RoomDetailFrm, GeneralStatFrm
│   └── test/unit/                   # 9 lớp JUnit 4 (81 tests) + DaoTestSupport
│
├── docs/                            # Tài liệu kỹ thuật & bằng chứng kiểm thử
│   ├── BaoCaoPhan3.md               # Kiến trúc, Connection Pool & tối ưu hiệu năng
│   ├── BlackboxTestCases.md         # Kế hoạch kiểm thử hộp đen
│   ├── CaiThienVaNangCap.md         # Rà soát và lộ trình nâng cấp
│   └── smoke-test/                  # Log, DB verify & ảnh chụp 16 kịch bản Smoke Test
│
└── latex/                           # Báo cáo đồ án LaTeX (main.tex -> main.pdf)
```

---

## Chi tiết các tầng & Nguyên lý

<details>
<summary><strong>1. Mô hình khoảng thời gian nửa mở & Chống đặt trùng</strong></summary>

Mỗi lượt đặt phòng được biểu diễn bằng khoảng nửa mở $[t_{\text{in}}, t_{\text{out}})$. Hai khoảng giao nhau khi và chỉ khi:

$$t_{\text{out}} > s \quad \wedge \quad t_{\text{in}} < e$$

Nhờ quy ước nửa mở, khách cũ trả phòng sáng ngày 10 ($[8, 10)$) và khách mới nhận phòng chiều ngày 10 ($[10, 12)$) **không bị coi là xung đột**. Khi lưu đơn nhiều phòng, các phòng được sắp xếp tăng dần theo `id` rồi khóa độc quyền (`SELECT ... FOR UPDATE`) trong một giao dịch ACID để vừa loại bỏ *race condition*, vừa triệt tiêu điều kiện chờ vòng gây *deadlock*.

</details>

<details>
<summary><strong>2. Công thức tính tiền & Thống kê cắt theo kỳ</strong></summary>

- Mọi phép tính tiền sử dụng `BigDecimal` và đóng gói trực tiếp trong tầng `model`: thành tiền dịch vụ $T_s = p_s \cdot q_s - g_s$, thành tiền phòng $T_r = p_r \cdot n_r - g_r + \sum T_s$, tổng đơn $T_B = \sum T_r - G_B$.
- Thống kê phòng trong kỳ $[S, E)$ chỉ tính các lượt **đã check-in**, cắt số ngày bằng $d_b = \min(t_{\text{out}}, E) - \max(t_{\text{in}}, S)$, chỉ quy kết khoản một lần (giảm giá, dịch vụ) vào kỳ chứa ngày nhận phòng và chia đều giảm giá cấp đơn theo số phòng đã check-in.

</details>

<details>
<summary><strong>3. Bảo mật & Tách biệt lỗi</strong></summary>

- **Mật khẩu:** `PBKDF2WithHmacSHA256` kèm muối ngẫu nhiên 16 byte và 65.536 vòng lặp; so sánh theo thời gian hằng (`MessageDigest.isEqual`) và tự động nâng cấp tài khoản mật khẩu cũ khi đăng nhập.
- **Chống SQL Injection:** 100% sử dụng `PreparedStatement`; ký tự đại diện `%`, `_`, `\` trong tìm kiếm `LIKE` đều được thoát an toàn.
- **Phân loại lỗi:** Tách rõ lỗi nghiệp vụ (`BusinessException` — báo người dùng sửa đầu vào) và lỗi kỹ thuật (`DataAccessException` — hiển thị hộp thoại lỗi CSDL và ghi log chi tiết).

</details>

---

## Cấu hình

Ứng dụng ưu tiên đọc cấu hình theo thứ tự: `config/db.local.properties` → `config/db.properties`.

| Tham số | Mặc định | Mô tả |
| :--- | :--- | :--- |
| `db.url` | `jdbc:mysql://localhost:3306/hotel?...` | Chuỗi kết nối JDBC tới MySQL |
| `db.user` | `root` | Tên người dùng cơ sở dữ liệu |
| `db.password` | *(rỗng)* | Mật khẩu cơ sở dữ liệu |
| `db.pool.maxSize` | `10` | Số kết nối tối đa trong HikariCP |
| `db.pool.minIdle` | `2` | Số kết nối nhàn rỗi tối thiểu |
| `db.pool.connectionTimeoutMs` | `5000` | Thời gian chờ mượn kết nối (ms) |

---

## Kiểm thử & Chất lượng

```text
Unit Tests (JUnit 4)       ████████████████████████████████████  81 / 81 (9 lớp)
Smoke Tests (Giao diện)    ████████████████████████████████████  16 / 16 kịch bản
Functional Test Cases      ████████████████████████████████████  28 ca (TC01–TC28)
```

| Loại kiểm thử | Quy mô | Điểm nổi bật |
| :--- | :---: | :--- |
| **Unit Test thuần** (`Model`, `Service`) | **21 tests** | Chạy offline < 0,2s, không cần MySQL (`./run_tests.sh --model-only`). |
| **Unit Test DAO & Pool** | **60 tests** | Cô lập bằng tự động rollback (`DaoTestSupport`), gồm test đa luồng chống deadlock & test cắt kỳ không lặp. |
| **Smoke Test giao diện** | **16 kịch bản** | Chạy trực tiếp trên Swing UI + MySQL thật; log xác nhận 100% truy vấn chạy ngoài EDT ([xem bằng chứng](docs/smoke-test/README.md)). |

---

## Báo cáo & Tài liệu

- **Báo cáo đồ án hoàn chỉnh (PDF):** [latex/main.pdf](latex/main.pdf) — đáp ứng đầy đủ 6 hạng mục phân tích & thiết kế hướng đối tượng (Use Case tổng quát & phân rã, Lớp thực thể, Scenario chuẩn/ngoại lệ & MVC, Thiết kế CSDL 9 bảng, Sơ đồ lớp chi tiết – Hoạt động – Tuần tự, và 28 Test Cases).
- **Biên dịch lại báo cáo LaTeX:**
  ```bash
  cd latex && latexmk -pdf main.tex
  ```
- **Tài liệu kỹ thuật khác:**
  - [docs/BaoCaoPhan3.md](docs/BaoCaoPhan3.md) — Báo cáo kiến trúc, kết nối CSDL & hiệu năng
  - [docs/BlackboxTestCases.md](docs/BlackboxTestCases.md) — Kế hoạch kiểm thử hộp đen
  - [docs/CaiThienVaNangCap.md](docs/CaiThienVaNangCap.md) — Phân tích rà soát & hướng phát triển
  - [docs/smoke-test/README.md](docs/smoke-test/README.md) — Nhật ký và ảnh chụp 16 kịch bản Smoke Test

---

## Xử lý sự cố

| Vấn đề | Nguyên nhân | Giải pháp |
| :--- | :--- | :--- |
| Hộp thoại `Lỗi cơ sở dữ liệu` | MySQL chưa chạy hoặc sai mật khẩu | Khởi động MySQL và kiểm tra `config/db.local.properties`. |
| Lỗi thiếu bảng hoặc thiếu cột mới | CSDL cũ chưa chạy lại schema mới | Chạy lại `./init_db.sh junit` hoặc `./init_db.sh blackbox`. |
| `mvn` không tìm thấy | Chưa cài Maven hoặc chưa thêm vào `PATH` | Dùng `./run_app.sh` / `./run_tests.sh` (tự động fallback sang `javac`). |
| Chạy test trên máy không có MySQL | 60 test DAO cần kết nối MySQL | Chạy `./run_tests.sh --model-only` để kiểm thử 21 test thuần. |
| Lỗi hiển thị tiếng Việt trong terminal | Thiếu mã hóa UTF-8 | Đặt `LANG=en_US.UTF-8` (Linux/macOS) hoặc `chcp 65001` (Windows). |

> [!TIP]
> Nhật ký chi tiết mọi thao tác và lỗi kỹ thuật được lưu tự động tại `logs/hotel.log` để thuận tiện tra cứu.

---

<p align="center">
  <sub>Đồ án môn Nhập môn Công nghệ Phần mềm</sub>
</p>