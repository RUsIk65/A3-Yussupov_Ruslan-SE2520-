package restaurant.model;

import restaurant.model.interfaces.Priced;
import restaurant.model.interfaces.Validatable;

import java.math.BigDecimal;

public class MenuItem extends BaseEntity implements Validatable, Priced {
    private BigDecimal price;
    private boolean available = true;

    public MenuItem() {}

    public MenuItem(int id, String name, BigDecimal price, boolean available) {
        super(id, name);
        this.price = price;
        this.available = available;
    }

    @Override
    public String entityType() {
        return "MenuItem";
    }

    @Override
    public String describe() {
        return shortLabel() + " | price=" + price + " | available=" + available;
    }

    @Override
    public void validate() {
        if (getName() == null || getName().isBlank()) {
            throw new IllegalArgumentException("Menu item name must not be blank");
        }
        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Menu item price must be > 0");
        }
    }

    @Override
    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) { this.price = price; }

    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }
}
