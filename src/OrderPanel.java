import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;

// The order builder screen: pick a drink, size, add-ons and quantity, add lines to the current order,
// change or remove lines, then submit it to the queue. Every rule is checked by Cafe or Order, not here.
// BEYOND CSC110: extends JPanel (inheritance) so this class *is* a Swing panel we can put in a tab.
public class OrderPanel extends JPanel {
    private Cafe cafe;
    private Order currentOrder; // null until the first line is added
    private JComboBox<MenuItem> drinkChoice;
    private JComboBox<Size> sizeChoice;
    private JTextField quantityField;
    private JPanel addOnRow;
    private ArrayList<JCheckBox> addOnBoxes;
    private DefaultListModel<OrderLine> lineModel;
    private JList<OrderLine> lineList;
    private JLabel totalLabel;
    private JLabel messageLabel;

    public OrderPanel(Cafe cafe) {
        this.cafe = cafe;
        currentOrder = findUnfinishedOrder();
        drinkChoice = new JComboBox<MenuItem>();
        sizeChoice = new JComboBox<Size>();
        quantityField = new JTextField("1", 3);
        addOnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        addOnBoxes = new ArrayList<JCheckBox>();
        lineModel = new DefaultListModel<OrderLine>();
        lineList = new JList<OrderLine>(lineModel);
        totalLabel = new JLabel();
        totalLabel.setFont(CafeTheme.TITLE_FONT);
        messageLabel = new JLabel("Choose a drink and press Add line.");
        CafeTheme.styleMessage(messageLabel);

        // BEYOND CSC110: a layout manager decides where things go (top, center, bottom).
        setLayout(new BorderLayout(0, 10));
        setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        JPanel top = new JPanel(new BorderLayout(0, 10));
        top.add(CafeTheme.makeTitle("Build an order"), BorderLayout.NORTH);
        top.add(makeChooser(), BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(lineList), BorderLayout.CENTER);
        JPanel bottom = new JPanel(new BorderLayout(0, 10));
        bottom.add(makeButtonRow(), BorderLayout.NORTH);
        bottom.add(messageLabel, BorderLayout.SOUTH);
        add(bottom, BorderLayout.SOUTH);
        refresh();
    }

    // If the app was closed in the middle of building an order, carry on with that one.
    private Order findUnfinishedOrder() {
        ArrayList<Order> building = cafe.getOrdersWithStatus(Order.BUILDING);
        if (building.size() > 0) {
            return building.get(0);
        }
        return null;
    }

    // Two rows: drink, size and quantity on top; one checkbox per add-on underneath.
    private JPanel makeChooser() {
        JPanel firstRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        firstRow.add(new JLabel("Drink:"));
        firstRow.add(drinkChoice);
        firstRow.add(new JLabel("Size:"));
        firstRow.add(sizeChoice);
        firstRow.add(new JLabel("Qty:"));
        firstRow.add(quantityField);
        JPanel chooser = new JPanel(new GridLayout(2, 1, 0, 6));
        chooser.add(firstRow);
        chooser.add(addOnRow);
        return chooser;
    }

    // Buttons on the left, the order total on the right.
    private JPanel makeButtonRow() {
        RoundedButton addButton = new RoundedButton("Add line");
        RoundedButton changeButton = new RoundedButton("Change qty");
        RoundedButton removeButton = new RoundedButton("Remove line");
        RoundedButton submitButton = new RoundedButton("Submit order");
        // BEYOND CSC110: each lambda is the code that runs when that button is clicked.
        addButton.addActionListener(event -> addLine());
        changeButton.addActionListener(event -> changeQuantity());
        removeButton.addActionListener(event -> removeLine());
        submitButton.addActionListener(event -> submitOrder());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.add(addButton);
        buttons.add(changeButton);
        buttons.add(removeButton);
        buttons.add(submitButton);
        JPanel row = new JPanel(new BorderLayout());
        row.add(buttons, BorderLayout.WEST);
        row.add(totalLabel, BorderLayout.EAST);
        return row;
    }

    // Reads the quantity box. Returns 0 for text that isn't a whole number, so the model rejects it.
    private int readQuantity() {
        // BEYOND CSC110: parseInt crashes on text like "abc"; try/catch catches that instead.
        try {
            return Integer.parseInt(quantityField.getText().trim());
        } catch (NumberFormatException problem) {
            return 0;
        }
    }

