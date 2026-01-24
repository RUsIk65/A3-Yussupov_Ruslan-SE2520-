package restaurant.service;

import restaurant.exceptions.InvalidInputException;
import restaurant.exceptions.ResourceNotFoundException;
import restaurant.model.*;
import restaurant.repository.OrderItemRepository;
import restaurant.repository.OrderRepository;
import restaurant.util.Validators;

import java.math.BigDecimal;
import java.util.List;

public class OrderService {
    private final OrderRepository orderRepo = new OrderRepository();
    private final OrderItemRepository itemRepo = new OrderItemRepository();

    private final CustomerService customerService = new CustomerService();
    private final MenuItemService menuItemService = new MenuItemService();

    public Order createOrder(int customerId, String notes) {
        Validators.requirePositiveInt(customerId, "Customer id must be > 0");
        Customer c = customerService.getById(customerId);

        Order order = new Order();
        order.setCustomer(c);
        order.setStatus(OrderStatus.CREATED);
        order.setNotes(notes);

        order.validate();
        return orderRepo.create(order);
    }

    public void addItem(int orderId, int menuItemId, int qty) {
        Validators.requirePositiveInt(orderId, "Order id must be > 0");
        Validators.requirePositiveInt(menuItemId, "Menu item id must be > 0");
        Validators.requirePositiveInt(qty, "Quantity must be > 0");

        Order o = getOrderWithItems(orderId);

        MenuItem mi = menuItemService.getById(menuItemId);
        if (!mi.isAvailable()) {
            throw new InvalidInputException("Menu item is not available: id=" + menuItemId);
        }

        BigDecimal unitPrice = mi.getPrice();

        OrderItem oi = new OrderItem();
        oi.setOrderId(o.getId());
        oi.setMenuItem(mi);
        oi.setQty(qty);
        oi.setUnitPrice(unitPrice);
        oi.validate();

        itemRepo.addItem(oi);
    }

    public Order getOrderWithItems(int orderId) {
        Validators.requirePositiveInt(orderId, "Order id must be > 0");
        Order o = orderRepo.getByIdBasic(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: id=" + orderId));
        List<OrderItem> items = itemRepo.getByOrderId(orderId);
        o.getItems().clear();
        o.getItems().addAll(items);
        return o;
    }

    public List<Order> listOrdersBasic() {
        return orderRepo.getAllBasic();
    }

    public void updateStatus(int orderId, OrderStatus newStatus) {
        Validators.requirePositiveInt(orderId, "Order id must be > 0");
        if (newStatus == null) throw new InvalidInputException("Status is null");

        Order current = getOrderWithItems(orderId);

        if (current.getStatus() == OrderStatus.DONE || current.getStatus() == OrderStatus.CANCELLED) {
            throw new InvalidInputException("Cannot change status after DONE/CANCELLED");
        }

        orderRepo.updateStatus(orderId, newStatus);
    }

    public void deleteOrder(int orderId) {
        Validators.requirePositiveInt(orderId, "Order id must be > 0");
        getOrderWithItems(orderId);
        orderRepo.delete(orderId);
    }

    public void removeItem(int orderId, int menuItemId) {
        Validators.requirePositiveInt(orderId, "Order id must be > 0");
        Validators.requirePositiveInt(menuItemId, "Menu item id must be > 0");
        getOrderWithItems(orderId);
        itemRepo.removeItem(orderId, menuItemId);
    }

    public void updateItemQty(int orderId, int menuItemId, int qty) {
        Validators.requirePositiveInt(orderId, "Order id must be > 0");
        Validators.requirePositiveInt(menuItemId, "Menu item id must be > 0");
        Validators.requirePositiveInt(qty, "Quantity must be > 0");

        getOrderWithItems(orderId);
        menuItemService.getById(menuItemId);

        itemRepo.updateQty(orderId, menuItemId, qty);
    }
}
