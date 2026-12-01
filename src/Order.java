package src;

public class Order {
    private final String id;
    private final String buyerId;
    private final String productId;
    private final int quantity;
    private final double unitPrice;
    private final String orderDate;

    public Order(String id, String buyerId, String productId, int quantity, double unitPrice, String orderDate) {
        this.id = id;
        this.buyerId = buyerId;
        this.productId = productId;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.orderDate = orderDate;
    }

    public String getId() { return id; }
    public String getBuyerId() { return buyerId; }
    public String getProductId() { return productId; }
    public int getQuantity() { return quantity; }
    public double getUnitPrice() { return unitPrice; }
    public String getOrderDate() { return orderDate; }

    public String toCSVRow() {
        return id + "," + buyerId + "," + productId + "," + quantity + "," + unitPrice + "," + orderDate;
    }

    public static Order fromCSV(String line) {
        String[] t = line.split(",", -1);
        if (t.length < 6) return null;
        return new Order(t[0].trim(), t[1].trim(), t[2].trim(), Integer.parseInt(t[3].trim()), Double.parseDouble(t[4].trim()), t[5].trim());
    }
}
