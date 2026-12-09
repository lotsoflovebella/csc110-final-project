import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.util.ArrayList;

import org.junit.jupiter.api.Test;

// Tests the save/load round trip: what we save is exactly what comes back.
// Files go into out/test-save, a scratch folder that test.sh deletes on every run.
public class CafeFileStoreTest {
    private static final String FOLDER = "out/test-save";

    // A small café: one drink made unavailable, one price changed, and orders in different states.
    private Cafe makeCafe() {
        Cafe cafe = new Cafe();
        cafe.setUpStarterMenu();
        ArrayList<String> addOns = new ArrayList<String>();
        addOns.add("Oat Milk");
        addOns.add("Whipped Cream");

        Order ready = cafe.startNewOrder();
        cafe.addLine(ready, "Matcha Latte", "Medium", addOns, 2);
        cafe.submitOrder(ready);
        cafe.startBrewing(ready, true);
        for (int i = 0; i < 60; i++) {
            cafe.tickAll();
        }

        Order brewing = cafe.startNewOrder();
        cafe.addLine(brewing, "Peppermint Hot Cocoa", "Small", new ArrayList<String>(), 1);
        cafe.submitOrder(brewing);
        cafe.startBrewing(brewing, true);

        cafe.setItemPrice("Matcha Latte", 9);
        cafe.setItemAvailable("Gingerbread Chai Latte", false);
        return cafe;
    }

    @Test
    public void saveThenLoadGivesBackTheSameCafe() {
        Cafe original = makeCafe();
        assertEquals("", CafeFileStore.save(original, FOLDER));
        Cafe loaded = CafeFileStore.load(FOLDER);

        assertEquals(4, loaded.getMenu().size());
        assertEquals(9, loaded.findMenuItem("Matcha Latte").getBasePrice());
        assertFalse(loaded.findMenuItem("Gingerbread Chai Latte").isAvailable());
        assertEquals(4, loaded.getAddOns().size());

        Order ready = loaded.findOrder(1);
        assertEquals(Order.READY, ready.getStatus());
        assertEquals(original.findOrder(1).getTotal(), ready.getTotal()); // frozen price, not the new 9
        assertEquals(2, ready.getLines().get(0).getAddOnNames().size());
        // A brewing timer can't survive closing, so it comes back as submitted.
        assertEquals(Order.SUBMITTED, loaded.findOrder(2).getStatus());
    }

    @Test
    public void newOrderAfterLoadingGetsTheNextNumber() {
        CafeFileStore.save(makeCafe(), FOLDER);
        Cafe loaded = CafeFileStore.load(FOLDER);
        assertEquals(3, loaded.startNewOrder().getNumber());
    }
}
