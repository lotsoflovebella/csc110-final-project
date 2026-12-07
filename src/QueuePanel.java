import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;

import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

// The order queue screen: lists submitted, preparing and ready orders, filters them by status,
// finds one by number, starts brewing, and runs a once-a-second timer that counts brewing orders down.
// BEYOND CSC110: extends JPanel (inheritance) so this class *is* a Swing panel we can put in a tab.
public class QueuePanel extends JPanel {
    private static final String SHOW_ALL = "All";
    // The pink highlight for the picked order: #e0bbbf written as red, green, blue (0-255).
    private static final Color HIGHLIGHT_PINK = new Color(224, 187, 191);

    private Cafe cafe;
    private DefaultListModel<Order> listModel;
    private JList<Order> orderList;
    private JCheckBox demoModeBox;
    private JComboBox<String> statusFilter;
    private JTextField findField;
    private JLabel messageLabel;

    public QueuePanel(Cafe cafe) {
        this.cafe = cafe;
        listModel = new DefaultListModel<Order>();
        orderList = new JList<Order>(listModel);
        orderList.setSelectionBackground(HIGHLIGHT_PINK);
        orderList.setSelectionForeground(Color.BLACK);
        demoModeBox = new JCheckBox("Demo mode (1 minute = 1 second)");
        String[] filterChoices = {SHOW_ALL, Order.SUBMITTED, Order.PREPARING, Order.READY};
        statusFilter = new JComboBox<String>(filterChoices);
        findField = new JTextField(4);
        messageLabel = new JLabel("Pick a submitted order and press Start brewing.");

        // BEYOND CSC110: a layout manager decides where things go (top, center, bottom).
        setLayout(new BorderLayout());
        add(new JScrollPane(orderList), BorderLayout.CENTER);
        JPanel topRows = new JPanel(new GridLayout(2, 1));
        topRows.add(makeButtonRow());
        topRows.add(makeFindRow());
        add(topRows, BorderLayout.NORTH);
        add(messageLabel, BorderLayout.SOUTH);

        // BEYOND CSC110: a Swing Timer runs the code in { } every 1000 ms (once a second).
        Timer brewTimer = new Timer(1000, event -> {
            cafe.tickAll();
            refresh();
        });
        brewTimer.start();
        refresh();
    }

    private JPanel makeButtonRow() {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton brewButton = new JButton("Start brewing");
        // BEYOND CSC110: this lambda is the code that runs when the button is clicked.
        brewButton.addActionListener(event -> startBrewingSelected());
        JButton receiptButton = new JButton("View receipt");
        receiptButton.addActionListener(event -> showReceiptForSelected());
        row.add(brewButton);
        row.add(receiptButton);
        row.add(demoModeBox);
        return row;
    }

    private JPanel makeFindRow() {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton findButton = new JButton("Find");
        // BEYOND CSC110: lambdas again. Changing the filter clears the search; Find (or Enter) searches.
        statusFilter.addActionListener(event -> {
            findField.setText("");
            refresh();
        });
        findButton.addActionListener(event -> findTypedOrder());
        findField.addActionListener(event -> findTypedOrder());
        row.add(new JLabel("Show:"));
        row.add(statusFilter);
        row.add(new JLabel("   Find order #"));
        row.add(findField);
        row.add(findButton);
        return row;
    }

    private void findTypedOrder() {
        int number;
        // BEYOND CSC110: parseInt crashes on text like "abc"; try/catch catches that and shows a message instead.
        try {
            number = Integer.parseInt(findField.getText().trim());
        } catch (NumberFormatException problem) {
            messageLabel.setText("Please type an order number, like 3.");
            return;
        }
        Order order = cafe.findOrder(number);
        if (order == null) {
            messageLabel.setText("There is no order #" + number + ".");
        } else if (order.getStatus().equals(Order.BUILDING)) {
            messageLabel.setText("Order #" + number + " is still being built, so it isn't in the queue yet.");
        } else {
            statusFilter.setSelectedItem(SHOW_ALL); // make sure the order is visible in the list
            refresh();
            orderList.setSelectedValue(order, true);
            messageLabel.setText("Found order #" + number + ": " + order.getStatus() + ".");
        }
    }

    private void startBrewingSelected() {
        Order order = orderList.getSelectedValue();
        if (order == null) {
            messageLabel.setText("Please pick an order first.");
            return;
        }
        String problem = cafe.startBrewing(order, demoModeBox.isSelected());
        if (problem.equals("")) {
            String length = order.getFocusMinutes() + " minutes";
            if (demoModeBox.isSelected()) {
                length = order.getFocusMinutes() + " seconds (demo mode)";
            }
            messageLabel.setText("Order #" + order.getNumber() + " is brewing for " + length + ". Time to focus!");
        } else {
            messageLabel.setText(problem);
        }
        refresh();
    }

    private void showReceiptForSelected() {
        Order order = orderList.getSelectedValue();
        if (order == null) {
            messageLabel.setText("Please pick an order first.");
            return;
        }
        String problem = order.checkReceipt();
        if (!problem.equals("")) {
            messageLabel.setText(problem);
            return;
        }
        // BEYOND CSC110: finds the main window this panel sits in, so the receipt pops up on top of it.
        JFrame mainWindow = (JFrame) SwingUtilities.getWindowAncestor(this);
        ReceiptDialog receipt = new ReceiptDialog(mainWindow, order);
        receipt.setVisible(true);
    }

    // Rebuilds the list from the Cafe, using the "Show:" filter. Orders still being built never appear.
    public void refresh() {
        Order selected = orderList.getSelectedValue();
        listModel.clear();
        // BEYOND CSC110: getSelectedItem() gives back a general Object; (String) tells Java it is really a String.
        String chosen = (String) statusFilter.getSelectedItem();
        ArrayList<Order> orders = cafe.getOrders();
        if (!chosen.equals(SHOW_ALL)) {
            orders = cafe.getOrdersWithStatus(chosen);
        }
        for (Order order : orders) {
            if (!order.getStatus().equals(Order.BUILDING)) {
                listModel.addElement(order);
            }
        }
        if (selected != null) {
            orderList.setSelectedValue(selected, false);
        }
    }
}
