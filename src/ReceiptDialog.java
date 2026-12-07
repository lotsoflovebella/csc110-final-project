import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.Insets;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JTextArea;

// A small pop-up window that shows one finished order's receipt.
// It only displays text; the receipt itself is built by Order.getReceiptText().
// BEYOND CSC110: extends JDialog (inheritance) so this class *is* a pop-up window.
public class ReceiptDialog extends JDialog {

    public ReceiptDialog(JFrame owner, Order order) {
        // BEYOND CSC110: super(...) runs JDialog's constructor: owner window, title, and "modal"
        // (true = you must close the receipt before clicking the main window again).
        super(owner, "Receipt for order #" + order.getNumber(), true);

        JTextArea receiptArea = new JTextArea(order.getReceiptText());
        receiptArea.setEditable(false);
        receiptArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        receiptArea.setMargin(new Insets(10, 10, 10, 10));

        JButton closeButton = new JButton("Close");
        // BEYOND CSC110: this lambda runs when Close is clicked; dispose() closes the window.
        closeButton.addActionListener(event -> dispose());
        JPanel buttonRow = new JPanel();
        buttonRow.add(closeButton);

        setLayout(new BorderLayout());
        add(receiptArea, BorderLayout.CENTER);
        add(buttonRow, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(owner);
    }
}
