package restaurant;

import restaurant.controller.ConsoleController;
import restaurant.db.DatabaseConnection;

public class Main {
    public static void main(String[] args) {
        DatabaseConnection.init();

        ConsoleController controller = new ConsoleController();
        controller.run();
    }
}
