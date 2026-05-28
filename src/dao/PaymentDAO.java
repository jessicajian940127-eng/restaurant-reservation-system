package dao;

import model.Payment;
import util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PaymentDAO {
    public int insert(Payment payment) throws SQLException {
        String sql = "INSERT INTO Payment (reservationId, paymentMethod, amount, paymentStatus, paidAt) "
                + "VALUES (?, ?, ?, ?, IF(? = '已付款', NOW(), NULL))";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, payment.getReservationId());
            ps.setString(2, payment.getPaymentMethod());
            ps.setBigDecimal(3, payment.getAmount());
            ps.setString(4, payment.getPaymentStatus());
            ps.setString(5, payment.getPaymentStatus());
            return ps.executeUpdate();
        }
    }

    public int update(Payment payment) throws SQLException {
        String sql = "UPDATE Payment SET paymentMethod = ?, amount = ?, paymentStatus = ?, "
                + "paidAt = IF(? = '已付款', COALESCE(paidAt, NOW()), NULL) "
                + "WHERE paymentId = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, payment.getPaymentMethod());
            ps.setBigDecimal(2, payment.getAmount());
            ps.setString(3, payment.getPaymentStatus());
            ps.setString(4, payment.getPaymentStatus());
            ps.setInt(5, payment.getPaymentId());
            return ps.executeUpdate();
        }
    }

    public int delete(int paymentId) throws SQLException {
        String sql = "DELETE FROM Payment WHERE paymentId = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, paymentId);
            return ps.executeUpdate();
        }
    }

    public List<Object[]> findUnpaidReservations() throws SQLException {
        String sql = "SELECT r.reservationId, c.name, c.phone, r.reservationDate, "
                + "r.startTime, r.endTime, p.amount, COALESCE(p.paymentStatus, '未付款') AS paymentStatus "
                + "FROM Reservation r "
                + "JOIN Customer c ON r.customerId = c.customerId "
                + "LEFT JOIN Payment p ON r.reservationId = p.reservationId "
                + "WHERE p.paymentStatus = '未付款' OR p.paymentId IS NULL "
                + "ORDER BY r.reservationDate, r.startTime";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Object[]> rows = new ArrayList<>();
            while (rs.next()) {
                rows.add(new Object[]{
                        rs.getInt("reservationId"),
                        rs.getString("name"),
                        rs.getString("phone"),
                        rs.getDate("reservationDate"),
                        rs.getTime("startTime"),
                        rs.getTime("endTime"),
                        rs.getBigDecimal("amount"),
                        rs.getString("paymentStatus")
                });
            }
            return rows;
        }
    }
}
