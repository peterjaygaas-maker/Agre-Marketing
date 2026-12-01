package src;

public class Buyer {
    private final String id;
    private String name;
    private String email;
    private String phone;
    private String address;

    public Buyer(String id, String name, String email, String phone, String address) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.address = address;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getAddress() { return address; }

    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setAddress(String address) { this.address = address; }

    public String toCSVRow() {
        return id + "," + safe(name) + "," + safe(email) + "," + safe(phone) + "," + safe(address);
    }

    public static Buyer fromCSV(String line) {
        String[] t = line.split(",", -1);
        if (t.length < 5) return null;
        return new Buyer(t[0].trim(), t[1].trim(), t[2].trim(), t[3].trim(), t[4].trim());
    }

    private static String safe(String s) { return s == null ? "" : s.replace(',', ' '); }
}
