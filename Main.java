import model.*;
import service.InventoryManager;

public class Main {
    public static void main(String[] args) {
        InventoryManager inv = new InventoryManager();
        Supplier sup = new Supplier("S1", "FreshCo", 2);
        inv.addProduct(new Product("P001", "Milk 2L", Category.DAIRY, sup, 1.45));
        inv.addCentre(new DistributionCentre("DC1", "London DC"));
        inv.addCentre(new DistributionCentre("DC2", "Slough DC"));
        inv.addStore(new Store("ST1", "Hounslow", 20));

        inv.deliverToCentre("DC1", "P001", 300);
        inv.deliverToCentre("DC2", "P001", 200);
        System.out.println("Centres holding P001: " + inv.findCentresHolding("P001"));
        System.out.println("Total centre stock: " + inv.totalCentreStock("P001"));

        inv.transfer("DC1", "ST1", "P001", 50);
        System.out.println("ST1 now has " + inv.getStore("ST1").getStock("P001"));
        System.out.println("Dairy products: " + inv.getProductsByCategory(Category.DAIRY));
    }
}