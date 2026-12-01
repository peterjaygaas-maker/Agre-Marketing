package src;

import java.io.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class OrderRepository implements CrudOperations<Order> {
    private final List<Order> orders = new ArrayList<>();
    private final String csvFile;
    private final boolean useDb;

    public OrderRepository(String csvFile) {
        this.csvFile = csvFile;
        this.useDb = DBHelper.ensureDatabase();
        if (useDb) loadFromDB(); else load();
    }

    @Override
    public void create(Order o) {
        if (o == null) return;
        if (useDb) {
            try (Connection c = DBHelper.getConnection(); PreparedStatement p = c.prepareStatement("INSERT INTO orders(id,buyer_id,product_id,quantity,unit_price,order_date) VALUES(?,?,?,?,?,?)")) {
                p.setString(1, o.getId()); p.setString(2, o.getBuyerId()); p.setString(3, o.getProductId()); p.setInt(4, o.getQuantity()); p.setDouble(5, o.getUnitPrice()); p.setString(6, o.getOrderDate()); p.executeUpdate();
            } catch (SQLException ignored) {}
        } else {
            orders.add(o);
            commit();
        }
    }

    @Override
    public List<Order> readAll() { return useDb ? Collections.unmodifiableList(loadFromDB()) : Collections.unmodifiableList(orders); }

    @Override
    public boolean update(Order item) { return false; }

    @Override
    public boolean delete(Order item) { return false; }

    @Override
    public Order findById(String id) {
        if (id == null) return null;
        if (useDb) {
            try (Connection c = DBHelper.getConnection(); PreparedStatement p = c.prepareStatement("SELECT id,buyer_id,product_id,quantity,unit_price,order_date FROM orders WHERE id=?")) {
                p.setString(1, id);
                try (ResultSet rs = p.executeQuery()) {
                    if (rs.next()) return new Order(rs.getString(1), rs.getString(2), rs.getString(3), rs.getInt(4), rs.getDouble(5), rs.getString(6));
                }
            } catch (SQLException ignored) {}
            return null;
        }
        for (Order o : orders) if (o.getId().equals(id)) return o;
        return null;
    }

    private void load() {
        orders.clear();
        File f = new File(csvFile);
        if (!f.exists()) return;
        try (BufferedReader r = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = r.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                Order o = Order.fromCSV(line);
                if (o != null) orders.add(o);
            }
        } catch (IOException ignored) {}
    }

    private void commit() {
        try (PrintWriter w = new PrintWriter(new FileWriter(csvFile))) {
            for (Order o : orders) w.println(o.toCSVRow());
        } catch (IOException ignored) {}
    }

    private List<Order> loadFromDB() {
        List<Order> out = new ArrayList<>();
        try (Connection c = DBHelper.getConnection(); PreparedStatement p = c.prepareStatement("SELECT id,buyer_id,product_id,quantity,unit_price,order_date FROM orders")) {
            try (ResultSet rs = p.executeQuery()) {
                while (rs.next()) out.add(new Order(rs.getString(1), rs.getString(2), rs.getString(3), rs.getInt(4), rs.getDouble(5), rs.getString(6)));
            }
        } catch (SQLException ignored) {}
        return out;
    }
}
