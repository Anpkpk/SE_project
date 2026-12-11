# Bằng chứng kiểm thử (11/12/2026)

Chạy lúc 22:50 ngày 11/12/2026 trên nhánh `feat/smoke-test-log` sau khi gộp `origin/main` (`164802e`, gồm bản sửa DAO của ToQuangHan25). JDK Temurin 17.0.21, MySQL 8.0.46 (instance tạm trên cổng 3407), bộ dữ liệu `sql/hotel_data_junit.sql`.

| File | Nội dung |
|---|---|
| `junit-output.txt` | Output của JUnitCore cho 9 lớp test: **OK (81 tests)** |
| `smoke-log.txt` | Log của ứng dụng khi chạy smoke test: **16/16 PASS** (SM01–SM15 trong một lần chạy, SM16 chạy riêng) |
| `db-verify.txt` | Truy vấn trực tiếp CSDL sau smoke test để đối chiếu với log |
| `screens/` | Ảnh chụp từng bước, tên file bắt đầu bằng mã kịch bản |
| `SmokeTest.java` | Chương trình điều khiển các Form Swing thật (bấm nút, đọc hộp thoại, chụp ảnh) |

## Cách đọc log

- Dòng `SMOKE - === SMxx START/PASS/FAIL` do `SmokeTest` ghi: kịch bản và kết quả kiểm tra.
- Các dòng còn lại do ứng dụng ghi (`service.*`, `dao.*`, `view.common.BackgroundTask`).
- Tên luồng trong ngoặc vuông cho biết nơi chạy: truy vấn CSDL đều chạy trên `SwingWorker-pool-*`, không chạy trên `AWT-EventQueue-0` (EDT).
- Dòng `WARN ... config/db.properties not found` là do chạy từ thư mục khác thư mục dự án; kết nối được truyền qua `-Ddb.url`.

## Chạy lại

```bash
# 1. Nạp dữ liệu (MYSQL_PORT trỏ tới MySQL dùng để test)
MYSQL_PORT=3407 ./init_db.sh junit

# 2. Biên dịch ứng dụng và SmokeTest (JDK 17)
mkdir -p /tmp/smoke/classes /tmp/smoke/harness
javac --release 17 -encoding UTF-8 -d /tmp/smoke/classes -cp "lib/*" $(find src -name '*.java' ! -path 'src/test/*')
javac --release 17 -encoding UTF-8 -d /tmp/smoke/harness -cp "/tmp/smoke/classes:lib/*" docs/smoke-test/SmokeTest.java

# 3. Chạy SM01–SM15, sau đó SM16 (trỏ tới cổng không có MySQL)
CP="/tmp/smoke/harness:/tmp/smoke/classes:resources:lib/*"
java -Ddb.url="jdbc:mysql://127.0.0.1:3407/hotel?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Ho_Chi_Minh" \
     -Ddb.user=root -Ddb.password= -cp "$CP" SmokeTest full screens
java -Ddb.url="jdbc:mysql://127.0.0.1:3999/hotel?useSSL=false" -Ddb.user=root -Ddb.password= -cp "$CP" SmokeTest dbdown screens
```

Kết quả nằm ở `logs/hotel.log` và thư mục `screens/`. Cần màn hình (DISPLAY) vì các cửa sổ Swing được mở thật.

## Lưu ý

- Lần chạy đầu (trước khi gộp `origin/main`) cho 74 test và doanh thu `1370.00`; sau khi gộp có thêm 7 test của `BookingDaoTest`/`RoomStatDaoTest`/`BillDaoTest` nên là 81 test, doanh thu hiển thị `1370.000000` (do công thức chia giảm giá cấp đơn theo số phòng). Kết quả smoke test không đổi.
- Bằng chứng chỉ có ý nghĩa với đúng bản code đã chạy; sau khi sửa code cần chạy lại.
- `SM16` (không có MySQL) đo độ trễ EDT bằng `invokeAndWait`: chậm nhất 98 ms trong 101 lần thăm dò, nên giao diện không bị đơ trong lúc chờ kết nối.
