package restaurant.repository;

import restaurant.db.DatabaseConnection;
import restaurant.exceptions.DatabaseOperationException;
import restaurant.model.Customer;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CustomerRepository {

    public Customer create(Customer customer) {
        String sql = "INSERT INTO customers(name, phone, address) VALUES (?,?,?) RETURNING id";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, customer.getName());
            ps.setString(2, customer.getPhone());
            ps.setString(3, customer.getAddress());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    customer.setId(rs.getInt(1));
                    return customer;
                }
                throw new DatabaseOperationException("Failed to insert customer (no id returned)");
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException("DB error while creating customer", e);
        }
    }

    public List<Customer> getAll() {
        String sql = "SELECT id, name, phone, address FROM customers ORDER BY id";
        List<Customer> out = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                out.add(map(rs));
            }
            return out;
        } catch (SQLException e) {
            throw new DatabaseOperationException("DB error while reading customers", e);
        }
    }

    public Optional<Customer> getById(int id) {
        String sql = "SELECT id, name, phone, address FROM customers WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(map(rs));
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException("DB error while reading customer by id", e);
        }
    }

    public boolean existsByPhone(String phone) {
        String sql = "SELECT 1 FROM customers WHERE phone = ? LIMIT 1";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, phone);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException("DB error while checking customer by phone", e);
        }
    }

    public void update(int id, Customer updated) {
        String sql = "UPDATE customers SET name=?, phone=?, address=? WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, updated.getName());
            ps.setString(2, updated.getPhone());
            ps.setString(3, updated.getAddress());
            ps.setInt(4, id);
            int n = ps.executeUpdate();
            if (n == 0) throw new DatabaseOperationException("No customer updated (id not found): " + id);
        } catch (SQLException e) {
            throw new DatabaseOperationException("DB error while updating customer", e);
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM customers WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            int n = ps.executeUpdate();
            if (n == 0) throw new DatabaseOperationException("No customer deleted (id not found): " + id);
        } catch (SQLException e) {
            throw new DatabaseOperationException("DB error while deleting customer", e);
        }
    }

    private Customer map(ResultSet rs) throws SQLException {
        return new Customer(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("phone"),
                rs.getString("address")
        );
    }
}
