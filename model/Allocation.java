package model;
import java.time.LocalDateTime;

public class Allocation {
    private final ReplenishmentRequest request;
    private final DistributionCentre source;
    private final int quantity;
    private final LocalDateTime timestamp;

    public Allocation(ReplenishmentRequest request, DistributionCentre source, int quantity, LocalDateTime timestamp) {
        this.request = request; this.source = source;
        this.quantity = quantity; this.timestamp = timestamp;
    }
    public ReplenishmentRequest getRequest() { return request; }
    public DistributionCentre getSource() { return source; }
    public int getQuantity() { return quantity; }
    public LocalDateTime getTimestamp() { return timestamp; }
}