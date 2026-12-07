import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.util.ArrayList;

import org.junit.jupiter.api.Test;

// Tests the ordering rules that Cafe enforces: line prices, rejections, and frozen prices.
// "" means success; any other String is an error message.
public class CafeTest {

    // BEYOND CSC110: "String..." lets you pass any number of Strings; Java hands them over as an array.
    private ArrayList<String> addOns(String... names) {
        ArrayList<String> list = new ArrayList<String>();
        for (String name : names) {
            list.add(name);
        }
        return list;
    }

    private Cafe starterCafe() {
        Cafe cafe = new Cafe();
        cafe.setUpStarterMenu();
        return cafe;
    }

    @Test
    void linePriceIsBasePlusSizePlusAddOnsTimesQuantity() {
        Cafe cafe = starterCafe();
        Order order = cafe.startNewOrder();
        assertEquals("", cafe.addLine(order, "Matcha Latte", "Medium", addOns("Oat Milk"), 2));
        assertEquals("", cafe.addLine(order, "Peppermint Hot Cocoa", "Small", addOns(), 1));
        assertEquals(16, order.getLines().get(0).getLinePrice()); // (5 + 2 + 1) x 2
        assertEquals(20, order.getTotal());                       // 16 + 4
    }

    @Test
    void rejectsQuantityZero() {
        Cafe cafe = starterCafe();
        Order order = cafe.startNewOrder();
        assertNotEquals("", cafe.addLine(order, "Matcha Latte", "Small", addOns(), 0));
        assertEquals(0, order.getLines().size());
    }

    @Test
    void rejectsUnavailableDrink() {
        Cafe cafe = starterCafe();
        cafe.setItemAvailable("Gingerbread Chai Latte", false);
        Order order = cafe.startNewOrder();
        assertNotEquals("", cafe.addLine(order, "Gingerbread Chai Latte", "Small", addOns(), 1));
        assertEquals(0, order.getLines().size());
    }

    @Test
    void rejectsExtraShotOnCaffeineFreeAndSameAddOnTwice() {
        Cafe cafe = starterCafe();
        Order order = cafe.startNewOrder();
        assertNotEquals("", cafe.addLine(order, "Peppermint Hot Cocoa", "Small", addOns("Extra Shot"), 1));
        assertNotEquals("", cafe.addLine(order, "Matcha Latte", "Small", addOns("Oat Milk", "Oat Milk"), 1));
        assertEquals(0, order.getLines().size());
    }

    @Test
    void priceStaysFrozenAfterMenuChange() {
        Cafe cafe = starterCafe();
        Order order = cafe.startNewOrder();
        cafe.addLine(order, "Matcha Latte", "Small", addOns(), 1);
        cafe.setItemPrice("Matcha Latte", 9);
        assertEquals(5, order.getTotal());
    }
}
