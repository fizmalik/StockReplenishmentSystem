package model;
import java.time.LocalDateTime;

public class StockRecord {
    private final String locationId;
    private final String productCode;
    private final int quantityChange;   // positive = delivery, negative = allocation or sale
    private final LocalDateTime timestamp;

    public StockRecord(String locationId, String productCode, int quantityChange, LocalDateTime timestamp) {
        this.locationId = locationId; this.productCode = productCode;
        this.quantityChange = quantityChange; this.timestamp = timestamp;
    }
    public String getLocationId() { return locationId; }
    public String getProductCode() { return productCode; }
    public int getQuantityChange() { return quantityChange; }
    public LocalDateTime getTimestamp() { return timestamp; }
}