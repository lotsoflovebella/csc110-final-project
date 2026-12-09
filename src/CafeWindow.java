import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JTabbedPane;

// The main app window. It holds one tab per screen; each tab is a panel that talks to the Cafe.
// When the window closes, it saves the Cafe to the data/ folder.
// BEYOND CSC110: extends JFrame (inheritance) so this class *is* a Swing window.
public class CafeWindow extends JFrame {
    private Cafe cafe;

    public CafeWindow(Cafe cafe) {
        super("Fablemere Café");
        this.cafe = cafe;
        JTabbedPane tabs = new JTabbedPane();
        OrderPanel orderPanel = new OrderPanel(cafe);
        tabs.addTab("Order", orderPanel);
        tabs.addTab("Queue", new QueuePanel(cafe));
        StatsPanel statsPanel = new StatsPanel(cafe);
        tabs.addTab("Stats", statsPanel);
        tabs.addTab("Menu", new MenuPanel(cafe));
        // BEYOND CSC110: a lambda listener. Whenever the picked tab changes, the order and stats tabs re-read the Cafe.
        tabs.addChangeListener(e -> {
            orderPanel.refresh();
            statsPanel.refresh();
        });
        add(tabs);
        setSize(760, 480);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        // BEYOND CSC110: an anonymous class that Swing calls just before the window closes.
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                saveCafe();
            }
        });
    }

    // Saves everything; if it fails, the user is told before the app quits.
    private void saveCafe() {
        String problem = CafeFileStore.save(cafe, Main.DATA_FOLDER);
        if (!problem.equals("")) {
            JOptionPane.showMessageDialog(this, problem, "Save failed", JOptionPane.WARNING_MESSAGE);
        }
    }
}
