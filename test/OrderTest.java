import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;

import org.junit.jupiter.api.Test;

// Tests the submit and lock rules that Order enforces on itself.
// "" means success; any other String is an error message.
public class OrderTest {

    private OrderLine smallMatcha() {
        return new OrderLine("Matcha Latte", "Small", new ArrayList<String>(), 1, 5, 25);
    }

    @Test
    void rejectsSubmittingEmptyOrder() {
        Order order = new Order(1);
        assertNotEquals("", order.submit());
        assertEquals(Order.BUILDING, order.getStatus());
    }

    @Test
    void submittedOrderIsLockedAndCannotBeResubmitted() {
        Order order = new Order(1);
        order.addLine(smallMatcha());
        assertEquals("", order.submit());
        assertTrue(order.isLocked());
        assertNotEquals("", order.submit());
        assertNotEquals("", order.addLine(smallMatcha()));
        assertNotEquals("", order.changeQuantity(0, 3));
        assertNotEquals("", order.removeLine(0));
        assertEquals(1, order.getLines().size());
    }
}
