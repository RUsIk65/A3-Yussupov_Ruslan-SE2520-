package restaurant.repository;

import restaurant.db.DatabaseConnection;
import restaurant.exceptions.DatabaseOperationException;
import restaurant.model.Customer;
import restaurant.model.Order;
import restaurant.model.OrderStatus;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class OrderRepository {

    public Order create(Order order) {
        String sql = "INSERT INTO orders(customer_id, status, notes) VALUES (?,?,?) RETURNING id, created_at";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, order.getCustomer().getId());
            ps.setString(2, order.getStatus().name());
            ps.setString(3, order.getNotes());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    order.setId(rs.getInt("id"));
                    Timestamp ts = rs.getTimestamp("created_at");
                    if (ts != null) order.setCreatedAt(ts.toLocalDateTime());
                    return order;
                }
                throw new DatabaseOperationException("Failed to insert order (no id returned)");
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException("DB error while creating order", e);
        }
    }

    public List<Order> getAllBasic() {
        String sql = "SELECT o.id, o.customer_id, o.status, o.created_at, o.notes, c.name AS customer_name, c.phone AS customer_phone, c.address AS customer_address " +
                     "FROM orders o JOIN customers c ON c.id = o.customer_id ORDER BY o.id";
        List<Order> out = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) out.add(mapBasic(rs));
            return out;
        } catch (SQLException e) {
            throw new DatabaseOperationException("DB error while reading orders", e);
        }
    }

    public List<Order> getAll() {
        return getAllBasic();
    }

    public Optional<Order> getById(int id) {
        return getByIdBasic(id);
    }

    public void update(int id, Order updated) {
        String sql = "UPDATE orders SET customer_id=?, status=?, notes=? WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, updated.getCustomer().getId());
            ps.setString(2, updated.getStatus().name());
            ps.setString(3, updated.getNotes());
            ps.setInt(4, id);
            int n = ps.executeUpdate();
            if (n == 0) throw new DatabaseOperationException("No order updated (id not found): " + id);
        } catch (SQLException e) {
            throw new DatabaseOperationException("DB error while updating order", e);
        }
    }

    public Optional<Order> getByIdBasic(int id) {
        String sql = "SELECT o.id, o.customer_id, o.status, o.created_at, o.notes, c.name AS customer_name, c.phone AS customer_phone, c.address AS customer_address " +
                     "FROM orders o JOIN customers c ON c.id = o.customer_id WHERE o.id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapBasic(rs));
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException("DB error while reading order by id", e);
        }
    }

    public void updateStatus(int id, OrderStatus status) {
        String sql = "UPDATE orders SET status=? WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setInt(2, id);
            int n = ps.executeUpdate();
            if (n == 0) throw new DatabaseOperationException("No order updated (id not found): " + id);
        } catch (SQLException e) {
            throw new DatabaseOperationException("DB error while updating order status", e);
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM orders WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            int n = ps.executeUpdate();
            if (n == 0) throw new DatabaseOperationException("No order deleted (id not found): " + id);
        } catch (SQLException e) {
            throw new DatabaseOperationException("DB error while deleting order", e);
        }
    }

    private Order mapBasic(ResultSet rs) throws SQLException {
        Customer c = new Customer(
                rs.getInt("customer_id"),
                rs.getString("customer_name"),
                rs.getString("customer_phone"),
                rs.getString("customer_address")
        );
        Order o = new Order();
        o.setId(rs.getInt("id"));
        o.setCustomer(c);

        String st = rs.getString("status");
        if (st != null) o.setStatus(OrderStatus.valueOf(st));

        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) o.setCreatedAt(ts.toLocalDateTime());

        o.setNotes(rs.getString("notes"));
        return o;
    }
}
