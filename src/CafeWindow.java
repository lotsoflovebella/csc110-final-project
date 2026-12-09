import javax.swing.JFrame;
import javax.swing.JTabbedPane;

// The main app window. It holds one tab per screen; each tab is a panel that talks to the Cafe.
// More tabs (Menu, Order) are added as those features are built.
// BEYOND CSC110: extends JFrame (inheritance) so this class *is* a Swing window.
public class CafeWindow extends JFrame {

    public CafeWindow(Cafe cafe) {
        super("Fablemere Café");
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Queue", new QueuePanel(cafe));
        StatsPanel statsPanel = new StatsPanel(cafe);
        tabs.addTab("Stats", statsPanel);
        // BEYOND CSC110: a lambda listener. Whenever the picked tab changes, the stats re-read their numbers.
        tabs.addChangeListener(e -> statsPanel.refresh());
        add(tabs);
        setSize(640, 420);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }
}
