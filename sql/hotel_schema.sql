-- ============================================================================
-- Hotel Management System Database Schema
-- Reference: PTIT - Nhap mon Cong nghe phan mem (Chuong 8 & Chuong 9, tr. 135-224)
-- ============================================================================

DROP DATABASE IF EXISTS hotel;
CREATE DATABASE hotel CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE hotel;

CREATE TABLE tblHotel (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    address VARCHAR(255),
    star INT DEFAULT 0,
    des VARCHAR(500)
) ENGINE=InnoDB;

CREATE TABLE tblRoom (
    id INT AUTO_INCREMENT PRIMARY KEY,
    idhotel INT NOT NULL DEFAULT 1,
    name VARCHAR(50) NOT NULL,
    type VARCHAR(50) NOT NULL,
    price DECIMAL(12,2) NOT NULL,
    des VARCHAR(255),
    INDEX idx_room_name (name),
    CONSTRAINT fk_room_hotel FOREIGN KEY (idhotel) REFERENCES tblHotel(id)
) ENGINE=InnoDB;

CREATE TABLE tblUser (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    position VARCHAR(50) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE tblClient (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    idcard VARCHAR(30) NOT NULL,
    address VARCHAR(255),
    tel VARCHAR(30),
    email VARCHAR(100),
    note VARCHAR(255),
    INDEX idx_client_name (name)
) ENGINE=InnoDB;

CREATE TABLE tblBooking (
    id INT AUTO_INCREMENT PRIMARY KEY,
    idcreator INT NOT NULL,
    idclient INT NOT NULL,
    bookingdate DATETIME NOT NULL,
    saleoff DECIMAL(12,2) DEFAULT 0,
    note VARCHAR(255),
    CONSTRAINT fk_booking_user FOREIGN KEY (idcreator) REFERENCES tblUser(id),
    CONSTRAINT fk_booking_client FOREIGN KEY (idclient) REFERENCES tblClient(id)
) ENGINE=InnoDB;

CREATE TABLE tblBookedRoom (
    id INT AUTO_INCREMENT PRIMARY KEY,
    idbooking INT NOT NULL,
    idroom INT NOT NULL,
    checkin DATETIME NOT NULL,
    checkout DATETIME NOT NULL,
    price DECIMAL(12,2) NOT NULL,
    saleoff DECIMAL(12,2) DEFAULT 0,
    ischeckin TINYINT(1) DEFAULT 0,
    note VARCHAR(255),
    -- Availability check and room statistics filter by room, check-in status and date range
    INDEX idx_bookedroom_room_dates (idroom, ischeckin, checkin, checkout),
    CONSTRAINT fk_bookedroom_booking FOREIGN KEY (idbooking) REFERENCES tblBooking(id),
    CONSTRAINT fk_bookedroom_room FOREIGN KEY (idroom) REFERENCES tblRoom(id)
) ENGINE=InnoDB;

CREATE TABLE tblService (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    unity VARCHAR(30),
    price DECIMAL(12,2) NOT NULL,
    des VARCHAR(255)
) ENGINE=InnoDB;

CREATE TABLE tblUsedService (
    id INT AUTO_INCREMENT PRIMARY KEY,
    idbookedroom INT NOT NULL,
    idservice INT NOT NULL,
    quantity INT NOT NULL DEFAULT 1,
    price DECIMAL(12,2) NOT NULL,
    saleoff DECIMAL(12,2) DEFAULT 0,
    CONSTRAINT fk_usedservice_bookedroom FOREIGN KEY (idbookedroom) REFERENCES tblBookedRoom(id),
    CONSTRAINT fk_usedservice_service FOREIGN KEY (idservice) REFERENCES tblService(id)
) ENGINE=InnoDB;

CREATE TABLE tblBill (
    id INT AUTO_INCREMENT PRIMARY KEY,
    idbooking INT NOT NULL,
    iduser INT NOT NULL,
    paymentdate DATETIME NOT NULL,
    amount DECIMAL(12,2) NOT NULL,
    paymenttype VARCHAR(50),
    note VARCHAR(255),
    CONSTRAINT fk_bill_booking FOREIGN KEY (idbooking) REFERENCES tblBooking(id),
    CONSTRAINT fk_bill_user FOREIGN KEY (iduser) REFERENCES tblUser(id)
) ENGINE=InnoDB;
