import javax.swing.SwingUtilities;

// Entry point: loads the Cafe from the data/ folder and opens the main window.
// If there are no save files yet, the Cafe starts with the starter menu.
public class Main {
    public static final String DATA_FOLDER = "data";

    public static void main(String[] args) {
        Cafe cafe = CafeFileStore.load(DATA_FOLDER);
        // BEYOND CSC110: Swing windows must be created on the "event thread"; invokeLater does that.
        // The café colors and fonts must be set before the window is built.
        SwingUtilities.invokeLater(() -> {
            CafeTheme.install();
            new CafeWindow(cafe).setVisible(true);
        });
    }
}
