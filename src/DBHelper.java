package src;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DBHelper {
    private static final String URL = "jdbc:sqlite:agri_market.db";
    private static boolean initialized = false;

    public static boolean ensureDatabase() {
        if (initialized) return true;
        try {
            // Try to load driver (will succeed if sqlite-jdbc jar is on classpath)
            try {
                Class.forName("org.sqlite.JDBC");
            } catch (ClassNotFoundException ignored) {
                // driver not present
                return false;
            }

            try (Connection c = getConnection(); Statement s = c.createStatement()) {
                s.executeUpdate("CREATE TABLE IF NOT EXISTS market_items (product_id TEXT PRIMARY KEY, farmer_name TEXT, location TEXT, product_name TEXT, category TEXT, price_per_kg REAL, quantity_available INTEGER, harvest_date TEXT)");
                s.executeUpdate("CREATE TABLE IF NOT EXISTS buyers (id TEXT PRIMARY KEY, name TEXT, email TEXT, phone TEXT, address TEXT)");
                s.executeUpdate("CREATE TABLE IF NOT EXISTS orders (id TEXT PRIMARY KEY, buyer_id TEXT, product_id TEXT, quantity INTEGER, unit_price REAL, order_date TEXT)");
            }
            initialized = true;
            return true;
        } catch (SQLException e) {
            return false;
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL);
    }
}
