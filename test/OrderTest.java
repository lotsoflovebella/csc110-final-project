import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;

import org.junit.jupiter.api.Test;

// Tests the submit, lock, and status/timer rules that Order enforces on itself.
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

    @Test
    void statusMovesInOrderAndCannotSkipToBrewing() {
        Order order = new Order(1);
        order.addLine(smallMatcha());
        assertNotEquals("", order.startBrewing(25));
        assertEquals(Order.BUILDING, order.getStatus());
        order.submit();
        assertEquals("", order.startBrewing(25));
        assertEquals(Order.PREPARING, order.getStatus());
        assertNotEquals("", order.startBrewing(25));
    }

    @Test
    void timerUsesLongestSizeAndTicksDownToReady() {
        Order order = new Order(1);
        order.addLine(smallMatcha());
        order.addLine(new OrderLine("Gingerbread Chai Latte", "Large", new ArrayList<String>(), 1, 9, 90));
        assertEquals(90, order.getFocusMinutes());
        order.submit();
        order.startBrewing(2);
        order.tick();
        assertEquals(Order.PREPARING, order.getStatus());
        assertEquals(1, order.getSecondsLeft());
        order.tick();
        assertEquals(Order.READY, order.getStatus());
        order.tick();
        assertEquals(0, order.getSecondsLeft());
    }

    @Test
    void restoringPreparingOrderPutsItBackToSubmitted() {
        Order order = new Order(1);
        order.restoreStatus(Order.PREPARING);
        assertEquals(Order.SUBMITTED, order.getStatus());
        order.restoreStatus(Order.READY);
        assertEquals(Order.READY, order.getStatus());
    }

    @Test
    void receiptOnlyAvailableOnceOrderIsReady() {
        Order order = new Order(1);
        order.addLine(smallMatcha());
        assertNotEquals("", order.checkReceipt());
        order.submit();
        assertNotEquals("", order.checkReceipt());
        order.startBrewing(1);
        assertNotEquals("", order.checkReceipt());
        order.tick();
        assertEquals("", order.checkReceipt());
    }

    @Test
    void receiptListsEveryLineAndTheTotal() {
        Order order = new Order(4);
        ArrayList<String> oatMilk = new ArrayList<String>();
        oatMilk.add("Oat Milk");
        order.addLine(new OrderLine("Matcha Latte", "Medium", oatMilk, 2, 8, 50));
        order.addLine(new OrderLine("Peppermint Hot Cocoa", "Small", new ArrayList<String>(), 1, 4, 25));
        String receipt = order.getReceiptText();
        assertTrue(receipt.contains("Order #4"));
        assertTrue(receipt.contains("2 × Medium Matcha Latte + Oat Milk: 16 ✦"));
        assertTrue(receipt.contains("1 × Small Peppermint Hot Cocoa: 4 ✦"));
        assertTrue(receipt.contains("Total: 20 ✦"));
    }

    @Test
    void pausedOrderDoesNotCountDownUntilResumed() {
        Order order = new Order(5);
        order.addLine(smallMatcha());
        order.submit();
        order.startBrewing(10);
        assertEquals("", order.togglePause());   // pause
        order.tick();
        assertEquals(10, order.getSecondsLeft());
        assertEquals("", order.togglePause());   // resume
        order.tick();
        assertEquals(9, order.getSecondsLeft());
    }

    @Test
    void onlyABrewingOrderCanBePaused() {
        Order order = new Order(6);
        order.addLine(smallMatcha());
        order.submit();
        assertNotEquals("", order.togglePause()); // submitted, not brewing yet
        assertFalse(order.isPaused());
    }
}
