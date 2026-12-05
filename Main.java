import java.time.LocalDateTime;
import model.*;
import service.*;

public class Main {
    public static void main(String[] args) {
        InventoryManager inv = new InventoryManager();
        Supplier sup = new Supplier("S1", "FreshCo", 2);
        inv.addProduct(new Product("P001", "Milk 2L", Category.DAIRY, sup, 1.45));
        inv.addCentre(new DistributionCentre("DC1", "London DC"));
        inv.deliverToCentre("DC1", "P001", 500);

        Replenishment queue = new Replenishment();
        LocalDateTime now = LocalDateTime.now();

        int[] qty = {200, 150, 150, 150, 100};          // total 750
        int[] priority = {5, 4, 3, 2, 1};
        int[] current = {0, 10, 20, 30, 40};
        int[] demand = {80, 60, 50, 40, 20};
        int[] hours = {6, 12, 24, 36, 48};

        for (int i = 0; i < 5; i++) {
            Store s = new Store("ST" + (i + 1), "Store " + (i + 1), 20);
            inv.addStore(s);
            queue.submit(new ReplenishmentRequest("R" + (i + 1), s, "P001", qty[i],
                    current[i], priority[i], demand[i], now, now.plusHours(hours[i])));
        }

        StockAllocator allocator = new StockAllocator(inv, queue);
        allocator.processAll();

        for (Store s : inv.getStores()) {
            System.out.println(s + " received " + s.getStock("P001"));
        }
        System.out.println("Left at DC1: " + inv.getCentre("DC1").getStock("P001"));
        System.out.println("Backordered requests: " + queue.getBackorders().size());
        for (ReplenishmentRequest r : queue.getBackorders()) System.out.println("  " + r);
    }
}