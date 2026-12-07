import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.ArrayList;

import org.junit.jupiter.api.Test;

// Tests the ordering rules that Cafe enforces: line prices, rejections, frozen prices, find and filter.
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

    @Test
    void findOrderReturnsMatchingOrderOrNull() {
        Cafe cafe = starterCafe();
        cafe.startNewOrder();
        Order second = cafe.startNewOrder();
        assertSame(second, cafe.findOrder(2));
        assertNull(cafe.findOrder(99));
    }

    @Test
    void filterReturnsOnlyOrdersWithThatStatus() {
        Cafe cafe = starterCafe();
        Order submitted = cafe.startNewOrder();
        cafe.addLine(submitted, "Matcha Latte", "Small", addOns(), 1);
        cafe.submitOrder(submitted);
        cafe.startNewOrder(); // still building, so it must not show up
        ArrayList<Order> found = cafe.getOrdersWithStatus(Order.SUBMITTED);
        assertEquals(1, found.size());
        assertSame(submitted, found.get(0));
        assertEquals(0, cafe.getOrdersWithStatus(Order.READY).size());
    }
}
