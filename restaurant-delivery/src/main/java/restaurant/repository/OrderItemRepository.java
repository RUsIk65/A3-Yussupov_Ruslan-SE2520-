package restaurant.repository;

import restaurant.db.DatabaseConnection;
import restaurant.exceptions.DatabaseOperationException;
import restaurant.model.MenuItem;
import restaurant.model.OrderItem;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderItemRepository {

    public OrderItem create(OrderItem item) {
        return addItem(item);
    }

    public List<OrderItem> getAll() {
        String sql = "SELECT oi.id, oi.order_id, oi.menu_item_id, oi.qty, oi.unit_price, " +
                "m.name AS menu_name, m.price AS menu_price, m.is_available AS menu_available " +
                "FROM order_items oi JOIN menu_items m ON m.id = oi.menu_item_id ORDER BY oi.id";
        List<OrderItem> out = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) out.add(map(rs));
            return out;
        } catch (SQLException e) {
            throw new DatabaseOperationException("DB error while reading order items", e);
        }
    }

    public java.util.Optional<OrderItem> getById(int id) {
        String sql = "SELECT oi.id, oi.order_id, oi.menu_item_id, oi.qty, oi.unit_price, " +
                "m.name AS menu_name, m.price AS menu_price, m.is_available AS menu_available " +
                "FROM order_items oi JOIN menu_items m ON m.id = oi.menu_item_id WHERE oi.id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return java.util.Optional.of(map(rs));
                return java.util.Optional.empty();
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException("DB error while reading order item by id", e);
        }
    }

    public void update(int id, OrderItem updated) {
        String sql = "UPDATE order_items SET order_id=?, menu_item_id=?, qty=?, unit_price=? WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, updated.getOrderId());
            ps.setInt(2, updated.getMenuItem().getId());
            ps.setInt(3, updated.getQty());
            ps.setBigDecimal(4, updated.getUnitPrice());
            ps.setInt(5, id);
            int n = ps.executeUpdate();
            if (n == 0) throw new DatabaseOperationException("No order item updated (id not found): " + id);
        } catch (SQLException e) {
            throw new DatabaseOperationException("DB error while updating order item", e);
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM order_items WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            int n = ps.executeUpdate();
            if (n == 0) throw new DatabaseOperationException("No order item deleted (id not found): " + id);
        } catch (SQLException e) {
            throw new DatabaseOperationException("DB error while deleting order item", e);
        }
    }

    public void updateQty(int orderId, int menuItemId, int qty) {
        String sql = "UPDATE order_items SET qty=? WHERE order_id=? AND menu_item_id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, qty);
            ps.setInt(2, orderId);
            ps.setInt(3, menuItemId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseOperationException("DB error while updating order item qty", e);
        }
    }

    public OrderItem addItem(OrderItem item) {
        String sql = "INSERT INTO order_items(order_id, menu_item_id, qty, unit_price) VALUES (?,?,?,?) RETURNING id";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, item.getOrderId());
            ps.setInt(2, item.getMenuItem().getId());
            ps.setInt(3, item.getQty());
            ps.setBigDecimal(4, item.getUnitPrice());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    item.setId(rs.getInt(1));
                    return item;
                }
                throw new DatabaseOperationException("Failed to insert order item (no id returned)");
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException("DB error while adding order item", e);
        }
    }

    public List<OrderItem> getByOrderId(int orderId) {
        String sql = "SELECT oi.id, oi.order_id, oi.menu_item_id, oi.qty, oi.unit_price, " +
                     "m.name AS menu_name, m.price AS menu_price, m.is_available AS menu_available " +
                     "FROM order_items oi JOIN menu_items m ON m.id = oi.menu_item_id WHERE oi.order_id = ? ORDER BY oi.id";
        List<OrderItem> out = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) out.add(map(rs));
            }
            return out;
        } catch (SQLException e) {
            throw new DatabaseOperationException("DB error while reading order items", e);
        }
    }

    public void removeItem(int orderId, int menuItemId) {
        String sql = "DELETE FROM order_items WHERE order_id=? AND menu_item_id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            ps.setInt(2, menuItemId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseOperationException("DB error while removing order item", e);
        }
    }

    private OrderItem map(ResultSet rs) throws SQLException {
        MenuItem mi = new MenuItem(
                rs.getInt("menu_item_id"),
                rs.getString("menu_name"),
                rs.getBigDecimal("menu_price"),
                rs.getBoolean("menu_available")
        );
        OrderItem oi = new OrderItem();
        oi.setId(rs.getInt("id"));
        oi.setOrderId(rs.getInt("order_id"));
        oi.setMenuItem(mi);
        oi.setQty(rs.getInt("qty"));
        oi.setUnitPrice(rs.getBigDecimal("unit_price"));
        return oi;
    }
}
