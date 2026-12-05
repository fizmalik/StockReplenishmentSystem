package model;

public class Product {
    private final String code;
    private final String name;
    private final Category category;
    private final Supplier supplier;
    private final double unitPrice;

    public Product(String code, String name, Category category, Supplier supplier, double unitPrice) {
        this.code = code; this.name = name; this.category = category;
        this.supplier = supplier; this.unitPrice = unitPrice;
    }
    public String getCode() { return code; }
    public String getName() { return name; }
    public Category getCategory() { return category; }
    public Supplier getSupplier() { return supplier; }
    public double getUnitPrice() { return unitPrice; }

    @Override public String toString() { return code + " " + name; }
}