    private void addLine() {
        // BEYOND CSC110: getSelectedItem() gives back a general Object; (MenuItem) and (Size) say what it really is.
        MenuItem drink = (MenuItem) drinkChoice.getSelectedItem();
        Size size = (Size) sizeChoice.getSelectedItem();
        if (drink == null || size == null) {
            messageLabel.setText("Please choose a drink and a size.");
            return;
        }
        ArrayList<String> addOnNames = new ArrayList<String>();
        for (JCheckBox box : addOnBoxes) {
            if (box.isSelected()) {
                addOnNames.add(box.getText());
            }
        }
        if (currentOrder == null) {
            currentOrder = cafe.startNewOrder();
        }
        String problem = cafe.addLine(currentOrder, drink.getName(), size.getName(), addOnNames, readQuantity());
        if (problem.equals("")) {
            messageLabel.setText("Added " + size.getName() + " " + drink.getName() + ".");
        } else {
            messageLabel.setText(problem);
        }
        refreshLines();
    }

    private void changeQuantity() {
        int index = lineList.getSelectedIndex();
        if (currentOrder == null || index == -1) {
            messageLabel.setText("Pick a line first, type the new quantity in Qty, then press Change qty.");
            return;
        }
        String problem = currentOrder.changeQuantity(index, readQuantity());
        if (problem.equals("")) {
            messageLabel.setText("Quantity changed.");
        } else {
            messageLabel.setText(problem);
        }
        refreshLines();
    }

    private void removeLine() {
        int index = lineList.getSelectedIndex();
        if (currentOrder == null || index == -1) {
            messageLabel.setText("Pick a line to remove first.");
            return;
        }
        String problem = currentOrder.removeLine(index);
        if (problem.equals("")) {
            messageLabel.setText("Line removed.");
        } else {
            messageLabel.setText(problem);
        }
        refreshLines();
    }

    // Sends the order to the queue. After that it is locked, so the next line starts a new order.
    private void submitOrder() {
        if (currentOrder == null) {
            messageLabel.setText("You can't submit an empty order. Add a drink first.");
            return;
        }
        String problem = cafe.submitOrder(currentOrder);
        if (problem.equals("")) {
            messageLabel.setText("Order #" + currentOrder.getNumber() + " submitted! Find it on the Queue tab.");
            currentOrder = null;
        } else {
            messageLabel.setText(problem);
        }
        refreshLines();
    }

    // Re-reads the menu (it may have changed on another tab) and the current order.
    // CafeWindow calls this each time a tab is picked.
    public void refresh() {
        MenuItem pickedDrink = (MenuItem) drinkChoice.getSelectedItem();
        Size pickedSize = (Size) sizeChoice.getSelectedItem();
        drinkChoice.removeAllItems();
        for (MenuItem item : cafe.getMenu()) {
            drinkChoice.addItem(item);
        }
        sizeChoice.removeAllItems();
        for (Size size : cafe.getSizes()) {
            sizeChoice.addItem(size);
        }
        if (pickedDrink != null) {
            drinkChoice.setSelectedItem(pickedDrink);
        }
        if (pickedSize != null) {
            sizeChoice.setSelectedItem(pickedSize);
        }
        refreshAddOns();
        refreshLines();
    }

    // One checkbox per add-on on the menu, labeled with the add-on's name.
    private void refreshAddOns() {
        addOnRow.removeAll();
        addOnBoxes.clear();
        addOnRow.add(new JLabel("Add-ons:"));
        for (AddOn addOn : cafe.getAddOns()) {
            JCheckBox box = new JCheckBox(addOn.getName());
            addOnBoxes.add(box);
            addOnRow.add(box);
        }
        addOnRow.revalidate(); // BEYOND CSC110: tells Swing to lay out the new checkboxes
    }

    // Shows the current order's lines and its total.
    private void refreshLines() {
        lineModel.clear();
        if (currentOrder == null) {
            totalLabel.setText("New order · Total: 0 ✦");
            return;
        }
        for (OrderLine line : currentOrder.getLines()) {
            lineModel.addElement(line);
        }
        totalLabel.setText("Order #" + currentOrder.getNumber() + " · Total: " + currentOrder.getTotal() + " ✦");
    }
}
