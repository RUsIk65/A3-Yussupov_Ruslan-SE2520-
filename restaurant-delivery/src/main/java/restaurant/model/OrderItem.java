package restaurant.model;

import restaurant.model.interfaces.Priced;
import restaurant.model.interfaces.Validatable;

import java.math.BigDecimal;

public class OrderItem implements Validatable, Priced {
    private int id;
    private int orderId;

    private MenuItem menuItem;

    private int qty;
    private BigDecimal unitPrice;

    public OrderItem() {}

    public OrderItem(int id, int orderId, MenuItem menuItem, int qty, BigDecimal unitPrice) {
        this.id = id;
        this.orderId = orderId;
        this.menuItem = menuItem;
        this.qty = qty;
        this.unitPrice = unitPrice;
    }

    @Override
    public void validate() {
        if (menuItem == null || menuItem.getId() <= 0) {
            throw new IllegalArgumentException("OrderItem requires a valid menuItem");
        }
        if (qty <= 0) {
            throw new IllegalArgumentException("OrderItem qty must be > 0");
        }
        if (unitPrice == null || unitPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("OrderItem unitPrice must be > 0");
        }
    }

    @Override
    public BigDecimal getPrice() {
        if (unitPrice == null) return BigDecimal.ZERO;
        return unitPrice.multiply(BigDecimal.valueOf(qty));
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getOrderId() { return orderId; }
    public void setOrderId(int orderId) { this.orderId = orderId; }

    public MenuItem getMenuItem() { return menuItem; }
    public void setMenuItem(MenuItem menuItem) { this.menuItem = menuItem; }

    public int getQty() { return qty; }
    public void setQty(int qty) { this.qty = qty; }

    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }
}
