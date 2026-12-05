package algorithms;

import java.util.*;

public class DemandAnalysis {

    public record Sale(String storeId, String productCode, int quantity, int day) {}

    /** Aggregation: total units sold per product. O(n). */
    public static Map<String, Integer> totalByProduct(List<Sale> sales) {
        Map<String, Integer> totals = new HashMap<>();
        for (Sale s : sales) totals.merge(s.productCode(), s.quantity(), Integer::sum);
        return totals;
    }

    /** Aggregation: total units sold per store. O(n). */
    public static Map<String, Integer> totalByStore(List<Sale> sales) {
        Map<String, Integer> totals = new HashMap<>();
        for (Sale s : sales) totals.merge(s.storeId(), s.quantity(), Integer::sum);
        return totals;
    }

    /** Ranking: sort totals with our own merge sort. O(k log k). */
    public static List<Map.Entry<String, Integer>> rank(Map<String, Integer> totals, boolean highestFirst) {
        List<Map.Entry<String, Integer>> list = new ArrayList<>(totals.entrySet());
        Comparator<Map.Entry<String, Integer>> byValue = Map.Entry.comparingByValue();
        MergeSort.sort(list, highestFirst ? byValue.reversed() : byValue);
        return list;
    }

    /** Units sold per day for one product. O(n). */
    public static int[] dailyTotals(List<Sale> sales, String productCode, int days) {
        int[] daily = new int[days];
        for (Sale s : sales) {
            if (s.productCode().equals(productCode) && s.day() >= 0 && s.day() < days) {
                daily[s.day()] += s.quantity();
            }
        }
        return daily;
    }

    /** Trend identification: days where demand exceeds factor x the average of the previous window. O(n). */
    public static List<Integer> findSpikes(int[] daily, int window, double factor) {
        List<Integer> spikes = new ArrayList<>();
        long sum = 0;
        for (int i = 0; i < daily.length; i++) {
            if (i >= window) {
                double avg = (double) sum / window;
                if (avg > 0 && daily[i] > factor * avg) spikes.add(i);
                sum -= daily[i - window];
            }
            sum += daily[i];
        }
        return spikes;
    }

    /** Periodic pattern: average demand for each position in the cycle (e.g. day of week). O(n). */
    public static double[] periodicAverage(int[] daily, int period) {
        double[] sum = new double[period];
        int[] count = new int[period];
        for (int i = 0; i < daily.length; i++) {
            sum[i % period] += daily[i];
            count[i % period]++;
        }
        for (int p = 0; p < period; p++) sum[p] = count[p] == 0 ? 0 : sum[p] / count[p];
        return sum;
    }
}