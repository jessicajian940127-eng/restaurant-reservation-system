package dao;

import model.Reservation;
import util.DBUtil;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.util.ArrayList;
import java.util.List;

public class ReservationDAO {
    public List<Object[]> findToday() throws SQLException {
        String sql = baseSelect()
                + "WHERE r.reservationDate = CURDATE() "
                + "ORDER BY r.startTime";
        return queryRows(sql);
    }

    public List<Object[]> findByDate(Date date) throws SQLException {
        String sql = baseSelect()
                + "WHERE r.reservationDate = ? "
                + "ORDER BY r.startTime";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, date);
            try (ResultSet rs = ps.executeQuery()) {
                return toRows(rs);
            }
        }
    }

    public List<Object[]> findByCustomerKeyword(String keyword) throws SQLException {
        String sql = baseSelect()
                + "WHERE c.name LIKE ? OR c.phone LIKE ? "
                + "ORDER BY r.reservationDate DESC, r.startTime DESC";
        String value = "%" + keyword + "%";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, value);
            ps.setString(2, value);
            try (ResultSet rs = ps.executeQuery()) {
                return toRows(rs);
            }
        }
    }

    public int insert(Reservation reservation) throws SQLException {
        String overlapSql = "SELECT COUNT(*) FROM Reservation "
                + "WHERE tableId = ? AND reservationDate = ? "
                + "AND reservationStatus IN ('已訂位', '已報到') "
                + "AND startTime < ? AND endTime > ?";
        String insertSql = "INSERT INTO Reservation "
                + "(customerId, tableId, reservationDate, startTime, endTime, peopleCount, reservationStatus) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        String updateTableSql = "UPDATE RestaurantTable SET status = '已訂位' WHERE tableId = ?";

        try (Connection conn = DBUtil.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement check = conn.prepareStatement(overlapSql)) {
                check.setInt(1, reservation.getTableId());
                check.setDate(2, reservation.getReservationDate());
                check.setTime(3, reservation.getEndTime());
                check.setTime(4, reservation.getStartTime());
                try (ResultSet rs = check.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        conn.rollback();
                        throw new SQLException("此餐桌在指定時段已有訂位");
                    }
                }
            }

            int count;
            try (PreparedStatement insert = conn.prepareStatement(insertSql)) {
                insert.setInt(1, reservation.getCustomerId());
                insert.setInt(2, reservation.getTableId());
                insert.setDate(3, reservation.getReservationDate());
                insert.setTime(4, reservation.getStartTime());
                insert.setTime(5, reservation.getEndTime());
                insert.setInt(6, reservation.getPeopleCount());
                insert.setString(7, reservation.getReservationStatus());
                count = insert.executeUpdate();
            }

            try (PreparedStatement update = conn.prepareStatement(updateTableSql)) {
                update.setInt(1, reservation.getTableId());
                update.executeUpdate();
            }

            conn.commit();
            return count;
        }
    }

    public int updateStatus(int reservationId, String status) throws SQLException {
        String sql = "UPDATE Reservation SET reservationStatus = ? WHERE reservationId = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, reservationId);
            return ps.executeUpdate();
        }
    }

    public int cancel(int reservationId) throws SQLException {
        String tableSql = "SELECT tableId FROM Reservation WHERE reservationId = ?";
        String cancelSql = "UPDATE Reservation SET reservationStatus = '已取消' WHERE reservationId = ?";
        String updateTableSql = "UPDATE RestaurantTable SET status = '空位' WHERE tableId = ?";
        try (Connection conn = DBUtil.getConnection()) {
            conn.setAutoCommit(false);
            int tableId;
            try (PreparedStatement ps = conn.prepareStatement(tableSql)) {
                ps.setInt(1, reservationId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        conn.rollback();
                        return 0;
                    }
                    tableId = rs.getInt("tableId");
                }
            }
            int count;
            try (PreparedStatement ps = conn.prepareStatement(cancelSql)) {
                ps.setInt(1, reservationId);
                count = ps.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement(updateTableSql)) {
                ps.setInt(1, tableId);
                ps.executeUpdate();
            }
            conn.commit();
            return count;
        }
    }

    public int delete(int reservationId) throws SQLException {
        String sql = "DELETE FROM Reservation WHERE reservationId = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, reservationId);
            return ps.executeUpdate();
        }
    }

    private List<Object[]> queryRows(String sql) throws SQLException {
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return toRows(rs);
        }
    }

    private String baseSelect() {
        return "SELECT r.reservationId, c.name, c.phone, r.tableId, "
                + "r.reservationDate, r.startTime, r.endTime, "
                + "r.peopleCount, r.reservationStatus "
                + "FROM Reservation r "
                + "JOIN Customer c ON r.customerId = c.customerId ";
    }

    private List<Object[]> toRows(ResultSet rs) throws SQLException {
        List<Object[]> rows = new ArrayList<>();
        while (rs.next()) {
            rows.add(new Object[]{
                    rs.getInt("reservationId"),
                    rs.getString("name"),
                    rs.getString("phone"),
                    rs.getInt("tableId"),
                    rs.getDate("reservationDate"),
                    rs.getTime("startTime"),
                    rs.getTime("endTime"),
                    rs.getInt("peopleCount"),
                    rs.getString("reservationStatus")
            });
        }
        return rows;
    }
}
