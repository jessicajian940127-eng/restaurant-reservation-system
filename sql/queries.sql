USE restaurant_reservation;

-- 1. 查詢所有顧客資料
SELECT customerId, name, phone
FROM Customer
ORDER BY customerId;

-- 2. 查詢目前空桌
SELECT rt.tableId, tt.tableTypeName, tt.capacity, rt.status
FROM RestaurantTable rt
JOIN TableType tt ON rt.tableTypeId = tt.tableTypeId
WHERE rt.status = '空位'
ORDER BY tt.capacity, rt.tableId;

-- 3. 查詢今日訂位資料
SELECT r.reservationId, c.name, c.phone, r.tableId,
       r.reservationDate, r.startTime, r.endTime,
       r.peopleCount, r.reservationStatus
FROM Reservation r
JOIN Customer c ON r.customerId = c.customerId
WHERE r.reservationDate = CURDATE()
ORDER BY r.startTime;

-- 4. 查詢指定日期訂位紀錄
SELECT r.reservationId, c.name, c.phone, r.tableId,
       r.reservationDate, r.startTime, r.endTime,
       r.peopleCount, r.reservationStatus
FROM Reservation r
JOIN Customer c ON r.customerId = c.customerId
WHERE r.reservationDate = '2026-05-29'
ORDER BY r.startTime;

-- 5. 查詢顧客訂位紀錄
SELECT c.name, c.phone, r.reservationId, r.tableId,
       r.reservationDate, r.startTime, r.endTime,
       r.peopleCount, r.reservationStatus
FROM Customer c
JOIN Reservation r ON c.customerId = r.customerId
WHERE c.name LIKE CONCAT('%', '王', '%')
   OR c.phone LIKE CONCAT('%', '0912', '%')
ORDER BY r.reservationDate DESC, r.startTime DESC;

-- 6. 查詢未付款訂位
SELECT r.reservationId, c.name, c.phone, r.reservationDate,
       r.startTime, r.endTime, p.amount, p.paymentStatus
FROM Reservation r
JOIN Customer c ON r.customerId = c.customerId
LEFT JOIN Payment p ON r.reservationId = p.reservationId
WHERE p.paymentStatus = '未付款' OR p.paymentId IS NULL
ORDER BY r.reservationDate, r.startTime;

-- 7. 查詢指定時段空桌
-- 新訂位範例：2026-05-29 19:00:00 到 20:00:00，至少需要 4 人座。
SELECT rt.tableId, tt.tableTypeName, tt.capacity, rt.status
FROM RestaurantTable rt
JOIN TableType tt ON rt.tableTypeId = tt.tableTypeId
WHERE tt.capacity >= 4
  AND rt.status <> '使用中'
  AND NOT EXISTS (
    SELECT 1
    FROM Reservation r
    WHERE r.tableId = rt.tableId
      AND r.reservationDate = '2026-05-29'
      AND r.reservationStatus IN ('已訂位', '已報到')
      AND r.startTime < '20:00:00'
      AND r.endTime > '19:00:00'
  )
ORDER BY tt.capacity, rt.tableId;
