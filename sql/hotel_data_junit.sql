-- ============================================================================
-- Seed Data for JUnit Unit Tests (Section 9.5.2, pages 200-216)
-- All tests in RoomDaoTest, ClientDaoTest, BookingDaoTest, RoomStatDaoTest,
-- and BillDaoTest pass 100% against this dataset.
-- ============================================================================

USE hotel;

SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE tblBill;
TRUNCATE TABLE tblUsedService;
TRUNCATE TABLE tblService;
TRUNCATE TABLE tblBookedRoom;
TRUNCATE TABLE tblBooking;
TRUNCATE TABLE tblClient;
TRUNCATE TABLE tblRoom;
TRUNCATE TABLE tblUser;
TRUNCATE TABLE tblHotel;
SET FOREIGN_KEY_CHECKS = 1;

-- Hotel
INSERT INTO tblHotel (id, name, address, star, des) VALUES
(1, 'Metropole', '15 Ngo Quyen, Ha Noi', 5, '5-star luxury hotel');

-- Users (id=1 manager, id=2 seller used in BookingDaoTest)
INSERT INTO tblUser (id, name, username, password, position) VALUES
(1, 'Manager', 'manager', 'pbkdf2$65536$L2lkk6UFBGPGZGhlDNmt5Q==$cSKFSy/vmFLE+8khYfiBQKDlvEysS/E4PKfTc11yps0=', 'manager'),
(2, 'Seller', 'seller', 'pbkdf2$65536$bQFxyJpPbjLKgc0TbYq2sw==$0zE8QUyWpbKXBRB9ZyI9rPKsqC2hxJaV+9W1oWS3pR4=', 'seller'),
(3, 'Administrator', 'admin', 'pbkdf2$65536$LuhKMjnw2WRI3XCW8V2Iag==$Rirl9y1BGpewNxjgM/F0oCFMph6nUEPiYXwrJVzhVWI=', 'administrator'),
(4, 'Receptionist', 'recept', 'pbkdf2$65536$R5toY5pQInbyfzcPSgd7lw==$B/rVTJtkvc0bAFEgeXZoDr3Pqv6bOvmoc7bySsmHKW0=', 'receptionist');

-- 10 Rooms:
--   Names containing '1': 101, 102, 103, 104, 105, 201 -> 6 rooms
--   Names containing '3': 103, 203 -> 2 rooms
INSERT INTO tblRoom (id, idhotel, name, type, price, des) VALUES
(1,  1, '101', 'single', 200, 'garden view'),
(2,  1, '102', 'double', 250, 'garden view'),
(3,  1, '103', 'twin',   200, 'city view'),
(4,  1, '104', 'single', 150, 'city view'),
(5,  1, '105', 'double', 150, 'lake view'),
(6,  1, '201', 'single', 180, 'garden view'),
(7,  1, '202', 'double', 150, 'lake view'),
(8,  1, '203', 'twin',   220, 'city view'),
(9,  1, '204', 'vip',    350, 'panorama view'),
(10, 1, '205', 'vip',    400, 'panorama view');

-- Clients (including Pierre, Tom, and id=6 used in BookingDaoTest)
INSERT INTO tblClient (id, name, idcard, address, tel, email, note) VALUES
(1, 'Pierre',          '111111', 'Paris',   '0901111111', 'pierre@gmail.com', 'VIP'),
(2, 'Tom',             '222222', 'London',  '0902222222', 'tom@gmail.com',    'Regular'),
(3, 'Le Van An',       '333333', 'Ha Noi',  '0903333333', 'an@gmail.com',     ''),
(4, 'Tran Tien Anh',   '444444', 'Da Nang', '0904444444', 'anh@gmail.com',    ''),
(5, 'Cao Thanh Thanh', '555555', 'Sai Gon', '0905555555', 'ctt@gmail.com',    ''),
(6, 'Hoang Thi Luyen', '666666', 'Can Tho', '0906666666', 'htl@gmail.com',    '');

-- Bookings
INSERT INTO tblBooking (id, idcreator, idclient, bookingdate, saleoff, note) VALUES
(1, 2, 1, '2020-04-20 00:00:00', 0, ''),
(2, 2, 2, '2020-05-01 00:00:00', 0, ''),
(3, 2, 3, '2020-04-15 00:00:00', 0, ''),
(4, 2, 4, '2020-04-25 00:00:00', 0, ''),
(5, 2, 5, '2020-05-20 00:00:00', 0, '');

-- Booked Rooms:
--   Room 1 (101): 30/04-02/05 (2d * 200 = 400, Pierre), 05/05-10/05 (5d * 190 = 950, Tom) => 7d, 1350
--   Room 3 (103): 20/04-21/04 (1d * 200 = 200), 30/04-05/05 (5d * 200 = 1000) => 6d, 1200
--   Room 5 (105): 30/04-07/05 (7d * 150 = 1050; in [05/05, 11/05]: 2d * 150 = 300)
--   Room 7 (202): 01/06-05/06 (4d * 150 = 600)
INSERT INTO tblBookedRoom (id, idbooking, idroom, checkin, checkout, price, saleoff, ischeckin, note) VALUES
(1, 1, 1, '2020-04-30 00:00:00', '2020-05-02 00:00:00', 200, 0, 1, ''),
(2, 2, 1, '2020-05-05 00:00:00', '2020-05-10 00:00:00', 190, 0, 1, ''),
(3, 3, 3, '2020-04-20 00:00:00', '2020-04-21 00:00:00', 200, 0, 1, ''),
(4, 3, 3, '2020-04-30 00:00:00', '2020-05-05 00:00:00', 200, 0, 1, ''),
(5, 4, 5, '2020-04-30 00:00:00', '2020-05-07 00:00:00', 150, 0, 1, ''),
(6, 5, 7, '2020-06-01 00:00:00', '2020-06-05 00:00:00', 150, 0, 1, '');

-- Services & Bills (for BillDaoTest)
INSERT INTO tblService (id, name, unity, price, des) VALUES
(1, 'Breakfast', 'portion', 10, 'Buffet breakfast'),
(2, 'Laundry',   'kg',       5, 'Express laundry');

INSERT INTO tblUsedService (id, idbookedroom, idservice, quantity, price, saleoff) VALUES
(1, 1, 1, 2, 10, 0);

INSERT INTO tblBill (id, idbooking, iduser, paymentdate, amount, paymenttype, note) VALUES
(1, 1, 2, '2020-05-02 10:00:00', 420, 'cash', 'Paid in full');
