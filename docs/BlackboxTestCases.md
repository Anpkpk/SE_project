# Kế hoạch & Kịch bản Kiểm thử Hộp đen (Blackbox Testing)

Tổng hợp theo mục **9.5.3 Kiểm thử chức năng - Blackbox test** (trang 216–224, giáo trình *Nhập môn Công nghệ phần mềm - PTIT*).

> Nạp dữ liệu mẫu trước khi kiểm thử GUI bằng file `sql/hotel_data_blackbox.sql`.

---

## 1. Bảng kế hoạch kiểm thử chức năng

| TT | Chức năng | Các trường hợp cần kiểm thử |
|---:|---|---|
| 1 | Sửa thông tin phòng | Sửa một phòng đã có trong CSDL |
| 2 | Sửa thông tin phòng | Sửa một phòng chưa có trong CSDL |
| 3 | Sửa thông tin phòng | Sửa liên tiếp hai lần cùng một phòng đã có trong CSDL |
| 4 | Đặt phòng | Có phòng trống và đã có khách hàng |
| 5 | Đặt phòng | Có phòng trống và chưa có khách hàng (thêm khách hàng mới) |
| 6 | Đặt phòng | Không có phòng trống |
| 7 | Đặt phòng | Đặt 2 lần liên tiếp cùng phòng, cùng ngày khi chỉ còn 1 phòng trống duy nhất |
| 8 | Thống kê phòng theo doanh thu | Có dữ liệu đặt phòng, thời gian ở nằm gọn trong khoảng thời gian thống kê (`startDate < checkin < checkout < endDate`) |
| 9 | Thống kê phòng theo doanh thu | Thời gian ở không nằm trọn: `checkin < startDate < checkout` |
| 10 | Thống kê phòng theo doanh thu | Thời gian ở không nằm trọn: `checkin < endDate < checkout` |
| 11 | Thống kê phòng theo doanh thu | Không có dữ liệu đặt phòng trong thời gian thống kê |

---

## 2. Kịch bản chuẩn — Sửa thông tin phòng

1. Khởi chạy `view.user.LoginFrm`.
2. Đăng nhập với `username = manager`, `password = manager` → hiển thị `ManagerHomeFrm` (3 nút chức năng: *Hotel management*, *Room management*, *View statistic*).
3. Click **Room management** → hiển thị `ManageRoomFrm` (*Add room*, *Edit room*, *Delete room*).
4. Click **Edit room** → hiển thị `SearchRoomFrm`.
5. Nhập từ khóa `2` và click **Search** → bảng hiển thị các phòng chứa số `2` (`102`, `201`, `202`, `203`).
6. Click vào dòng phòng `102` → mở `EditRoomFrm` với `ID` không sửa được và đầy đủ thông tin hiện tại.
7. Sửa `Price = 1200` và click **Update** → thông báo `The room is successfully updated!`.
8. Click **OK** → quay về `ManagerHomeFrm`; kiểm tra `tblRoom` thấy giá phòng `102` đã cập nhật thành `1200`.

---

## 3. Kịch bản chuẩn — Đặt phòng

1. Đăng nhập với `username = seller`, `password = seller` → hiển thị `SellerHomeFrm`.
2. Click **Book room** → mở `SearchFreeRoomFrm`.
3. Nhập `Check-in = 30/04/2020`, `Check-out = 01/05/2020` và click **Search** → bảng hiển thị các phòng còn trống (`201`, `202`).
4. Click chọn phòng `202` → mở `SearchClientFrm`.
5. Nhập từ khóa `An` và click **Search** → hiển thị danh sách khách hàng phù hợp (`Lê Văn An`, `Trần Tiến Anh`, `Cao Thanh Thanh`).
6. Click chọn khách hàng `Lê Văn An` → mở `ConfirmFrm` hiển thị thông tin khách hàng, phòng `202` (`30/04/2020` – `01/05/2020`, giá `1000`), thanh toán khi trả phòng.
7. Click **Confirm** → thông báo `Booking successfully!`.
8. Click **OK** → quay về `SellerHomeFrm`; kiểm tra `tblBooking` và `tblBookedRoom` đã thêm bản ghi mới.

---

## 4. Kịch bản chuẩn — Thống kê phòng theo doanh thu

1. Đăng nhập với `username = manager`, `password = manager` → click **View statistic** → mở `SelectStatFrm`.
2. Chọn `Statistic object = Room`, `Statistic type = By revenue`, click **View statistic** → mở `RoomStatFrm`.
3. Nhập `Start date = 01/05/2020`, `End date = 30/05/2020`, click **View** → bảng hiển thị doanh thu các phòng giảm dần theo doanh thu và số ngày thuê (chỉ tính các lượt đã check-in `ischeckin = 1`).
4. Click vào một dòng phòng có doanh thu → mở `RoomDetailFrm` hiển thị từng lượt đặt của phòng trong khoảng thời gian thống kê cùng dòng tổng hợp `Total`.
5. Click **OK** → quay về `ManagerHomeFrm`; CSDL không thay đổi.
