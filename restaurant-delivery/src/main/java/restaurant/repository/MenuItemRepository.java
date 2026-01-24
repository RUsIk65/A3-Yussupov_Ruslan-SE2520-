package restaurant.repository;

import restaurant.db.DatabaseConnection;
import restaurant.exceptions.DatabaseOperationException;
import restaurant.model.MenuItem;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MenuItemRepository {

    public MenuItem create(MenuItem item) {
        String sql = "INSERT INTO menu_items(name, price, is_available) VALUES (?,?,?) RETURNING id";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, item.getName());
            ps.setBigDecimal(2, item.getPrice());
            ps.setBoolean(3, item.isAvailable());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    item.setId(rs.getInt(1));
                    return item;
                }
                throw new DatabaseOperationException("Failed to insert menu item (no id returned)");
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException("DB error while creating menu item", e);
        }
    }

    public List<MenuItem> getAll() {
        String sql = "SELECT id, name, price, is_available FROM menu_items ORDER BY id";
        List<MenuItem> out = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) out.add(map(rs));
            return out;
        } catch (SQLException e) {
            throw new DatabaseOperationException("DB error while reading menu items", e);
        }
    }

    public Optional<MenuItem> getById(int id) {
        String sql = "SELECT id, name, price, is_available FROM menu_items WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(map(rs));
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException("DB error while reading menu item by id", e);
        }
    }

    public boolean existsByName(String name) {
        String sql = "SELECT 1 FROM menu_items WHERE name = ? LIMIT 1";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException("DB error while checking menu item by name", e);
        }
    }

    public void update(int id, MenuItem updated) {
        String sql = "UPDATE menu_items SET name=?, price=?, is_available=? WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, updated.getName());
            ps.setBigDecimal(2, updated.getPrice());
            ps.setBoolean(3, updated.isAvailable());
            ps.setInt(4, id);
            int n = ps.executeUpdate();
            if (n == 0) throw new DatabaseOperationException("No menu item updated (id not found): " + id);
        } catch (SQLException e) {
            throw new DatabaseOperationException("DB error while updating menu item", e);
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM menu_items WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            int n = ps.executeUpdate();
            if (n == 0) throw new DatabaseOperationException("No menu item deleted (id not found): " + id);
        } catch (SQLException e) {
            throw new DatabaseOperationException("DB error while deleting menu item", e);
        }
    }

    private MenuItem map(ResultSet rs) throws SQLException {
        return new MenuItem(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getBigDecimal("price"),
                rs.getBoolean("is_available")
        );
    }
}
