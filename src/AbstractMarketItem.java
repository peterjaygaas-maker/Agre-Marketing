package src;

public abstract class AbstractMarketItem {
    private final String productId;
    private final String farmerName;
    private final String location;
    private final String productName;
    private final String category;
    private double pricePerKg;
    private int quantityAvailable;
    private final String harvestDate;

    protected AbstractMarketItem(String productId, String farmerName, String location, String productName, String category,
                                 double pricePerKg, int quantityAvailable, String harvestDate) {
        this.productId = productId;
        this.farmerName = farmerName;
        this.location = location;
        this.productName = productName;
        this.category = category == null || category.isBlank() ? "Uncategorized" : category;
        this.pricePerKg = pricePerKg;
        this.quantityAvailable = quantityAvailable;
        this.harvestDate = harvestDate;
    }

    public String getProductId() {
        return productId;
    }

    public String getFarmerName() {
        return farmerName;
    }

    public String getLocation() {
        return location;
    }

    public String getProductName() {
        return productName;
    }

    public String getCategory() {
        return category;
    }

    public double getPricePerKg() {
        return pricePerKg;
    }

    public int getQuantityAvailable() {
        return quantityAvailable;
    }

    public String getHarvestDate() {
        return harvestDate;
    }

    protected void setPricePerKg(double pricePerKg) {
        this.pricePerKg = pricePerKg;
    }

    protected void setQuantityAvailable(int quantityAvailable) {
        this.quantityAvailable = quantityAvailable;
    }

    public String toCSVRow() {
        return productId + "," + farmerName + "," + location + "," + productName + "," + category + "," + pricePerKg + "," + quantityAvailable + "," + harvestDate;
    }

    public String getSummary() {
        return productId + " - " + productName + " by " + farmerName + " (" + category + ")";
    }
}
