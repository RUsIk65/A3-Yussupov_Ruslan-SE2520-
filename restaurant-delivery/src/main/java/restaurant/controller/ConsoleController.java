package restaurant.controller;

import restaurant.exceptions.DatabaseOperationException;
import restaurant.exceptions.InvalidInputException;
import restaurant.exceptions.ResourceNotFoundException;
import restaurant.model.Customer;
import restaurant.model.MenuItem;
import restaurant.model.Order;
import restaurant.model.OrderItem;
import restaurant.model.OrderStatus;
import restaurant.service.CustomerService;
import restaurant.service.MenuItemService;
import restaurant.service.OrderService;
import restaurant.util.Input;

import java.math.BigDecimal;
import java.util.List;

public class ConsoleController {

    private final CustomerService customerService = new CustomerService();
    private final MenuItemService menuItemService = new MenuItemService();
    private final OrderService orderService = new OrderService();

    public void run() {
        while (true) {
            MenuPrinter.printMainMenu();
            int choice = Input.readInt("Choose: ");
            try {
                switch (choice) {
                    case 1 -> customersLoop();
                    case 2 -> menuItemsLoop();
                    case 3 -> ordersLoop();
                    case 0 -> {
                        System.out.println("Bye!");
                        return;
                    }
                    default -> System.out.println("Unknown option.");
                }
            } catch (InvalidInputException | ResourceNotFoundException e) {
                System.out.println("ERROR: " + e.getMessage());
            } catch (DatabaseOperationException e) {
                System.out.println("DB ERROR: " + e.getMessage());
                if (e.getCause() != null) System.out.println("Cause: " + e.getCause().getMessage());
            } catch (RuntimeException e) {
                System.out.println("Unexpected error: " + e.getMessage());
            }
        }
    }

    private void customersLoop() {
        while (true) {
            MenuPrinter.printCustomersMenu();
            int c = Input.readInt("Choose: ");
            switch (c) {
                case 1 -> createCustomer();
                case 2 -> listCustomers();
                case 3 -> getCustomerById();
                case 4 -> updateCustomer();
                case 5 -> deleteCustomer();
                case 0 -> { return; }
                default -> System.out.println("Unknown option.");
            }
        }
    }

    private void menuItemsLoop() {
        while (true) {
            MenuPrinter.printMenuItemsMenu();
            int c = Input.readInt("Choose: ");
            switch (c) {
                case 1 -> createMenuItem();
                case 2 -> listMenuItems();
                case 3 -> getMenuItemById();
                case 4 -> updateMenuItem();
                case 5 -> deleteMenuItem();
                case 0 -> { return; }
                default -> System.out.println("Unknown option.");
            }
        }
    }

    private void ordersLoop() {
        while (true) {
            MenuPrinter.printOrdersMenu();
            int c = Input.readInt("Choose: ");
            switch (c) {
                case 1 -> createOrder();
                case 2 -> listOrders();
                case 3 -> showOrderDetails();
                case 4 -> addItemToOrder();
                case 5 -> removeItemFromOrder();
                case 6 -> updateOrderItemQty();
                case 7 -> updateOrderStatus();
                case 8 -> deleteOrder();
                case 0 -> { return; }
                default -> System.out.println("Unknown option.");
            }
        }
    }

    private void createCustomer() {
        String name = Input.readLine("Name: ");
        String phone = Input.readLine("Phone: ");
        String address = Input.readLine("Address (optional): ");

        Customer c = new Customer();
        c.setName(name);
        c.setPhone(phone);
        c.setAddress(address.isBlank() ? null : address);

        Customer created = customerService.create(c);

        System.out.println("Created: " + created.describe());
        System.out.println("Label (polymorphism via BaseEntity): " + created.shortLabel());
    }

    private void listCustomers() {
        List<Customer> list = customerService.getAll();
        if (list.isEmpty()) {
            System.out.println("(empty)");
            return;
        }
        list.forEach(x -> System.out.println(x.describe()));
    }

    private void getCustomerById() {
        int id = Input.readInt("Customer id: ");
        Customer c = customerService.getById(id);
        System.out.println(c.describe());
    }

    private void updateCustomer() {
        int id = Input.readInt("Customer id to update: ");
        String name = Input.readLine("New name: ");
        String phone = Input.readLine("New phone: ");
        String address = Input.readLine("New address (optional): ");

        Customer updated = new Customer();
        updated.setName(name);
        updated.setPhone(phone);
        updated.setAddress(address.isBlank() ? null : address);

        customerService.update(id, updated);
        System.out.println("Updated.");
    }

