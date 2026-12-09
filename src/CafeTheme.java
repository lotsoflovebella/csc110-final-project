import java.awt.Color;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.metal.DefaultMetalTheme;
import javax.swing.plaf.metal.MetalLookAndFeel;

// The café look: one place for every color and font in the app.
// Main calls install() once before any window is made, so every tab and pop-up gets the same style.
// BEYOND CSC110: extends DefaultMetalTheme (inheritance). Swing's cross-platform look draws field edges,
// tab lines and scrollbars with six "theme" colors, which are blue by default; we swap in café colors.
public class CafeTheme extends DefaultMetalTheme {
    // The palette, written as red, green, blue (0-255). The hex code is in each comment.
    public static final Color STRAWBERRY_CREAM = new Color(246, 214, 217); // #F6D6D9 tab strip
    public static final Color DUSTY_ROSE = new Color(224, 187, 191);       // #E0BBBF buttons, picked item
    public static final Color WARM_VANILLA = new Color(248, 237, 211);     // #F8EDD3 lists and text boxes
    public static final Color SAGE_GREEN = new Color(168, 184, 154);       // #A8B89A message line
    public static final Color HONEY_GOLD = new Color(217, 164, 65);        // #D9A441 button edges, title underline
    public static final Color LATTE = new Color(200, 169, 139);            // #C8A98B thin dividers
    public static final Color MOCHA = new Color(107, 75, 62);              // #6B4B3E all text
    public static final Color WARM_CREAM = new Color(255, 248, 238);       // #FFF8EE window background

    public static final Font TEXT_FONT = new Font("Georgia", Font.PLAIN, 14);
    public static final Font TITLE_FONT = new Font("Georgia", Font.BOLD, 20);

    // Sets the default colors and fonts for every kind of Swing part (buttons, labels, lists...).
    public static void install() {
        useSameLookOnEveryComputer();
        setColors("Panel", WARM_CREAM, MOCHA);
        setColors("Label", WARM_CREAM, MOCHA);
        setColors("CheckBox", WARM_CREAM, MOCHA);
        setColors("OptionPane", WARM_CREAM, MOCHA);
        setColors("Button", DUSTY_ROSE, MOCHA);
        setColors("List", WARM_VANILLA, MOCHA);
        setColors("ComboBox", WARM_VANILLA, MOCHA);
        setColors("TextField", WARM_VANILLA, MOCHA);
        setColors("TextArea", WARM_VANILLA, MOCHA);
        setColors("Viewport", WARM_VANILLA, MOCHA);
        setColors("TabbedPane", STRAWBERRY_CREAM, MOCHA);
        installDetails();

        String[] parts = {"Label", "Button", "CheckBox", "ComboBox", "List", "TextField",
                          "TabbedPane", "OptionPane.message", "OptionPane.button"};
        for (String part : parts) {
            UIManager.put(part + ".font", TEXT_FONT);
        }
    }

    // BEYOND CSC110: UIManager is Swing's settings book. "Button.background" is the default for all buttons.
    private static void setColors(String part, Color background, Color text) {
        UIManager.put(part + ".background", background);
        UIManager.put(part + ".foreground", text);
    }

    // The smaller touches: picked items, tabs, and the list border. (Buttons draw themselves: RoundedButton.)
    private static void installDetails() {
        UIManager.put("List.selectionBackground", DUSTY_ROSE);
        UIManager.put("List.selectionForeground", MOCHA);
        UIManager.put("ComboBox.selectionBackground", DUSTY_ROSE);
        UIManager.put("ComboBox.selectionForeground", MOCHA);
        UIManager.put("TabbedPane.selected", WARM_CREAM);
        UIManager.put("TabbedPane.contentAreaColor", WARM_CREAM);
        UIManager.put("TabbedPane.tabAreaBackground", STRAWBERRY_CREAM);
        UIManager.put("TabbedPane.unselectedBackground", STRAWBERRY_CREAM);
        UIManager.put("ScrollPane.border", BorderFactory.createLineBorder(LATTE, 1));
        // A flat latte outline for typing boxes, with a little space inside.
        Border latteLine = BorderFactory.createLineBorder(LATTE, 1);
        UIManager.put("TextField.border",
                BorderFactory.createCompoundBorder(latteLine, BorderFactory.createEmptyBorder(3, 6, 3, 6)));
    }

    // BEYOND CSC110: Macs normally draw their own buttons and ignore our colors. Swing's
    // "cross-platform" look obeys them, so the app looks the same on Mac and Windows.
    // try/catch: if that look can't be loaded, we keep the normal one instead of crashing.
    private static void useSameLookOnEveryComputer() {
        try {
            MetalLookAndFeel.setCurrentTheme(new CafeTheme()); // café colors instead of blue
            UIManager.setLookAndFeel(new MetalLookAndFeel());
        } catch (Exception problem) {
            System.out.println("Could not switch the look, using the normal one: " + problem.getMessage());
        }
    }

    // A big title for the top of a tab, underlined in honey gold like a recipe card heading.
    public static JLabel makeTitle(String text) {
        JLabel title = new JLabel(text);
        title.setFont(TITLE_FONT);
        title.setForeground(MOCHA);
        Border underline = BorderFactory.createMatteBorder(0, 0, 2, 0, HONEY_GOLD);
        title.setBorder(BorderFactory.createCompoundBorder(underline,
                BorderFactory.createEmptyBorder(0, 0, 6, 0)));
        return title;
    }

    // The message line at the bottom of a tab: vanilla card with a sage-green line on top.
    public static void styleMessage(JLabel message) {
        message.setOpaque(true); // BEYOND CSC110: labels are see-through unless told to paint their background
        message.setBackground(WARM_VANILLA);
        Border sageLine = BorderFactory.createMatteBorder(2, 0, 0, 0, SAGE_GREEN);
        message.setBorder(BorderFactory.createCompoundBorder(sageLine,
                BorderFactory.createEmptyBorder(6, 10, 6, 10)));
    }

    // ---------- The six theme colors (replacing Swing's blues) ----------
    // BEYOND CSC110: @Override means "use my version of this method instead of the parent class's".
    // "primary" colors are for picked/focused things; "secondary" colors are for edges and backgrounds.

    @Override
    protected ColorUIResource getPrimary1() {
        return new ColorUIResource(LATTE);            // focus outlines, selected tab edge
    }

    @Override
    protected ColorUIResource getPrimary2() {
        return new ColorUIResource(DUSTY_ROSE);       // highlights, scrollbar thumb
    }

    @Override
    protected ColorUIResource getPrimary3() {
        return new ColorUIResource(STRAWBERRY_CREAM); // soft highlights
    }

    @Override
    protected ColorUIResource getSecondary1() {
        return new ColorUIResource(LATTE);            // edges of boxes, the line under the tabs
    }

    @Override
    protected ColorUIResource getSecondary2() {
        return new ColorUIResource(STRAWBERRY_CREAM); // inner edges, inactive parts
    }

    @Override
    protected ColorUIResource getSecondary3() {
        return new ColorUIResource(WARM_CREAM);       // background of controls
    }
}
