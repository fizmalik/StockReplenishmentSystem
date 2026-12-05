package service;

import algorithms.AllocationAlgorithm;
import java.time.LocalDateTime;
import java.util.*;
import model.*;

public class StockAllocator {
    private final InventoryManager inventory;
    private final Replenishment requests;
    private final List<Allocation> allocations = new ArrayList<>();

    public StockAllocator(InventoryManager inventory, Replenishment requests) {
        this.inventory = inventory;
        this.requests = requests;
    }

    /** Process every waiting request: group by product, split stock, update inventory. */
    public List<Allocation> processAll() {
        LocalDateTime now = LocalDateTime.now();

        Map<String, List<ReplenishmentRequest>> byProduct = new LinkedHashMap<>();
        for (ReplenishmentRequest r : requests.drain()) {
            byProduct.computeIfAbsent(r.getProductCode(), k -> new ArrayList<>()).add(r);
        }

        List<Allocation> made = new ArrayList<>();
        for (Map.Entry<String, List<ReplenishmentRequest>> e : byProduct.entrySet()) {
            String code = e.getKey();
            List<ReplenishmentRequest> reqs = e.getValue();

            int available = inventory.totalCentreStock(code);
            Map<ReplenishmentRequest, Integer> plan =
                    AllocationAlgorithm.allocate(available, reqs, now);

            for (ReplenishmentRequest r : reqs) {
                int qty = plan.get(r);
                if (qty > 0) made.addAll(ship(code, r, qty, now));
                if (r.remaining() > 0) {
                    if (r.getFulfilled() == 0) r.setStatus(RequestStatus.BACKORDERED);
                    requests.backorder(r);
                }
            }
        }
        allocations.addAll(made);
        return made;
    }

    /** Take the units from whichever centres hold the product. */
    private List<Allocation> ship(String code, ReplenishmentRequest r, int qty, LocalDateTime now) {
        List<Allocation> result = new ArrayList<>();
        int left = qty;
        for (DistributionCentre dc : inventory.findCentresHolding(code)) {
            if (left == 0) break;
            int take = Math.min(left, dc.getStock(code));
            if (take > 0 && inventory.transfer(dc.getId(), r.getStore().getId(), code, take)) {
                result.add(new Allocation(r, dc, take, now));
                left -= take;
            }
        }
        int shipped = qty - left;
        if (shipped > 0) r.addFulfilled(shipped);
        return result;
    }

    public List<Allocation> getAllocations() { return allocations; }
}