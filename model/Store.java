package model;

public class Store extends Location {
    private final int minLevel;   // below this, the store should request more stock

    public Store(String id, String name, int minLevel) {
        super(id, name);
        this.minLevel = minLevel;
    }
    public int getMinLevel() { return minLevel; }
    public boolean needsReplenishment(String productCode) {
        return getStock(productCode) < minLevel;
    }
}