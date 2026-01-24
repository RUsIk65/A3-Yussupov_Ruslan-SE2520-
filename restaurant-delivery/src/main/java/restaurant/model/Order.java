package restaurant.model;

import restaurant.model.interfaces.Validatable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Order implements Validatable {
    private int id;

    private Customer customer;

    private OrderStatus status = OrderStatus.CREATED;
    private LocalDateTime createdAt;
    private String notes;

    private final List<OrderItem> items = new ArrayList<>();

    public Order() {}

    public Order(int id, Customer customer, OrderStatus status, LocalDateTime createdAt, String notes) {
        this.id = id;
        this.customer = customer;
        if (status != null) this.status = status;
        this.createdAt = createdAt;
        this.notes = notes;
    }

    @Override
    public void validate() {
        if (customer == null || customer.getId() <= 0) {
            throw new IllegalArgumentException("Order requires an existing customer");
        }
        if (status == null) {
            throw new IllegalArgumentException("Order status must not be null");
        }
    }

    public BigDecimal total() {
        BigDecimal sum = BigDecimal.ZERO;
        for (OrderItem it : items) {
            if (it != null) sum = sum.add(it.getPrice());
        }
        return sum;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) { this.customer = customer; }

    public OrderStatus getStatus() { return status; }
    public void setStatus(OrderStatus status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public List<OrderItem> getItems() { return items; }
}
