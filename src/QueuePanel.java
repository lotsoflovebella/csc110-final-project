import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;

import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.Timer;

// The order queue screen: lists submitted, preparing and ready orders, starts brewing,
// and runs a once-a-second timer that asks the Cafe to count every brewing order down.
// BEYOND CSC110: extends JPanel (inheritance) so this class *is* a Swing panel we can put in a tab.
public class QueuePanel extends JPanel {
    private Cafe cafe;
    private DefaultListModel<Order> listModel;
    private JList<Order> orderList;
    private JCheckBox demoModeBox;
    private JLabel messageLabel;

    public QueuePanel(Cafe cafe) {
        this.cafe = cafe;
        listModel = new DefaultListModel<Order>();
        orderList = new JList<Order>(listModel);
        demoModeBox = new JCheckBox("Demo mode (1 minute = 1 second)");
        messageLabel = new JLabel("Pick a submitted order and press Start brewing.");

        // BEYOND CSC110: a layout manager decides where things go (top, center, bottom).
        setLayout(new BorderLayout());
        add(new JScrollPane(orderList), BorderLayout.CENTER);
        add(makeButtonRow(), BorderLayout.NORTH);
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
        row.add(brewButton);
        row.add(demoModeBox);
        return row;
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

    // Rebuilds the list from the Cafe. Orders still being built aren't in the queue yet.
    public void refresh() {
        int selected = orderList.getSelectedIndex();
        listModel.clear();
        ArrayList<Order> orders = cafe.getOrders();
        for (Order order : orders) {
            if (!order.getStatus().equals(Order.BUILDING)) {
                listModel.addElement(order);
            }
        }
        if (selected >= 0 && selected < listModel.size()) {
            orderList.setSelectedIndex(selected);
        }
    }
}
