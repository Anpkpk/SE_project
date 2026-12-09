-- ============================================================================
-- Seed Data for Blackbox Functional Tests (Section 9.5.3, pages 217-224)
-- Matches the sample tables in the textbook for manual GUI testing.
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

INSERT INTO tblHotel (id, name, address, star, des) VALUES
(1, 'Metropole', '15 Ngô Quyền, Hà Nội', 5, '');

INSERT INTO tblUser (id, name, username, password, position) VALUES
(1, 'Manager',       'manager', 'pbkdf2$65536$L2lkk6UFBGPGZGhlDNmt5Q==$cSKFSy/vmFLE+8khYfiBQKDlvEysS/E4PKfTc11yps0=', 'manager'),
(2, 'Administrator', 'admin',   'pbkdf2$65536$LuhKMjnw2WRI3XCW8V2Iag==$Rirl9y1BGpewNxjgM/F0oCFMph6nUEPiYXwrJVzhVWI=',   'administrator'),
(3, 'Seller',        'seller',  'pbkdf2$65536$bQFxyJpPbjLKgc0TbYq2sw==$0zE8QUyWpbKXBRB9ZyI9rPKsqC2hxJaV+9W1oWS3pR4=',  'seller'),
(4, 'Receptionist',  'recept',  'pbkdf2$65536$R5toY5pQInbyfzcPSgd7lw==$B/rVTJtkvc0bAFEgeXZoDr3Pqv6bOvmoc7bySsmHKW0=',  'receptionist');

INSERT INTO tblRoom (id, idhotel, name, type, price, des) VALUES
(1, 1, '101', 'single',  800, 'garden view'),
(2, 1, '102', 'double', 1000, 'garden view'),
(3, 1, '103', 'twin',   1000, 'garden view'),
(4, 1, '201', 'single',  800, 'garden view'),
(5, 1, '202', 'double', 1000, 'garden view'),
(6, 1, '203', 'twin',   1000, 'garden view');

INSERT INTO tblClient (id, name, idcard, address, tel, email, note) VALUES
(1, 'Lê Văn An',       '1111', 'Hà Nội',  '123456', 'an@gmail.com',  ''),
(2, 'Trần Tiến Anh',   '2222', 'Đà Nẵng', '234567', 'anh@gmail.com', ''),
(3, 'Cao Thanh Thanh', '3333', 'Sài Gòn', '345678', 'ctt@gmail.com', ''),
(4, 'Hoàng Thị Luyến', '4444', 'Cần Thơ', '456789', 'htl@gmail.com', '');

INSERT INTO tblBooking (id, idcreator, idclient, bookingdate, saleoff, note) VALUES
(1, 3, 1, '2020-02-13 00:00:00', 0, ''),
(2, 4, 3, '2020-02-13 00:00:00', 0, ''),
(3, 3, 2, '2020-04-21 00:00:00', 0, ''),
(4, 4, 4, '2020-04-25 00:00:00', 0, ''),
(5, 3, 3, '2020-04-26 00:00:00', 0, '');

INSERT INTO tblBookedRoom (id, idbooking, idroom, checkin, checkout, price, saleoff, ischeckin, note) VALUES
(1, 1, 2, '2020-02-14 00:00:00', '2020-02-15 00:00:00', 1200,   0, 1, ''),
(2, 2, 5, '2020-02-14 00:00:00', '2020-02-15 00:00:00', 1200,   0, 1, ''),
(3, 3, 2, '2020-04-29 00:00:00', '2020-05-01 00:00:00', 1000,   0, 0, ''),
(4, 3, 3, '2020-04-29 00:00:00', '2020-05-01 00:00:00', 1000,   0, 0, ''),
(5, 4, 1, '2020-04-28 00:00:00', '2020-05-02 00:00:00',  800,   0, 0, ''),
(6, 4, 6, '2020-04-28 00:00:00', '2020-05-02 00:00:00', 1000,   0, 0, ''),
(7, 5, 1, '2020-05-05 00:00:00', '2020-05-10 00:00:00',  800, 800, 0, '');
