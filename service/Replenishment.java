package service;

import java.time.LocalDateTime;
import java.util.*;
import model.*;

public class Replenishment {
    private final PriorityQueue<ReplenishmentRequest> queue;
    private final Map<String, ReplenishmentRequest> byId = new HashMap<>();
    private final List<ReplenishmentRequest> backorders = new ArrayList<>();

    public Replenishment() {
        queue = new PriorityQueue<>((a, b) -> {
            LocalDateTime now = LocalDateTime.now();
            return Double.compare(b.priorityScore(now), a.priorityScore(now));
        });
    }

    public void submit(ReplenishmentRequest r) {
        queue.add(r);
        byId.put(r.getId(), r);
    }

    /** Cancel by marking, so we never scan the whole queue. O(1). */
    public void cancel(String id) {
        ReplenishmentRequest r = byId.get(id);
        if (r != null) r.setStatus(RequestStatus.CANCELLED);
    }

    /** Next highest-priority request that has not been cancelled. O(log n). */
    public ReplenishmentRequest next() {
        while (!queue.isEmpty()) {
            ReplenishmentRequest r = queue.poll();
            if (r.getStatus() != RequestStatus.CANCELLED) return r;
        }
        return null;
    }

    /** Take all waiting requests, highest priority first. */
    public List<ReplenishmentRequest> drain() {
        List<ReplenishmentRequest> out = new ArrayList<>();
        ReplenishmentRequest r;
        while ((r = next()) != null) out.add(r);
        return out;
    }

    public void backorder(ReplenishmentRequest r) { backorders.add(r); }
    public List<ReplenishmentRequest> getBackorders() { return backorders; }
    public int size() { return queue.size(); }
}