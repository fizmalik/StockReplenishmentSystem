package test;

import static org.junit.jupiter.api.Assertions.*;

import algorithms.AllocationAlgorithm;
import java.time.LocalDateTime;
import java.util.*;
import model.*;
import org.junit.jupiter.api.Test;
import service.*;

public class RequestAndAllocationTest {
    private final LocalDateTime now = LocalDateTime.now();

    private ReplenishmentRequest request(String id, int qty, int priority, int hours) {
        Store s = new Store("S" + id, "Store " + id, 20);
        return new ReplenishmentRequest(id, s, "P001", qty, 10, priority, 50, now, now.plusHours(hours));
    }

    @Test // TC06
    void fiveStoresShareFiveHundredUnits() {
        List<ReplenishmentRequest> reqs = List.of(
                request("R1", 200, 5, 6), request("R2", 150, 4, 12), request("R3", 150, 3, 24),
                request("R4", 150, 2, 36), request("R5", 100, 1, 48));
        Map<ReplenishmentRequest, Integer> plan = AllocationAlgorithm.allocate(500, reqs, now);
        int total = 0;
        for (ReplenishmentRequest r : reqs) {
            int got = plan.get(r);
            assertTrue(got >= 0 && got <= r.getQuantity());
            total += got;
        }
        assertEquals(500, total);
    }

    @Test
    void everyoneIsFullySuppliedWhenStockIsEnough() {
        List<ReplenishmentRequest> reqs = List.of(request("A", 200, 5, 6), request("B", 150, 1, 48));
        Map<ReplenishmentRequest, Integer> plan = AllocationAlgorithm.allocate(1000, reqs, now);
        assertEquals(200, plan.get(reqs.get(0)));
        assertEquals(150, plan.get(reqs.get(1)));
    }

    @Test
    void moreUrgentRequestGetsLargerShare() {
        ReplenishmentRequest urgent = request("A", 100, 5, 4);
        ReplenishmentRequest relaxed = request("B", 100, 1, 48);
        Map<ReplenishmentRequest, Integer> plan =
                AllocationAlgorithm.allocate(100, List.of(urgent, relaxed), now);
        assertTrue(plan.get(urgent) > plan.get(relaxed));
    }

    @Test
    void highestPriorityRequestIsProcessedFirst() {
        Replenishment q = new Replenishment();
        q.submit(request("LOW", 50, 1, 48));
        q.submit(request("HIGH", 50, 5, 4));
        assertEquals("HIGH", q.next().getId());
    }

    @Test // TC07
    void cancelledRequestIsSkipped() {
        Replenishment q = new Replenishment();
        q.submit(request("HIGH", 50, 5, 4));
        q.submit(request("LOW", 50, 1, 48));
        q.cancel("HIGH");
        assertEquals("LOW", q.next().getId());
        assertNull(q.next());
    }

    @Test
    void shortfallLeavesPartialRequestsInBackorders() {
        InventoryManager inv = new InventoryManager();
        inv.addProduct(new Product("P001", "Milk 2L", Category.DAIRY, new Supplier("S1", "FreshCo", 2), 1.45));
        inv.addCentre(new DistributionCentre("DC1", "London DC"));
        inv.deliverToCentre("DC1", "P001", 100);
        Store s1 = new Store("ST1", "Store 1", 20);
        Store s2 = new Store("ST2", "Store 2", 20);
        inv.addStore(s1);
        inv.addStore(s2);

        Replenishment q = new Replenishment();
        q.submit(new ReplenishmentRequest("R1", s1, "P001", 100, 0, 5, 80, now, now.plusHours(6)));
        q.submit(new ReplenishmentRequest("R2", s2, "P001", 100, 0, 3, 50, now, now.plusHours(24)));
        new StockAllocator(inv, q).processAll();

        assertEquals(100, s1.getStock("P001") + s2.getStock("P001"));
        assertEquals(0, inv.getCentre("DC1").getStock("P001"));
        assertEquals(2, q.getBackorders().size());
    }
}