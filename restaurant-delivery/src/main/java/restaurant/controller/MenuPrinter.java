package restaurant.controller;

public final class MenuPrinter {
    private MenuPrinter() {}

    public static void printMainMenu() {
        System.out.println("\n=== Restaurant / Delivery ===");
        System.out.println("1) Customers");
        System.out.println("2) Menu items");
        System.out.println("3) Orders");
        System.out.println("0) Exit");
    }

    public static void printCustomersMenu() {
        System.out.println("\n--- Customers ---");
        System.out.println("1) Create");
        System.out.println("2) List all");
        System.out.println("3) Get by id");
        System.out.println("4) Update");
        System.out.println("5) Delete");
        System.out.println("0) Back");
    }

    public static void printMenuItemsMenu() {
        System.out.println("\n--- Menu items ---");
        System.out.println("1) Create");
        System.out.println("2) List all");
        System.out.println("3) Get by id");
        System.out.println("4) Update");
        System.out.println("5) Delete");
        System.out.println("0) Back");
    }

    public static void printOrdersMenu() {
        System.out.println("\n--- Orders ---");
        System.out.println("1) Create order");
        System.out.println("2) List orders");
        System.out.println("3) Show order details");
        System.out.println("4) Add item to order");
        System.out.println("5) Remove item from order");
        System.out.println("6) Update item quantity");
        System.out.println("7) Update order status");
        System.out.println("8) Delete order");
        System.out.println("0) Back");
    }
}
