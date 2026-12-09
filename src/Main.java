import java.util.ArrayList;

import javax.swing.SwingUtilities;

// Entry point: builds the Cafe and opens the main window.
// Until save/load (F10) exists, it starts with the starter menu and a few try-it orders.
public class Main {
    public static void main(String[] args) {
        Cafe cafe = new Cafe();
        cafe.setUpStarterMenu();
        addTryItOrders(cafe);
        // BEYOND CSC110: Swing windows must be created on the "event thread"; invokeLater does that.
        // The café colors and fonts must be set before the window is built.
        SwingUtilities.invokeLater(() -> {
            CafeTheme.install();
            new CafeWindow(cafe).setVisible(true);
        });
    }

    // Temporary: three submitted orders so the Queue tab has something to brew.
    // F10's sample data file will replace this.
    private static void addTryItOrders(Cafe cafe) {
        ArrayList<String> noAddOns = new ArrayList<String>();
        ArrayList<String> oatMilk = new ArrayList<String>();
        oatMilk.add("Oat Milk");

        Order first = cafe.startNewOrder();
        cafe.addLine(first, "Matcha Latte", "Small", oatMilk, 1);
        cafe.submitOrder(first);

        Order second = cafe.startNewOrder();
        cafe.addLine(second, "Gingerbread Chai Latte", "Medium", noAddOns, 2);
        cafe.submitOrder(second);

        Order third = cafe.startNewOrder();
        cafe.addLine(third, "Peppermint Hot Cocoa", "Small", noAddOns, 1);
        cafe.addLine(third, "Brown Sugar Earl Grey Espresso", "Large", noAddOns, 1);
        cafe.submitOrder(third);
    }
}
