package src;

import java.io.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class BuyerRepository implements CrudOperations<Buyer> {
    private final List<Buyer> buyers = new ArrayList<>();
    private final String csvFile;
    private final boolean useDb;

    public BuyerRepository(String csvFile) {
        this.csvFile = csvFile;
        this.useDb = DBHelper.ensureDatabase();
        if (useDb) loadFromDB(); else load();
    }

    @Override
    public void create(Buyer b) {
        if (b == null || findById(b.getId()) != null) return;
        if (useDb) {
            try (Connection c = DBHelper.getConnection(); PreparedStatement p = c.prepareStatement("INSERT INTO buyers(id,name,email,phone,address) VALUES(?,?,?,?,?)")) {
                p.setString(1, b.getId()); p.setString(2, b.getName()); p.setString(3, b.getEmail()); p.setString(4, b.getPhone()); p.setString(5, b.getAddress()); p.executeUpdate();
            } catch (SQLException ignored) {}
        } else {
            buyers.add(b);
            commit();
        }
    }

    @Override
    public List<Buyer> readAll() { return useDb ? Collections.unmodifiableList(loadFromDB()) : Collections.unmodifiableList(buyers); }

    @Override
    public boolean update(Buyer b) {
        if (b == null) return false;
        if (useDb) {
            try (Connection c = DBHelper.getConnection(); PreparedStatement p = c.prepareStatement("UPDATE buyers SET name=?,email=?,phone=?,address=? WHERE id=?")) {
                p.setString(1, b.getName()); p.setString(2, b.getEmail()); p.setString(3, b.getPhone()); p.setString(4, b.getAddress()); p.setString(5, b.getId());
                return p.executeUpdate() > 0;
            } catch (SQLException ignored) { return false; }
        } else {
            for (int i = 0; i < buyers.size(); i++) {
                if (buyers.get(i).getId().equals(b.getId())) { buyers.set(i, b); commit(); return true; }
            }
            return false;
        }
    }

    @Override
    public boolean delete(Buyer b) {
        if (b == null) return false;
        if (useDb) {
            try (Connection c = DBHelper.getConnection(); PreparedStatement p = c.prepareStatement("DELETE FROM buyers WHERE id=?")) {
                p.setString(1, b.getId()); return p.executeUpdate() > 0;
            } catch (SQLException ignored) { return false; }
        } else {
            boolean removed = buyers.remove(b);
            if (removed) commit();
            return removed;
        }
    }

    @Override
    public Buyer findById(String id) {
        if (id == null) return null;
        if (useDb) {
            try (Connection c = DBHelper.getConnection(); PreparedStatement p = c.prepareStatement("SELECT id,name,email,phone,address FROM buyers WHERE id=?")) {
                p.setString(1, id);
                try (ResultSet rs = p.executeQuery()) {
                    if (rs.next()) return new Buyer(rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getString(5));
                }
            } catch (SQLException ignored) {}
            return null;
        }
        for (Buyer b : buyers) if (id.equals(b.getId())) return b;
        return null;
    }

    private void load() {
        buyers.clear();
        File f = new File(csvFile);
        if (!f.exists()) return;
        try (BufferedReader r = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = r.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                Buyer b = Buyer.fromCSV(line);
                if (b != null) buyers.add(b);
            }
        } catch (IOException ignored) {}
    }

    private void commit() {
        try (PrintWriter w = new PrintWriter(new FileWriter(csvFile))) {
            for (Buyer b : buyers) w.println(b.toCSVRow());
        } catch (IOException ignored) {}
    }

    private List<Buyer> loadFromDB() {
        List<Buyer> out = new ArrayList<>();
        try (Connection c = DBHelper.getConnection(); PreparedStatement p = c.prepareStatement("SELECT id,name,email,phone,address FROM buyers")) {
            try (ResultSet rs = p.executeQuery()) {
                while (rs.next()) out.add(new Buyer(rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getString(5)));
            }
        } catch (SQLException ignored) {}
        return out;
    }
}
