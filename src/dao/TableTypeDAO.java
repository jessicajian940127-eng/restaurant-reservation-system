package dao;

import model.TableType;
import util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TableTypeDAO {
    public List<TableType> findAll() throws SQLException {
        String sql = "SELECT tableTypeId, tableTypeName, capacity FROM TableType ORDER BY capacity";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<TableType> tableTypes = new ArrayList<>();
            while (rs.next()) {
                tableTypes.add(new TableType(
                        rs.getInt("tableTypeId"),
                        rs.getString("tableTypeName"),
                        rs.getInt("capacity")
                ));
            }
            return tableTypes;
        }
    }

    public int insert(TableType tableType) throws SQLException {
        String sql = "INSERT INTO TableType (tableTypeName, capacity) VALUES (?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tableType.getTableTypeName());
            ps.setInt(2, tableType.getCapacity());
            return ps.executeUpdate();
        }
    }

    public int update(TableType tableType) throws SQLException {
        String sql = "UPDATE TableType SET tableTypeName = ?, capacity = ? WHERE tableTypeId = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tableType.getTableTypeName());
            ps.setInt(2, tableType.getCapacity());
            ps.setInt(3, tableType.getTableTypeId());
            return ps.executeUpdate();
        }
    }

    public int delete(int tableTypeId) throws SQLException {
        String sql = "DELETE FROM TableType WHERE tableTypeId = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, tableTypeId);
            return ps.executeUpdate();
        }
    }
}
