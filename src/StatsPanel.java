import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;

// The study stats screen: shows how many focus sessions (READY orders) are finished
// and how many stars they earned. It only asks the Cafe for the numbers; the rule lives in Cafe.
// BEYOND CSC110: extends JPanel (inheritance) so this class *is* a Swing panel we can put in a tab.
public class StatsPanel extends JPanel {
    private Cafe cafe;
    private JLabel countLabel;
    private JLabel starsLabel;

    public StatsPanel(Cafe cafe) {
        this.cafe = cafe;
        // BEYOND CSC110: GridLayout stacks the parts in rows; the border adds space around the edge.
        setLayout(new GridLayout(3, 1));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        add(CafeTheme.makeTitle("Study stats"));
        countLabel = new JLabel();
        starsLabel = new JLabel();
        add(countLabel);
        add(starsLabel);
        refresh();
    }

    // Reads the latest numbers from the Cafe. CafeWindow calls this each time the Stats tab is opened.
    public void refresh() {
        countLabel.setText("Finished focus sessions (ready orders): " + cafe.getFinishedCount());
        starsLabel.setText("Total stars earned: " + cafe.getFinishedStars() + " ✦");
    }
}
