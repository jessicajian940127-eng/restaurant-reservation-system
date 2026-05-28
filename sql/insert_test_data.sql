USE restaurant_reservation;

INSERT INTO TableType (tableTypeName, capacity) VALUES
('雙人桌', 2),
('四人桌', 4),
('六人桌', 6),
('八人桌', 8);

INSERT INTO RestaurantTable (tableTypeId, status) VALUES
(1, '空位'),
(1, '空位'),
(2, '空位'),
(2, '已訂位'),
(3, '空位'),
(4, '使用中'),
(2, '空位'),
(3, '空位');

INSERT INTO Customer (name, phone) VALUES
('王小明', '0912-345-678'),
('陳美玲', '0922-111-222'),
('林志豪', '0933-222-333'),
('黃雅婷', '0944-555-666'),
('張家豪', '0955-777-888');

INSERT INTO Reservation
  (customerId, tableId, reservationDate, startTime, endTime, peopleCount, reservationStatus)
VALUES
(1, 4, CURDATE(), '19:00:00', '20:00:00', 4, '已訂位'),
(2, 6, CURDATE(), '18:00:00', '19:00:00', 6, '已報到'),
(3, 3, DATE_ADD(CURDATE(), INTERVAL 1 DAY), '12:00:00', '13:00:00', 3, '已訂位'),
(4, 5, DATE_ADD(CURDATE(), INTERVAL 1 DAY), '19:00:00', '20:00:00', 5, '已訂位'),
(5, 1, DATE_SUB(CURDATE(), INTERVAL 1 DAY), '18:30:00', '19:30:00', 2, '已完成');

INSERT INTO Payment (reservationId, paymentMethod, amount, paymentStatus, paidAt) VALUES
(1, '現金', 0, '未付款', NULL),
(2, '信用卡', 1800, '已付款', NOW()),
(3, '行動支付', 0, '未付款', NULL),
(4, '轉帳', 2500, '已付款', NOW()),
(5, '現金', 900, '已付款', DATE_SUB(NOW(), INTERVAL 1 DAY));
