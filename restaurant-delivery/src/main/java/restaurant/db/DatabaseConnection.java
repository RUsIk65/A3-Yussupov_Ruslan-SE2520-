package restaurant.db;

import restaurant.exceptions.DatabaseOperationException;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class DatabaseConnection {
    private static volatile boolean initialized = false;
    private static String url;
    private static String user;
    private static String password;

    private DatabaseConnection() {}

    public static void init() {
        if (initialized) return;
        synchronized (DatabaseConnection.class) {
            if (initialized) return;
            Properties props = new Properties();
            try (InputStream is = DatabaseConnection.class.getClassLoader().getResourceAsStream("application.properties")) {
                if (is == null) {
                    throw new DatabaseOperationException("application.properties not found in resources");
                }
                props.load(is);
                url = props.getProperty("db.url");
                user = props.getProperty("db.user");
                password = props.getProperty("db.password");

                if (url == null || url.isBlank()) {
                    throw new DatabaseOperationException("db.url is missing in application.properties");
                }
                initialized = true;
            } catch (Exception e) {
                throw new DatabaseOperationException("Failed to load DB configuration", e);
            }
        }
    }

    public static Connection getConnection() {
        if (!initialized) init();
        try {
            return DriverManager.getConnection(url, user, password);
        } catch (SQLException e) {
            throw new DatabaseOperationException("Failed to get DB connection", e);
        }
    }
}
