import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;

// The menu manager screen (F1): add drinks and add-ons, change prices, mark drinks available or not,
// and change each size's extra price. One kind (Drinks, Sizes or Add-ons) is shown at a time.
// Every rule is checked by Cafe; this panel only shows the result.
// BEYOND CSC110: extends JPanel (inheritance) so this class *is* a Swing panel we can put in a tab.
public class MenuPanel extends JPanel {
    private static final String DRINKS = "Drinks";
    private static final String SIZES = "Sizes";
    private static final String ADD_ONS = "Add-ons";

    private Cafe cafe;
    private JPanel cards;
    private CardLayout cardSwitcher;
    private DefaultListModel<MenuItem> drinkModel;
    private JList<MenuItem> drinkList;
    private DefaultListModel<Size> sizeModel;
    private JList<Size> sizeList;
    private DefaultListModel<AddOn> addOnModel;
    private JList<AddOn> addOnList;
    private JTextField drinkNameField;
    private JTextField drinkPriceField;
    private JCheckBox caffeineFreeBox;
    private JTextField sizeExtraField;
    private JTextField addOnNameField;
    private JTextField addOnPriceField;
    private JLabel messageLabel;

    public MenuPanel(Cafe cafe) {
        this.cafe = cafe;
        drinkModel = new DefaultListModel<MenuItem>();
        drinkList = new JList<MenuItem>(drinkModel);
        sizeModel = new DefaultListModel<Size>();
        sizeList = new JList<Size>(sizeModel);
        addOnModel = new DefaultListModel<AddOn>();
        addOnList = new JList<AddOn>(addOnModel);
        drinkNameField = new JTextField(14);
        drinkPriceField = new JTextField(3);
        caffeineFreeBox = new JCheckBox("Caffeine-free");
        sizeExtraField = new JTextField(3);
        addOnNameField = new JTextField(14);
        addOnPriceField = new JTextField(3);
        messageLabel = new JLabel("Showing Drinks. Pick one in the list, or type a new name and price.");
        CafeTheme.styleMessage(messageLabel);

        // BEYOND CSC110: a layout manager decides where things go (top, center, bottom).
        setLayout(new BorderLayout(0, 12));
        setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        JPanel top = new JPanel(new BorderLayout(0, 10));
        top.add(CafeTheme.makeTitle("Menu manager"), BorderLayout.NORTH);
        top.add(makeSwitchRow(), BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);
        // BEYOND CSC110: CardLayout stacks panels like a deck of cards and shows one at a time.
        cardSwitcher = new CardLayout();
        cards = new JPanel(cardSwitcher);
        cards.add(makeDrinkCard(), DRINKS);
        cards.add(makeSizeCard(), SIZES);
        cards.add(makeAddOnCard(), ADD_ONS);
        add(cards, BorderLayout.CENTER);
        add(messageLabel, BorderLayout.SOUTH);
        refresh();
    }

    // The three buttons at the top that pick which kind of menu thing is shown.
    private JPanel makeSwitchRow() {
        JPanel row = makeRow();
        row.add(new JLabel("Show:"));
        String[] kinds = {DRINKS, SIZES, ADD_ONS};
        for (String kind : kinds) {
            RoundedButton button = new RoundedButton(kind);
            // BEYOND CSC110: a lambda; clicking shows the card with the same name as the button.
            button.addActionListener(event -> showKind(kind));
            row.add(button);
        }
        return row;
    }

    private void showKind(String kind) {
        cardSwitcher.show(cards, kind);
        messageLabel.setText("Showing " + kind + ". Pick one in the list, or type a new name and price.");
    }

    // One card: the list in the middle, a row of boxes and a row of buttons underneath.
    private JPanel makeCard(JList<?> list, JPanel fieldRow, JPanel buttonRow) {
        JPanel controls = new JPanel(new GridLayout(2, 1, 0, 10));
        controls.add(fieldRow);
        controls.add(buttonRow);
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.add(new JScrollPane(list), BorderLayout.CENTER);
        card.add(controls, BorderLayout.SOUTH);
        return card;
    }

    // A row of parts laid out left to right, with room between them.
    private JPanel makeRow() {
        return new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
    }

    private JPanel makeDrinkCard() {
        RoundedButton addButton = new RoundedButton("Add drink");
        RoundedButton priceButton = new RoundedButton("Change price");
        RoundedButton availableButton = new RoundedButton("Available on/off");
        // BEYOND CSC110: each lambda is the code that runs when that button is clicked.
        addButton.addActionListener(event -> addDrink());
        priceButton.addActionListener(event -> changeDrinkPrice());
        availableButton.addActionListener(event -> toggleAvailable());
        JPanel fieldRow = makeRow();
        fieldRow.add(new JLabel("Name:"));
        fieldRow.add(drinkNameField);
        fieldRow.add(new JLabel("Price:"));
        fieldRow.add(drinkPriceField);
        fieldRow.add(caffeineFreeBox);
        JPanel buttonRow = makeRow();
        buttonRow.add(addButton);
        buttonRow.add(priceButton);
        buttonRow.add(availableButton);
        return makeCard(drinkList, fieldRow, buttonRow);
    }

