package model;
import java.util.HashMap;
import java.util.Map;

public abstract class Location {
    private final String id;
    private final String name;
    protected final Map<String, Integer> stock = new HashMap<>();

    protected Location(String id, String name) { this.id = id; this.name = name; }
    public String getId() { return id; }
    public String getName() { return name; }

    public int getStock(String productCode) { return stock.getOrDefault(productCode, 0); }
    public Map<String, Integer> getAllStock() { return stock; }

    public void addStock(String productCode, int qty) {
        if (qty <= 0) throw new IllegalArgumentException("qty must be positive");
        stock.merge(productCode, qty, Integer::sum);
    }

    public boolean removeStock(String productCode, int qty) {
        int cur = getStock(productCode);
        if (qty <= 0 || qty > cur) return false;
        if (cur == qty) stock.remove(productCode); else stock.put(productCode, cur - qty);
        return true;
    }

    @Override public String toString() { return id + " (" + name + ")"; }
}