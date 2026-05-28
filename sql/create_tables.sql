DROP DATABASE IF EXISTS restaurant_reservation;
CREATE DATABASE restaurant_reservation
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

USE restaurant_reservation;

CREATE TABLE Customer (
  customerId INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(50) NOT NULL,
  phone VARCHAR(20) NOT NULL UNIQUE
);

CREATE TABLE TableType (
  tableTypeId INT AUTO_INCREMENT PRIMARY KEY,
  tableTypeName VARCHAR(30) NOT NULL,
  capacity INT NOT NULL,
  CHECK (capacity > 0)
);

CREATE TABLE RestaurantTable (
  tableId INT AUTO_INCREMENT PRIMARY KEY,
  tableTypeId INT NOT NULL,
  status ENUM('空位', '已訂位', '使用中') NOT NULL DEFAULT '空位',
  CONSTRAINT fk_restaurant_table_type
    FOREIGN KEY (tableTypeId) REFERENCES TableType(tableTypeId)
    ON UPDATE CASCADE
    ON DELETE RESTRICT
);

CREATE TABLE Reservation (
  reservationId INT AUTO_INCREMENT PRIMARY KEY,
  customerId INT NOT NULL,
  tableId INT NOT NULL,
  reservationDate DATE NOT NULL,
  startTime TIME NOT NULL,
  endTime TIME NOT NULL,
  peopleCount INT NOT NULL,
  reservationStatus ENUM('已訂位', '已取消', '已報到', '已完成') NOT NULL DEFAULT '已訂位',
  createdAt TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_reservation_customer
    FOREIGN KEY (customerId) REFERENCES Customer(customerId)
    ON UPDATE CASCADE
    ON DELETE RESTRICT,
  CONSTRAINT fk_reservation_table
    FOREIGN KEY (tableId) REFERENCES RestaurantTable(tableId)
    ON UPDATE CASCADE
    ON DELETE RESTRICT,
  CHECK (peopleCount > 0),
  CHECK (startTime < endTime)
);

CREATE TABLE Payment (
  paymentId INT AUTO_INCREMENT PRIMARY KEY,
  reservationId INT NOT NULL UNIQUE,
  paymentMethod ENUM('現金', '信用卡', '行動支付', '轉帳') NOT NULL,
  amount DECIMAL(10, 2) NOT NULL DEFAULT 0,
  paymentStatus ENUM('已付款', '未付款') NOT NULL DEFAULT '未付款',
  paidAt TIMESTAMP NULL,
  CONSTRAINT fk_payment_reservation
    FOREIGN KEY (reservationId) REFERENCES Reservation(reservationId)
    ON UPDATE CASCADE
    ON DELETE RESTRICT,
  CHECK (amount >= 0)
);

CREATE INDEX idx_customer_name ON Customer(name);
CREATE INDEX idx_reservation_date ON Reservation(reservationDate);
CREATE INDEX idx_reservation_table_time
  ON Reservation(tableId, reservationDate, startTime, endTime);
CREATE INDEX idx_payment_status ON Payment(paymentStatus);
