import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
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
        listenForDoubleClicks();
        demoModeBox = new JCheckBox("Demo mode (1 min = 1 sec)");
        String[] filterChoices = {SHOW_ALL, Order.SUBMITTED, Order.PREPARING, Order.READY};
        statusFilter = new JComboBox<String>(filterChoices);
        findField = new JTextField(4);
        messageLabel = new JLabel("Pick an order and press Start brewing. Double-click a brewing order to pause it.");
        CafeTheme.styleMessage(messageLabel);

        // BEYOND CSC110: a layout manager decides where things go (top, center, bottom).
        // Top: title + search tools. Center: the list. Bottom: action buttons + message line.
        setLayout(new BorderLayout(0, 10));
        setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        JPanel top = new JPanel(new BorderLayout(0, 10));
        top.add(CafeTheme.makeTitle("Order queue"), BorderLayout.NORTH);
        top.add(makeFindRow(), BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(orderList), BorderLayout.CENTER);
        JPanel bottom = new JPanel(new BorderLayout(0, 10));
        bottom.add(makeButtonRow(), BorderLayout.NORTH);
        bottom.add(messageLabel, BorderLayout.SOUTH);
        add(bottom, BorderLayout.SOUTH);

        // BEYOND CSC110: a Swing Timer runs the code in { } every 1000 ms (once a second).
        Timer brewTimer = new Timer(1000, event -> {
            cafe.tickAll();
            refresh();
        });
        brewTimer.start();
        refresh();
    }

    // BEYOND CSC110: a MouseAdapter is a ready-made mouse listener; we only fill in what a click does.
    // getClickCount() is 2 for a double-click, so a single click still just picks the order.
    private void listenForDoubleClicks() {
        orderList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                if (event.getClickCount() == 2) {
                    togglePauseSelected();
                }
            }
        });
    }

    // A study break: pauses the picked brewing order, or resumes it if it was paused.
    private void togglePauseSelected() {
        Order order = orderList.getSelectedValue();
        if (order == null) {
            return;
        }
        String problem = cafe.togglePause(order);
        if (!problem.equals("")) {
            messageLabel.setText(problem);
        } else if (order.isPaused()) {
            messageLabel.setText("Order #" + order.getNumber() + " is paused. Enjoy your break! Double-click to resume.");
        } else {
            messageLabel.setText("Order #" + order.getNumber() + " is brewing again. Back to focus!");
        }
        refresh();
    }

    // The action row under the list: buttons on the left, the demo-mode checkbox on the right.
    private JPanel makeButtonRow() {
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        RoundedButton brewButton = new RoundedButton("Start brewing");
        // BEYOND CSC110: this lambda is the code that runs when the button is clicked.
        brewButton.addActionListener(event -> startBrewingSelected());
        RoundedButton receiptButton = new RoundedButton("View receipt");
        receiptButton.addActionListener(event -> showReceiptForSelected());
        buttons.add(brewButton);
        buttons.add(receiptButton);
        JPanel row = new JPanel(new BorderLayout());
        row.add(buttons, BorderLayout.WEST);
        row.add(demoModeBox, BorderLayout.EAST);
        return row;
    }

    // The search row above the list: status filter on the left, find-by-number on the right.
    private JPanel makeFindRow() {
        RoundedButton findButton = new RoundedButton("Find");
        // BEYOND CSC110: lambdas again. Changing the filter clears the search; Find (or Enter) searches.
        statusFilter.addActionListener(event -> {
            findField.setText("");
            refresh();
        });
        findButton.addActionListener(event -> findTypedOrder());
        findField.addActionListener(event -> findTypedOrder());
        JPanel filterSide = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        filterSide.add(new JLabel("Show:"));
        filterSide.add(statusFilter);
        JPanel findSide = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        findSide.add(new JLabel("Find #"));
        findSide.add(findField);
        findSide.add(findButton);
        JPanel row = new JPanel(new BorderLayout());
        row.add(filterSide, BorderLayout.WEST);
        row.add(findSide, BorderLayout.EAST);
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
