package test;

import static org.junit.jupiter.api.Assertions.*;

import model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import service.InventoryManager;

public class InventoryManagerTest {
    private InventoryManager inv;

    @BeforeEach
    void setUp() {
        inv = new InventoryManager();
        Supplier sup = new Supplier("S1", "FreshCo", 2);
        inv.addProduct(new Product("P001", "Milk 2L", Category.DAIRY, sup, 1.45));
        inv.addCentre(new DistributionCentre("DC1", "London DC"));
        inv.addCentre(new DistributionCentre("DC2", "Slough DC"));
        inv.addStore(new Store("ST1", "Hounslow", 20));
    }

    @Test // TC01
    void deliveryIncreasesTotalCentreStock() {
        inv.deliverToCentre("DC1", "P001", 300);
        inv.deliverToCentre("DC2", "P001", 200);
        assertEquals(500, inv.totalCentreStock("P001"));
    }

    @Test // TC02
    void findsCentresHoldingProduct() {
        inv.deliverToCentre("DC1", "P001", 300);
        inv.deliverToCentre("DC2", "P001", 200);
        assertEquals(2, inv.findCentresHolding("P001").size());
    }

    @Test // TC03
    void transferMovesStockToStore() {
        inv.deliverToCentre("DC1", "P001", 300);
        assertTrue(inv.transfer("DC1", "ST1", "P001", 50));
        assertEquals(50, inv.getStore("ST1").getStock("P001"));
        assertEquals(250, inv.getCentre("DC1").getStock("P001"));
    }

    @Test // TC04
    void listsProductsByCategory() {
        assertEquals(1, inv.getProductsByCategory(Category.DAIRY).size());
    }

    @Test // TC05
    void transferMoreThanAvailableIsRejected() {
        inv.deliverToCentre("DC1", "P001", 30);
        assertFalse(inv.transfer("DC1", "ST1", "P001", 50));
        assertEquals(30, inv.getCentre("DC1").getStock("P001"));
        assertEquals(0, inv.getStore("ST1").getStock("P001"));
    }

    @Test
    void emptiedCentreIsRemovedFromIndex() {
        inv.deliverToCentre("DC1", "P001", 50);
        inv.transfer("DC1", "ST1", "P001", 50);
        assertTrue(inv.findCentresHolding("P001").isEmpty());
    }

    @Test
    void storeBelowMinimumNeedsReplenishment() {
        inv.getStore("ST1").addStock("P001", 5);
        assertTrue(inv.getStore("ST1").needsReplenishment("P001"));
        assertEquals(1, inv.productsBelowThreshold(inv.getStore("ST1"), 20).size());
    }
}