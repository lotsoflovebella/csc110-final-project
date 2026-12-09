import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.BorderFactory;
import javax.swing.JButton;

// A café-style button with rounded corners: dusty rose, strawberry cream while pressed, thin gold edge.
// It only changes how the button looks; clicking works exactly like a normal JButton.
// BEYOND CSC110: extends JButton (inheritance) so it keeps every normal button feature.
public class RoundedButton extends JButton {
    private static final int ROUNDNESS = 18; // how curved the corners are, in pixels

    public RoundedButton(String text) {
        super(text);
        // BEYOND CSC110: turn off the normal square background and border; paintComponent draws ours.
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(6, 16, 6, 16)); // space around the text
    }

    // BEYOND CSC110: Swing calls paintComponent whenever the button needs drawing.
    // We draw a filled rounded rectangle, then let JButton draw the text on top.
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D pen = (Graphics2D) g.create();
        pen.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); // smooth curves
        if (getModel().isPressed()) {
            pen.setColor(CafeTheme.STRAWBERRY_CREAM);
        } else {
            pen.setColor(CafeTheme.DUSTY_ROSE);
        }
        pen.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, ROUNDNESS, ROUNDNESS);
        pen.setColor(CafeTheme.HONEY_GOLD);
        pen.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, ROUNDNESS, ROUNDNESS);
        pen.dispose();
        super.paintComponent(g);
    }
}
