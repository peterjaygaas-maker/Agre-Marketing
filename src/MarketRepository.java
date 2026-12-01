package src;

import java.io.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MarketRepository implements CrudOperations<MarketItem> {
    private final List<MarketItem> items = new ArrayList<>();
    private final String csvFilePath;
    private final boolean useDb;

    public MarketRepository(String csvFilePath) {
        this.csvFilePath = csvFilePath;
        this.useDb = DBHelper.ensureDatabase();
        if (useDb) loadDatasetFromDB();
        else loadDatasetFromCSV();
    }

    @Override
    public void create(MarketItem item) {
        if (item == null || findById(item.getProductId()) != null) {
            return;
        }
        if (useDb) {
            try (Connection c = DBHelper.getConnection(); PreparedStatement p = c.prepareStatement("INSERT INTO market_items(product_id,farmer_name,location,product_name,category,price_per_kg,quantity_available,harvest_date) VALUES(?,?,?,?,?,?,?,?)")) {
                p.setString(1, item.getProductId());
                p.setString(2, item.getFarmerName());
                p.setString(3, item.getLocation());
                p.setString(4, item.getProductName());
                p.setString(5, item.getCategory());
                p.setDouble(6, item.getPricePerKg());
                p.setInt(7, item.getQuantityAvailable());
                p.setString(8, item.getHarvestDate());
                p.executeUpdate();
            } catch (SQLException ignored) {
            }
        } else {
            items.add(item);
            commitDatasetToCSV();
        }
    }

    @Override
    public List<MarketItem> readAll() {
        if (useDb) {
            return Collections.unmodifiableList(loadDatasetFromDB());
        }
        return Collections.unmodifiableList(items);
    }

    @Override
    public boolean update(MarketItem item) {
        if (item == null) return false;
        if (useDb) {
            try (Connection c = DBHelper.getConnection(); PreparedStatement p = c.prepareStatement("UPDATE market_items SET farmer_name=?, location=?, product_name=?, category=?, price_per_kg=?, quantity_available=?, harvest_date=? WHERE product_id=?")) {
                p.setString(1, item.getFarmerName());
                p.setString(2, item.getLocation());
                p.setString(3, item.getProductName());
                p.setString(4, item.getCategory());
                p.setDouble(5, item.getPricePerKg());
                p.setInt(6, item.getQuantityAvailable());
                p.setString(7, item.getHarvestDate());
                p.setString(8, item.getProductId());
                return p.executeUpdate() > 0;
            } catch (SQLException ignored) {
                return false;
            }
        } else {
            if (items.contains(item)) {
                commitDatasetToCSV();
                return true;
            }
            return false;
        }
    }

    @Override
    public boolean delete(MarketItem item) {
        if (item == null) return false;
        if (useDb) {
            try (Connection c = DBHelper.getConnection(); PreparedStatement p = c.prepareStatement("DELETE FROM market_items WHERE product_id=?")) {
                p.setString(1, item.getProductId());
                return p.executeUpdate() > 0;
            } catch (SQLException ignored) {
                return false;
            }
        } else {
            boolean removed = items.remove(item);
            if (removed) commitDatasetToCSV();
            return removed;
        }
    }

    @Override
    public MarketItem findById(String id) {
        if (id == null) return null;
        if (useDb) {
            try (Connection c = DBHelper.getConnection(); PreparedStatement p = c.prepareStatement("SELECT product_id,farmer_name,location,product_name,category,price_per_kg,quantity_available,harvest_date FROM market_items WHERE product_id=?")) {
                p.setString(1, id);
                try (ResultSet rs = p.executeQuery()) {
                    if (rs.next()) {
                        return new MarketItem(rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getString(5), rs.getDouble(6), rs.getInt(7), rs.getString(8));
                    }
                }
            } catch (SQLException ignored) {
            }
            return null;
        }
        for (MarketItem item : items) if (id.equals(item.getProductId())) return item;
        return null;
    }

    private List<MarketItem> loadDatasetFromDB() {
        List<MarketItem> result = new ArrayList<>();
        try (Connection c = DBHelper.getConnection(); PreparedStatement p = c.prepareStatement("SELECT product_id,farmer_name,location,product_name,category,price_per_kg,quantity_available,harvest_date FROM market_items")) {
            try (ResultSet rs = p.executeQuery()) {
                while (rs.next()) {
                    result.add(new MarketItem(rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getString(5), rs.getDouble(6), rs.getInt(7), rs.getString(8)));
                }
            }
        } catch (SQLException ignored) {
        }
        return result;
    }

    private void loadDatasetFromCSV() {
        items.clear();
        File fileTarget = new File(csvFilePath);
        if (!fileTarget.exists()) {
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(fileTarget))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] tokens = line.split(",");
                if (tokens.length >= 8) {
                    items.add(new MarketItem(
                            tokens[0].trim(), tokens[1].trim(), tokens[2].trim(),
                            tokens[3].trim(), tokens[4].trim(),
                            Double.parseDouble(tokens[5].trim()), Integer.parseInt(tokens[6].trim()),
                            tokens[7].trim()
                    ));
                }
            }
        } catch (IOException ignored) {
        }
    }

    private void commitDatasetToCSV() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(csvFilePath))) {
            for (MarketItem item : items) {
                writer.println(item.toCSVRow());
            }
        } catch (IOException ignored) {
        }
    }
}
