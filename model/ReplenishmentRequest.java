package model;

import java.time.Duration;
import java.time.LocalDateTime;

public class ReplenishmentRequest {
    private final String id;
    private final Store store;
    private final String productCode;
    private final int quantity;
    private final int currentStock;
    private final int priority;            // 1 (low) to 5 (urgent)
    private final int expectedDemand;
    private final LocalDateTime created;
    private final LocalDateTime deadline;
    private RequestStatus status = RequestStatus.PENDING;
    private int fulfilled = 0;

    public ReplenishmentRequest(String id, Store store, String productCode, int quantity,
            int currentStock, int priority, int expectedDemand,
            LocalDateTime created, LocalDateTime deadline) {
        this.id = id;
        this.store = store;
        this.productCode = productCode;
        this.quantity = quantity;
        this.currentStock = currentStock;
        this.priority = priority;
        this.expectedDemand = expectedDemand;
        this.created = created;
        this.deadline = deadline;
    }

    /** Higher score = served first. Combines priority, deadline urgency, stock-out risk and demand. */
    public double priorityScore(LocalDateTime now) {
        double hoursLeft = Duration.between(now, deadline).toMinutes() / 60.0;
        double urgency = hoursLeft <= 0 ? 50 : Math.max(0, 48 - hoursLeft) / 48.0 * 50;
        double risk = currentStock <= 0 ? 30
                : Math.max(0, 30.0 * (1 - (double) currentStock / quantity));
        double demand = Math.min(expectedDemand / 100.0, 1.0) * 20;
        return priority * 10 + urgency + risk + demand;
    }

    /** Units still needed. */
    public int remaining() {
        return quantity - fulfilled;
    }

    /** Record units delivered and update the status accordingly. */
    public void addFulfilled(int n) {
        fulfilled += n;
        status = remaining() == 0 ? RequestStatus.FULFILLED : RequestStatus.PARTIAL;
    }

    // Getters
    public String getId() { return id; }
    public Store getStore() { return store; }
    public String getProductCode() { return productCode; }
    public int getQuantity() { return quantity; }
    public int getCurrentStock() { return currentStock; }
    public int getPriority() { return priority; }
    public int getExpectedDemand() { return expectedDemand; }
    public LocalDateTime getCreated() { return created; }
    public LocalDateTime getDeadline() { return deadline; }
    public int getFulfilled() { return fulfilled; }
    public RequestStatus getStatus() { return status; }
    public void setStatus(RequestStatus status) { this.status = status; }

    @Override
    public String toString() {
        return id + " [" + store.getName() + ", " + productCode + ", need " + remaining()
                + ", priority " + priority + ", " + status + "]";
    }
}