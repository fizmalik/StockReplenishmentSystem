package algorithms;

import java.util.*;
import model.Product;

public class ProductSearch {

    /** Sort products by code using our own merge sort. O(n log n). */
    public static List<Product> sortedByCode(Collection<Product> products) {
        List<Product> list = new ArrayList<>(products);
        MergeSort.sort(list, Comparator.comparing(Product::getCode));
        return list;
    }

    /** Binary search on a list sorted by code. O(log n). */
    public static Product binarySearch(List<Product> sorted, String code) {
        int lo = 0, hi = sorted.size() - 1;
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            int c = sorted.get(mid).getCode().compareTo(code);
            if (c == 0) return sorted.get(mid);
            if (c < 0) lo = mid + 1; else hi = mid - 1;
        }
        return null;
    }

    /** Rank products from highest to lowest demand. O(n log n). */
    public static List<Product> rankByDemand(Collection<Product> products, Map<String, Integer> demand) {
        List<Product> list = new ArrayList<>(products);
        MergeSort.sort(list, (a, b) -> Integer.compare(
                demand.getOrDefault(b.getCode(), 0),
                demand.getOrDefault(a.getCode(), 0)));
        return list;
    }
}