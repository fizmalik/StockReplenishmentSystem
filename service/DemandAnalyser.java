package service;

import algorithms.DemandAnalysis;
import algorithms.DemandAnalysis.Sale;
import java.util.*;
import model.Store;

public class DemandAnalyser {
    private final List<Sale> sales = new ArrayList<>();
    private final int days;

    public DemandAnalyser(int days) { this.days = days; }

    public void record(Sale s) { sales.add(s); }

    public Map<String, Integer> productTotals() { return DemandAnalysis.totalByProduct(sales); }

    public List<Map.Entry<String, Integer>> topProducts(int n) {
        List<Map.Entry<String, Integer>> ranked = DemandAnalysis.rank(productTotals(), true);
        return ranked.subList(0, Math.min(n, ranked.size()));
    }

    public List<Map.Entry<String, Integer>> lowProducts(int n) {
        List<Map.Entry<String, Integer>> ranked = DemandAnalysis.rank(productTotals(), false);
        return ranked.subList(0, Math.min(n, ranked.size()));
    }

    public List<Map.Entry<String, Integer>> topStores(int n) {
        List<Map.Entry<String, Integer>> ranked =
                DemandAnalysis.rank(DemandAnalysis.totalByStore(sales), true);
        return ranked.subList(0, Math.min(n, ranked.size()));
    }

    /** Products with unusually high recent demand, mapped to the spike days. */
    public Map<String, List<Integer>> unusualDemand(int window, double factor) {
        Map<String, List<Integer>> result = new LinkedHashMap<>();
        for (String code : productTotals().keySet()) {
            int[] daily = DemandAnalysis.dailyTotals(sales, code, days);
            List<Integer> spikes = DemandAnalysis.findSpikes(daily, window, factor);
            if (!spikes.isEmpty()) result.put(code, spikes);
        }
        return result;
    }

    public double[] weeklyPattern(String productCode) {
        return DemandAnalysis.periodicAverage(
                DemandAnalysis.dailyTotals(sales, productCode, days), 7);
    }

    /** Stores currently below their minimum level for a product. */
    public List<Store> shortages(Collection<Store> stores, String productCode) {
        List<Store> result = new ArrayList<>();
        for (Store s : stores) if (s.needsReplenishment(productCode)) result.add(s);
        return result;
    }
}