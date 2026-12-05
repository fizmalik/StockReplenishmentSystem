import algorithms.DemandAnalysis.Sale;
import algorithms.ProductSearch;
import java.util.*;
import model.*;
import service.*;

public class Main {
    public static void main(String[] args) {
        // ---- simulated sales: 28 days, 3 stores, 3 products ----
        DemandAnalyser da = new DemandAnalyser(28);
        Random rnd = new Random(42);
        String[] products = {"P001", "P002", "P003"};
        String[] stores = {"ST1", "ST2", "ST3"};
        int[] base = {20, 8, 2};

        for (int day = 0; day < 28; day++) {
            for (String st : stores) {
                for (int p = 0; p < 3; p++) {
                    int qty = base[p] + rnd.nextInt(5);
                    if (day % 7 >= 5) qty = qty * 3 / 2;     // weekend bump
                    if (p == 1 && day >= 26) qty *= 4;       // P002 demand spike
                    if (st.equals("ST1")) qty += 5;          // ST1 is a busy store
                    da.record(new Sale(st, products[p], qty, day));
                }
            }
        }

        System.out.println("Top products:  " + da.topProducts(3));
        System.out.println("Lowest demand: " + da.lowProducts(1));
        System.out.println("Top stores:    " + da.topStores(3));
        System.out.println("Unusual demand (product -> days): " + da.unusualDemand(7, 2.0));
        System.out.println("P001 weekly pattern: " + Arrays.toString(da.weeklyPattern("P001")));

        // ---- searching and ranking products ----
        InventoryManager inv = new InventoryManager();
        Supplier sup = new Supplier("S1", "FreshCo", 2);
        inv.addProduct(new Product("P003", "Butter", Category.DAIRY, sup, 2.10));
        inv.addProduct(new Product("P001", "Milk 2L", Category.DAIRY, sup, 1.45));
        inv.addProduct(new Product("P002", "Bread", Category.BAKERY, sup, 1.20));

        List<Product> sorted = ProductSearch.sortedByCode(inv.getAllProducts());
        System.out.println("Sorted by code: " + sorted);
        System.out.println("Binary search P002: " + ProductSearch.binarySearch(sorted, "P002"));
        System.out.println("Binary search P999: " + ProductSearch.binarySearch(sorted, "P999"));
        System.out.println("Ranked by demand: "
                + ProductSearch.rankByDemand(inv.getAllProducts(), da.productTotals()));
    }
}