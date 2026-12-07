package test;

import static org.junit.jupiter.api.Assertions.*;

import algorithms.*;
import algorithms.DemandAnalysis.Sale;
import java.util.*;
import model.*;
import org.junit.jupiter.api.Test;

public class SearchAndDemandTest {

    @Test
    void mergeSortOrdersNumbers() {
        List<Integer> list = new ArrayList<>(List.of(5, 3, 9, 1, 3));
        MergeSort.sort(list, Comparator.naturalOrder());
        assertEquals(List.of(1, 3, 3, 5, 9), list);
    }

    @Test // TC08
    void binarySearchFindsExistingAndMissingCodes() {
        Supplier sup = new Supplier("S1", "FreshCo", 2);
        List<Product> products = List.of(
                new Product("P003", "Butter", Category.DAIRY, sup, 2.10),
                new Product("P001", "Milk 2L", Category.DAIRY, sup, 1.45),
                new Product("P002", "Bread", Category.BAKERY, sup, 1.20));
        List<Product> sorted = ProductSearch.sortedByCode(products);
        assertEquals("P002", ProductSearch.binarySearch(sorted, "P002").getCode());
        assertNull(ProductSearch.binarySearch(sorted, "P999"));
    }

    @Test
    void totalsAndRankingPutHighestDemandFirst() {
        List<Sale> sales = List.of(
                new Sale("ST1", "P001", 5, 0),
                new Sale("ST1", "P002", 20, 0),
                new Sale("ST2", "P001", 10, 1));
        Map<String, Integer> totals = DemandAnalysis.totalByProduct(sales);
        assertEquals(15, totals.get("P001"));
        assertEquals("P002", DemandAnalysis.rank(totals, true).get(0).getKey());
    }

    @Test // TC09
    void demandSpikeIsDetected() {
        int[] daily = new int[14];
        Arrays.fill(daily, 10);
        daily[12] = 50;
        assertEquals(List.of(12), DemandAnalysis.findSpikes(daily, 7, 2.0));
    }
}