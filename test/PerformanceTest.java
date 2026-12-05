package test;

import algorithms.DemandAnalysis;
import algorithms.DemandAnalysis.Sale;
import algorithms.AllocationAlgorithm;
import algorithms.MergeSort;
import algorithms.ProductSearch;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.util.*;
import model.*;
import service.*;

public class PerformanceTest {
    static final int[] SIZES = {1_000, 10_000, 100_000};
    static final int RUNS = 5;          // median of 5 runs
    static final int LOOKUPS = 1_000;   // lookups per measurement
    static final Random RND = new Random(42);
    static final Supplier SUP = new Supplier("S1", "FreshCo", 2);
    static volatile long sink;          // stops the JVM optimising work away

    public static void main(String[] args) {
        List<String> rows = new ArrayList<>();
        rows.add("test,n,ms");
        System.out.printf("%-36s %8s %12s%n", "Test", "n", "ms (median)");

        for (int n : SIZES) {
            // ---------- sorting: own MergeSort vs built-in ----------
            List<Product> products = makeProducts(n);
            Collections.shuffle(products, RND);

            record(rows, "Sort: own MergeSort", n, timeMs(() -> {
                List<Product> c = new ArrayList<>(products);
                MergeSort.sort(c, Comparator.comparing(Product::getCode));
                sink += c.size();
            }));
            record(rows, "Sort: Collections.sort", n, timeMs(() -> {
                List<Product> c = new ArrayList<>(products);
                c.sort(Comparator.comparing(Product::getCode));
                sink += c.size();
            }));

            // ---------- searching: HashMap vs binary search vs linear scan ----------
            InventoryManager inv = new InventoryManager();
            for (Product p : products) inv.addProduct(p);
            List<Product> sorted = ProductSearch.sortedByCode(products);
            String[] targets = new String[LOOKUPS];
            for (int i = 0; i < LOOKUPS; i++) targets[i] = products.get(RND.nextInt(n)).getCode();

            record(rows, "Search: HashMap (1000 lookups)", n, timeMs(() -> {
                for (String t : targets) if (inv.findProduct(t) != null) sink++;
            }));
            record(rows, "Search: binary (1000 lookups)", n, timeMs(() -> {
                for (String t : targets) if (ProductSearch.binarySearch(sorted, t) != null) sink++;
            }));
            record(rows, "Search: linear (1000 lookups)", n, timeMs(() -> {
                for (String t : targets) {
                    for (Product p : products) {
                        if (p.getCode().equals(t)) { sink++; break; }
                    }
                }
            }));

            // ---------- requests: queue and allocation ----------
            LocalDateTime now = LocalDateTime.now();
            Store store = new Store("ST1", "Store", 20);
            List<ReplenishmentRequest> reqs = new ArrayList<>();
            long total = 0;
            for (int i = 0; i < n; i++) {
                int q = 10 + RND.nextInt(90);
                total += q;
                reqs.add(new ReplenishmentRequest("R" + i, store, "P001", q, RND.nextInt(50),
                        1 + RND.nextInt(5), RND.nextInt(100), now, now.plusHours(1 + RND.nextInt(48))));
            }
            int available = (int) (total / 2);   // only half the demand can be met

            record(rows, "Queue: submit + drain requests", n, timeMs(() -> {
                Replenishment r = new Replenishment();
                for (ReplenishmentRequest x : reqs) r.submit(x);
                sink += r.drain().size();
            }));
            record(rows, "Allocation: weighted split", n, timeMs(() -> {
                sink += AllocationAlgorithm.allocate(available, reqs, now).size();
            }));

            // ---------- demand analysis ----------
            List<Sale> sales = new ArrayList<>();
            for (int i = 0; i < n; i++) {
                sales.add(new Sale("ST" + RND.nextInt(50), "P" + RND.nextInt(1000),
                        1 + RND.nextInt(20), RND.nextInt(28)));
            }
            record(rows, "Demand: aggregate + rank", n, timeMs(() -> {
                Map<String, Integer> totals = DemandAnalysis.totalByProduct(sales);
                sink += DemandAnalysis.rank(totals, true).size();
            }));
            System.out.println();
        }

        try (PrintWriter pw = new PrintWriter(new FileWriter("results.csv"))) {
            for (String r : rows) pw.println(r);
            System.out.println("Results written to results.csv");
        } catch (IOException e) {
            System.out.println("Could not write results.csv: " + e.getMessage());
        }
    }

    static List<Product> makeProducts(int n) {
        List<Product> list = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            list.add(new Product("P" + String.format("%07d", i), "Item " + i,
                    Category.values()[i % Category.values().length], SUP, 1.0 + (i % 50)));
        }
        return list;
    }

    /** One warm-up run, then the median of RUNS timed runs, in milliseconds. */
    static double timeMs(Runnable task) {
        task.run();
        long[] t = new long[RUNS];
        for (int i = 0; i < RUNS; i++) {
            long start = System.nanoTime();
            task.run();
            t[i] = System.nanoTime() - start;
        }
        Arrays.sort(t);
        return t[RUNS / 2] / 1_000_000.0;
    }

    static void record(List<String> rows, String name, int n, double ms) {
        System.out.printf(Locale.US, "%-36s %8d %12.3f%n", name, n, ms);
        rows.add(String.format(Locale.US, "%s,%d,%.3f", name, n, ms));
    }
}