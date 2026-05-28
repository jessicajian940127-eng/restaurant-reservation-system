package dao;

import model.RestaurantTable;
import util.DBUtil;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.util.ArrayList;
import java.util.List;

public class RestaurantTableDAO {
    public List<Object[]> findAllWithType() throws SQLException {
        String sql = "SELECT rt.tableId, tt.tableTypeName, tt.capacity, rt.status "
                + "FROM RestaurantTable rt "
                + "JOIN TableType tt ON rt.tableTypeId = tt.tableTypeId "
                + "ORDER BY rt.tableId";
        return queryRows(sql);
    }

    public List<Object[]> findEmptyTables() throws SQLException {
        String sql = "SELECT rt.tableId, tt.tableTypeName, tt.capacity, rt.status "
                + "FROM RestaurantTable rt "
                + "JOIN TableType tt ON rt.tableTypeId = tt.tableTypeId "
                + "WHERE rt.status = '空位' "
                + "ORDER BY tt.capacity, rt.tableId";
        return queryRows(sql);
    }

    public List<Object[]> findAvailableTables(Date date, Time startTime, Time endTime, int peopleCount)
            throws SQLException {
        String sql = "SELECT rt.tableId, tt.tableTypeName, tt.capacity, rt.status "
                + "FROM RestaurantTable rt "
                + "JOIN TableType tt ON rt.tableTypeId = tt.tableTypeId "
                + "WHERE tt.capacity >= ? "
                + "AND rt.status <> '使用中' "
                + "AND NOT EXISTS ("
                + "  SELECT 1 FROM Reservation r "
                + "  WHERE r.tableId = rt.tableId "
                + "  AND r.reservationDate = ? "
                + "  AND r.reservationStatus IN ('已訂位', '已報到') "
                + "  AND r.startTime < ? "
                + "  AND r.endTime > ?"
                + ") "
                + "ORDER BY tt.capacity, rt.tableId";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, peopleCount);
            ps.setDate(2, date);
            ps.setTime(3, endTime);
            ps.setTime(4, startTime);
            try (ResultSet rs = ps.executeQuery()) {
                return toRows(rs);
            }
        }
    }

    public int insert(RestaurantTable table) throws SQLException {
        String sql = "INSERT INTO RestaurantTable (tableTypeId, status) VALUES (?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, table.getTableTypeId());
            ps.setString(2, table.getStatus());
            return ps.executeUpdate();
        }
    }

    public int updateStatus(int tableId, String status) throws SQLException {
        String sql = "UPDATE RestaurantTable SET status = ? WHERE tableId = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, tableId);
            return ps.executeUpdate();
        }
    }

    public int delete(int tableId) throws SQLException {
        String sql = "DELETE FROM RestaurantTable WHERE tableId = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, tableId);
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

    private List<Object[]> toRows(ResultSet rs) throws SQLException {
        List<Object[]> rows = new ArrayList<>();
        while (rs.next()) {
            rows.add(new Object[]{
                    rs.getInt("tableId"),
                    rs.getString("tableTypeName"),
                    rs.getInt("capacity"),
                    rs.getString("status")
            });
        }
        return rows;
    }
}