    private void deleteCustomer() {
        int id = Input.readInt("Customer id to delete: ");
        customerService.delete(id);
        System.out.println("Deleted.");
    }


    private void createMenuItem() {
        String name = Input.readLine("Item name: ");
        BigDecimal price = Input.readBigDecimal("Price: ");
        boolean available = Input.readYesNo("Available?");
        MenuItem item = new MenuItem();
        item.setName(name);
        item.setPrice(price);
        item.setAvailable(available);

        MenuItem created = menuItemService.create(item);
        System.out.println("Created: " + created.describe());
        System.out.println("Price via interface Priced: " + created.getPrice());
    }

    private void listMenuItems() {
        List<MenuItem> list = menuItemService.getAll();
        if (list.isEmpty()) {
            System.out.println("(empty)");
            return;
        }
        list.forEach(x -> System.out.println(x.describe()));
    }

    private void getMenuItemById() {
        int id = Input.readInt("MenuItem id: ");
        MenuItem item = menuItemService.getById(id);
        System.out.println(item.describe());
    }

    private void updateMenuItem() {
        int id = Input.readInt("MenuItem id to update: ");
        String name = Input.readLine("New name: ");
        BigDecimal price = Input.readBigDecimal("New price: ");
        boolean available = Input.readYesNo("Available?");
        MenuItem updated = new MenuItem();
        updated.setName(name);
        updated.setPrice(price);
        updated.setAvailable(available);

        menuItemService.update(id, updated);
        System.out.println("Updated.");
    }

    private void deleteMenuItem() {
        int id = Input.readInt("MenuItem id to delete: ");
        menuItemService.delete(id);
        System.out.println("Deleted.");
    }


    private void createOrder() {
        int customerId = Input.readInt("Customer id: ");
        String notes = Input.readLine("Notes (optional): ");
        Order order = orderService.createOrder(customerId, notes.isBlank() ? null : notes);
        System.out.println("Order created: id=" + order.getId() + " status=" + order.getStatus());
    }

    private void listOrders() {
        List<Order> orders = orderService.listOrdersBasic();
        if (orders.isEmpty()) {
            System.out.println("(empty)");
            return;
        }
        for (Order o : orders) {
            System.out.println("Order #" + o.getId() + " | customer=" + o.getCustomer().getName() + " | status=" + o.getStatus() + " | createdAt=" + o.getCreatedAt());
        }
    }

    private void showOrderDetails() {
        int orderId = Input.readInt("Order id: ");
        Order o = orderService.getOrderWithItems(orderId);
        System.out.println("Order #" + o.getId() + " | customer=" + o.getCustomer().getName() + " | status=" + o.getStatus());
        if (o.getNotes() != null) System.out.println("Notes: " + o.getNotes());

        if (o.getItems().isEmpty()) {
            System.out.println("(no items)");
        } else {
            for (OrderItem it : o.getItems()) {
                System.out.println("- " + it.getMenuItem().getName() + " x" + it.getQty() + " @ " + it.getUnitPrice() + " = " + it.getPrice());
            }
        }
        System.out.println("TOTAL: " + o.total());
    }

    private void addItemToOrder() {
        int orderId = Input.readInt("Order id: ");
        int menuItemId = Input.readInt("MenuItem id: ");
        int qty = Input.readInt("Quantity: ");
        orderService.addItem(orderId, menuItemId, qty);
        System.out.println("Item added.");
    }

    private void removeItemFromOrder() {
        int orderId = Input.readInt("Order id: ");
        int menuItemId = Input.readInt("MenuItem id to remove: ");
        orderService.removeItem(orderId, menuItemId);
        System.out.println("Item removed (if existed).");
    }

    private void updateOrderItemQty() {
        int orderId = Input.readInt("Order id: ");
        int menuItemId = Input.readInt("MenuItem id: ");
        int qty = Input.readInt("New quantity: ");
        orderService.updateItemQty(orderId, menuItemId, qty);
        System.out.println("Item quantity updated (if existed).");
    }

    private void updateOrderStatus() {
        int orderId = Input.readInt("Order id: ");
        System.out.println("Statuses: CREATED, PAID, COOKING, DELIVERING, DONE, CANCELLED");
        String s = Input.readLine("New status: ").trim().toUpperCase();
        OrderStatus st = OrderStatus.valueOf(s);
        orderService.updateStatus(orderId, st);
        System.out.println("Status updated.");
    }

    private void deleteOrder() {
        int orderId = Input.readInt("Order id to delete: ");
        orderService.deleteOrder(orderId);
        System.out.println("Deleted.");
    }
}
