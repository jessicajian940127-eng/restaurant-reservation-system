package dao;

import model.Customer;
import util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CustomerDAO {
    public List<Customer> findAll() throws SQLException {
        String sql = "SELECT customerId, name, phone FROM Customer ORDER BY customerId";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Customer> customers = new ArrayList<>();
            while (rs.next()) {
                customers.add(mapCustomer(rs));
            }
            return customers;
        }
    }

    public List<Customer> search(String keyword) throws SQLException {
        String sql = "SELECT customerId, name, phone FROM Customer "
                + "WHERE name LIKE ? OR phone LIKE ? ORDER BY customerId";
        String value = "%" + keyword + "%";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, value);
            ps.setString(2, value);
            try (ResultSet rs = ps.executeQuery()) {
                List<Customer> customers = new ArrayList<>();
                while (rs.next()) {
                    customers.add(mapCustomer(rs));
                }
                return customers;
            }
        }
    }

    public int insert(Customer customer) throws SQLException {
        String sql = "INSERT INTO Customer (name, phone) VALUES (?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, customer.getName());
            ps.setString(2, customer.getPhone());
            return ps.executeUpdate();
        }
    }

    public int update(Customer customer) throws SQLException {
        String sql = "UPDATE Customer SET name = ?, phone = ? WHERE customerId = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, customer.getName());
            ps.setString(2, customer.getPhone());
            ps.setInt(3, customer.getCustomerId());
            return ps.executeUpdate();
        }
    }

    public int delete(int customerId) throws SQLException {
        String sql = "DELETE FROM Customer WHERE customerId = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            return ps.executeUpdate();
        }
    }

    private Customer mapCustomer(ResultSet rs) throws SQLException {
        return new Customer(
                rs.getInt("customerId"),
                rs.getString("name"),
                rs.getString("phone")
        );
    }
}