    private JPanel makeSizeCard() {
        RoundedButton extraButton = new RoundedButton("Change extra price");
        extraButton.addActionListener(event -> changeSizeExtra());
        JPanel fieldRow = makeRow();
        fieldRow.add(new JLabel("Extra price:"));
        fieldRow.add(sizeExtraField);
        fieldRow.add(new JLabel("(a size's focus minutes don't change)"));
        JPanel buttonRow = makeRow();
        buttonRow.add(extraButton);
        return makeCard(sizeList, fieldRow, buttonRow);
    }

    private JPanel makeAddOnCard() {
        RoundedButton addButton = new RoundedButton("Add add-on");
        RoundedButton priceButton = new RoundedButton("Change price");
        addButton.addActionListener(event -> addAddOn());
        priceButton.addActionListener(event -> changeAddOnPrice());
        JPanel fieldRow = makeRow();
        fieldRow.add(new JLabel("Name:"));
        fieldRow.add(addOnNameField);
        fieldRow.add(new JLabel("Price:"));
        fieldRow.add(addOnPriceField);
        JPanel buttonRow = makeRow();
        buttonRow.add(addButton);
        buttonRow.add(priceButton);
        return makeCard(addOnList, fieldRow, buttonRow);
    }

    // Reads a price box. Returns -1 for text that isn't a whole number, so Cafe rejects it.
    private int readNumber(JTextField field) {
        // BEYOND CSC110: parseInt crashes on text like "abc"; try/catch catches that instead.
        try {
            return Integer.parseInt(field.getText().trim());
        } catch (NumberFormatException problem) {
            return -1;
        }
    }

    // Shows "" (success) as the friendly message, or the error from Cafe. Then redraws the lists.
    private void showResult(String problem, String successMessage) {
        if (problem.equals("")) {
            messageLabel.setText(successMessage);
        } else {
            messageLabel.setText(problem);
        }
        refresh();
    }

    private void addDrink() {
        String name = drinkNameField.getText().trim();
        String problem = cafe.addMenuItem(name, readNumber(drinkPriceField), caffeineFreeBox.isSelected());
        showResult(problem, "Added " + name + " to the menu.");
    }

    private void changeDrinkPrice() {
        MenuItem drink = drinkList.getSelectedValue();
        if (drink == null) {
            messageLabel.setText("Pick a drink, type the new price in Price, then press Change price.");
            return;
        }
        String problem = cafe.setItemPrice(drink.getName(), readNumber(drinkPriceField));
        showResult(problem, drink.getName() + " now costs " + drink.getBasePrice() + " ✦.");
    }

    // Flips the picked drink between available and unavailable.
    private void toggleAvailable() {
        MenuItem drink = drinkList.getSelectedValue();
        if (drink == null) {
            messageLabel.setText("Pick a drink first.");
            return;
        }
        boolean nowAvailable = !drink.isAvailable();
        String problem = cafe.setItemAvailable(drink.getName(), nowAvailable);
        if (nowAvailable) {
            showResult(problem, drink.getName() + " is available again.");
        } else {
            showResult(problem, drink.getName() + " is now unavailable and can't be ordered.");
        }
    }

    private void changeSizeExtra() {
        Size size = sizeList.getSelectedValue();
        if (size == null) {
            messageLabel.setText("Pick a size, type the extra price, then press Change extra price.");
            return;
        }
        String problem = cafe.setSizeExtra(size.getName(), readNumber(sizeExtraField));
        showResult(problem, size.getName() + " now adds +" + size.getExtraPrice() + " ✦.");
    }

    private void addAddOn() {
        String name = addOnNameField.getText().trim();
        String problem = cafe.addAddOn(name, readNumber(addOnPriceField));
        showResult(problem, "Added " + name + " to the add-ons.");
    }

    private void changeAddOnPrice() {
        AddOn addOn = addOnList.getSelectedValue();
        if (addOn == null) {
            messageLabel.setText("Pick an add-on, type the new price in Price, then press Change price.");
            return;
        }
        String problem = cafe.setAddOnPrice(addOn.getName(), readNumber(addOnPriceField));
        showResult(problem, addOn.getName() + " now costs " + addOn.getPrice() + " ✦.");
    }

    // Re-reads all three lists from the Cafe so they always show the latest prices.
    public void refresh() {
        drinkModel.clear();
        for (MenuItem item : cafe.getMenu()) {
            drinkModel.addElement(item);
        }
        sizeModel.clear();
        for (Size size : cafe.getSizes()) {
            sizeModel.addElement(size);
        }
        addOnModel.clear();
        for (AddOn addOn : cafe.getAddOns()) {
            addOnModel.addElement(addOn);
        }
    }
}
