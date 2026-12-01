package src;

public class MarketItem extends AbstractMarketItem {
    public MarketItem(String productId, String farmerName, String location, String productName, String category, double pricePerKg, int quantityAvailable, String harvestDate) {
        super(productId, farmerName, location, productName, category, pricePerKg, quantityAvailable, harvestDate);
    }

    // Business Logic updates (CRUD modifications)
    public void updateStockAndPrice(double newPrice, int newQty) {
        setPricePerKg(newPrice);
        setQuantityAvailable(newQty);
    }
}
