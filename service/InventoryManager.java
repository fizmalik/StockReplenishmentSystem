package service;

import java.time.LocalDateTime;
import java.util.*;
import model.*;

public class InventoryManager {
    private final Map<String, Product> products = new HashMap<>();
    private final Map<String, Store> stores = new HashMap<>();
    private final Map<String, DistributionCentre> centres = new HashMap<>();
    private final Map<Category, List<Product>> byCategory = new EnumMap<>(Category.class);
    // inverted index: productCode -> ids of centres that currently hold it
    private final Map<String, Set<String>> centresHolding = new HashMap<>();
    private final List<StockRecord> history = new ArrayList<>();

    // ---------- products ----------
    public void addProduct(Product p) {
        products.put(p.getCode(), p);
        byCategory.computeIfAbsent(p.getCategory(), k -> new ArrayList<>()).add(p);
    }

    public boolean removeProduct(String code) {
        Product p = products.remove(code);
        if (p == null) return false;
        byCategory.get(p.getCategory()).remove(p);
        centresHolding.remove(code);
        for (DistributionCentre dc : centres.values()) dc.getAllStock().remove(code);
        for (Store s : stores.values()) s.getAllStock().remove(code);
        return true;
    }

    public Product findProduct(String code) { return products.get(code); }          // O(1)

    public List<Product> getProductsByCategory(Category c) {                        // O(k)
        return new ArrayList<>(byCategory.getOrDefault(c, List.of()));
    }

    public Collection<Product> getAllProducts() { return products.values(); }

    // ---------- locations ----------
    public void addCentre(DistributionCentre dc) { centres.put(dc.getId(), dc); }
    public void addStore(Store s) { stores.put(s.getId(), s); }
    public DistributionCentre getCentre(String id) { return centres.get(id); }
    public Store getStore(String id) { return stores.get(id); }
    public Collection<Store> getStores() { return stores.values(); }
    public Collection<DistributionCentre> getCentres() { return centres.values(); }

    public boolean removeStore(String id) { return stores.remove(id) != null; }

    public boolean removeCentre(String id) {
        DistributionCentre dc = centres.remove(id);
        if (dc == null) return false;
        for (String code : dc.getAllStock().keySet()) {
            Set<String> set = centresHolding.get(code);
            if (set != null) set.remove(id);
        }
        return true;
    }

    // ---------- stock operations ----------
    /** A delivery arrives at a distribution centre. O(1). */
    public void deliverToCentre(String centreId, String code, int qty) {
        DistributionCentre dc = centres.get(centreId);
        if (dc == null || !products.containsKey(code)) {
            throw new IllegalArgumentException("Unknown centre or product");
        }
        dc.addStock(code, qty);
        centresHolding.computeIfAbsent(code, k -> new HashSet<>()).add(centreId);
        history.add(new StockRecord(centreId, code, qty, LocalDateTime.now()));
    }

    /** Move stock from a centre to a store after an allocation. O(1). */
    public boolean transfer(String centreId, String storeId, String code, int qty) {
        DistributionCentre dc = centres.get(centreId);
        Store st = stores.get(storeId);
        if (dc == null || st == null || !dc.removeStock(code, qty)) return false;
        if (dc.getStock(code) == 0) {
            Set<String> set = centresHolding.get(code);
            if (set != null) set.remove(centreId);
        }
        st.addStock(code, qty);
        LocalDateTime now = LocalDateTime.now();
        history.add(new StockRecord(centreId, code, -qty, now));
        history.add(new StockRecord(storeId, code, qty, now));
        return true;
    }

    // ---------- queries ----------
    /** Which centres hold this product? O(k) where k = number of holders. */
    public List<DistributionCentre> findCentresHolding(String code) {
        List<DistributionCentre> result = new ArrayList<>();
        for (String id : centresHolding.getOrDefault(code, Set.of())) result.add(centres.get(id));
        return result;
    }

    /** Total units of a product across all centres. */
    public int totalCentreStock(String code) {
        int total = 0;
        for (DistributionCentre dc : findCentresHolding(code)) total += dc.getStock(code);
        return total;
    }

    /** Product codes at a location with stock below the threshold. O(k) over that location's stock. */
    public List<String> productsBelowThreshold(Location loc, int threshold) {
        List<String> result = new ArrayList<>();
        for (Map.Entry<String, Integer> e : loc.getAllStock().entrySet()) {
            if (e.getValue() < threshold) result.add(e.getKey());
        }
        return result;
    }

    public List<StockRecord> getHistory() { return history; }
}