import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.plaf.basic.BasicButtonUI;

/**
 * UITheme defines the light-first design system for the Smart Weather application.
 *
 * It centralizes colors, typography, borders, and custom antialiased button rendering to
 * ensure high-contrast readability across all states (normal, hover, pressed, disabled)
 * and completely eliminates unreadable white-on-white text issues regardless of Look & Feel.
 */
public class UITheme {

    // Backgrounds
    public static final Color BG_WINDOW = new Color(0xF8, 0xFA, 0xFC);      // Slate 50
    public static final Color BG_SIDEBAR = new Color(0xFF, 0xFF, 0xFF);     // Pure White
    public static final Color CARD_BG = new Color(0xFF, 0xFF, 0xFF);        // Pure White
    public static final Color CARD_BORDER = new Color(0xE2, 0xE8, 0xF0);    // Slate 200
    public static final Color CARD_BORDER_HOVER = new Color(0xCB, 0xD5, 0xE1);

    // Text Hierarchy
    public static final Color TEXT_MAIN = new Color(0x0F, 0x17, 0x2A);      // Slate 900 (High contrast)
    public static final Color TEXT_MUTED = new Color(0x47, 0x55, 0x69);     // Slate 600
    public static final Color TEXT_FAINT = new Color(0x64, 0x74, 0x8B);     // Slate 500

    // Primary Accents
    public static final Color PRIMARY_BLUE = new Color(0x1D, 0x4E, 0xD8);   // Blue 700 (High contrast)
    public static final Color PRIMARY_BLUE_HOVER = new Color(0x1E, 0x3A, 0x8A); // Blue 900
    public static final Color PRIMARY_BLUE_LIGHT = new Color(0xEF, 0xF6, 0xFF); // Blue 50
    public static final Color PRIMARY_BLUE_BORDER = new Color(0x93, 0xC5, 0xFD); // Blue 300

    public static final Color ACCENT_GREEN = new Color(0x04, 0x78, 0x57);   // Emerald 700
    public static final Color ACCENT_GREEN_BG = new Color(0xEC, 0xFD, 0xF5); // Emerald 50

    public static final Color ACCENT_AMBER = new Color(0xB4, 0x53, 0x09);   // Amber 700
    public static final Color ACCENT_AMBER_BG = new Color(0xFF, 0xFB, 0xEB); // Amber 50

    public static final Color ACCENT_RED = new Color(0xB9, 0x1C, 0x1C);     // Red 700
    public static final Color ACCENT_RED_BG = new Color(0xFE, 0xF2, 0xF2);   // Red 50

    // Typography
    public static final Font FONT_HERO_TEMP = new Font("Segoe UI", Font.BOLD, 42);
    public static final Font FONT_TITLE_LARGE = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font FONT_TITLE_MEDIUM = new Font("Segoe UI", Font.BOLD, 15);
    public static final Font FONT_BODY_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_SMALL_BOLD = new Font("Segoe UI", Font.BOLD, 11);
    public static final Font FONT_MONO = new Font("Consolas", Font.PLAIN, 12);

    /**
     * Creates a standard white card panel with subtle slate border and padding.
     */
    public static JPanel createCardPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(CARD_BG);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(CARD_BORDER, 1, true),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)
        ));
        return panel;
    }

    /**
     * Custom antialiased button implementation that guarantees readable high contrast
     * across normal, hover, pressed, and disabled states. Bypasses native LookAndFeel
     * button painting to prevent any washing or invisible text.
     */
    public static class StyledButton extends JButton {
        private final Color normalBg;
        private final Color hoverBg;
        private final Color pressedBg;
        private final Color disabledBg;
        private final Color normalFg;
        private final Color hoverFg;
        private final Color disabledFg;
        private final Color borderColor;
        private final int cornerRadius;

        public StyledButton(String text, Color normalBg, Color hoverBg, Color pressedBg,
                            Color disabledBg, Color normalFg, Color hoverFg, Color disabledFg,
                            Color borderColor, int cornerRadius) {
            super(text);
            setUI(new BasicButtonUI()); // Force standard UI to avoid OS L&F overriding colors
            this.normalBg = normalBg;
            this.hoverBg = hoverBg;
            this.pressedBg = pressedBg;
            this.disabledBg = disabledBg;
            this.normalFg = normalFg;
            this.hoverFg = hoverFg;
            this.disabledFg = disabledFg;
            this.borderColor = borderColor;
            this.cornerRadius = cornerRadius;

            setBackground(normalBg);
            setForeground(normalFg);
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setOpaque(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setFont(FONT_BODY_BOLD);
        }

        @Override
        public Dimension getPreferredSize() {
            if (isPreferredSizeSet()) {
                return super.getPreferredSize();
            }
            FontMetrics fm = getFontMetrics(getFont());
            int textW = (getText() == null) ? 0 : fm.stringWidth(getText());
            int textH = fm.getHeight();
            return new Dimension(textW + 36, Math.max(38, textH + 16));
        }

        @Override
        public Dimension getMinimumSize() {
            if (isMinimumSizeSet()) {
                return super.getMinimumSize();
            }
            return getPreferredSize();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_NORMALIZE);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            Color bg;
            Color fg;

            if (!isEnabled()) {
                bg = disabledBg;
                fg = disabledFg;
            } else if (getModel().isPressed()) {
                bg = pressedBg;
                fg = hoverFg;
            } else if (getModel().isRollover()) {
                bg = hoverBg;
                fg = hoverFg;
            } else {
                bg = normalBg;
                fg = normalFg;
            }

            // Fill rounded background inside component bounds
            g2.setColor(bg);
            g2.fill(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1f, getHeight() - 1f, cornerRadius, cornerRadius));

            // Draw complete, consistent border on all 4 sides without edge clipping
            if (borderColor != null) {
                g2.setColor(borderColor);
                g2.setStroke(new BasicStroke(1.0f));
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1f, getHeight() - 1f, cornerRadius, cornerRadius));
            }

            // Draw text centered with guaranteed high contrast
            String txt = getText();
            if (txt != null && !txt.isEmpty()) {
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                int textW = fm.stringWidth(txt);
                int x = Math.max(10, (getWidth() - textW) / 2);
                int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                g2.setColor(fg);
                g2.drawString(txt, x, y);
            }

            g2.dispose();
        }

        @Override
        protected void paintBorder(Graphics g) {
            // Handled in paintComponent to preserve rounded corners and custom styling
        }
    }

    /**
     * Creates a primary action button with clean light background, bold dark navy text, and solid blue border.
     * Guaranteed 100% dark readable text before hover, on hover, pressed, and disabled.
     * Never white on pale background.
     */
    public static JButton createPrimaryButton(String text) {
        StyledButton btn = new StyledButton(
                text,
                new Color(0xEE, 0xF2, 0xFF),         // Normal BG: Soft Blue (#EEF2FF)
                new Color(0xDB, 0xEA, 0xFE),         // Hover BG: Medium Blue (#DBEAFE)
                new Color(0xBF, 0xDB, 0xFE),         // Pressed BG: Deeper Blue (#BFDBFE)
                new Color(0xF1, 0xF5, 0xF9),         // Disabled BG: (#F1F5F9)
                new Color(0x0F, 0x17, 0x2A),         // Normal FG: Pure Dark Slate 900 (DARK READABLE TEXT!)
                new Color(0x0F, 0x17, 0x2A),         // Hover FG: Pure Dark Slate 900
                new Color(0x64, 0x74, 0x8B),         // Disabled FG: Slate 500 (Never white on pale)
                new Color(0x25, 0x63, 0xEB),         // Border: Vibrant Blue 2px (#2563EB)
                8
        );
        btn.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));
        return btn;
    }

    /**
     * Creates a secondary button with clean white background, dark slate text, and crisp slate border.
     */
    public static JButton createSecondaryButton(String text) {
        StyledButton btn = new StyledButton(
                text,
                Color.WHITE,                         // Normal BG: Pure White
                new Color(0xF1, 0xF5, 0xF9),         // Hover BG: Slate 100
                new Color(0xE2, 0xE8, 0xF0),         // Pressed BG: Slate 200
                new Color(0xF8, 0xFA, 0xFC),         // Disabled BG
                TEXT_MAIN,                           // Normal FG: Pure Dark Slate 900 (DARK READABLE TEXT!)
                TEXT_MAIN,                           // Hover FG: Pure Dark Slate 900
                new Color(0x94, 0xA3, 0xB8),         // Disabled FG: Slate 400
                new Color(0x64, 0x74, 0x8B),         // Border: Slate 500 (Clearly defined)
                8
        );
        btn.setBorder(BorderFactory.createEmptyBorder(6, 16, 6, 16));
        return btn;
    }

    /**
     * Creates a pill button (e.g. for quick city selection chips).
     */
    public static JButton createPillButton(String text) {
        StyledButton btn = new StyledButton(
                text,
                Color.WHITE,                         // Normal BG: White
                PRIMARY_BLUE_LIGHT,                  // Hover BG: Light Blue
                new Color(0xDB, 0xEA, 0xFE),         // Pressed BG
                new Color(0xF8, 0xFA, 0xFC),         // Disabled BG
                PRIMARY_BLUE,                        // Normal FG: Blue 700
                PRIMARY_BLUE_HOVER,                  // Hover FG: Blue 900
                TEXT_MUTED,                          // Disabled FG
                PRIMARY_BLUE_BORDER,                 // Border: Blue 300
                14
        );
        btn.setFont(FONT_SMALL_BOLD);
        btn.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));
        btn.setFocusable(false);
        return btn;
    }

    /**
     * Creates an outline action button.
     */
    public static JButton createOutlineButton(String text) {
        StyledButton btn = new StyledButton(
                text,
                Color.WHITE,
                PRIMARY_BLUE_LIGHT,
                new Color(0xDB, 0xEA, 0xFE),
                new Color(0xF8, 0xFA, 0xFC),
                PRIMARY_BLUE,
                PRIMARY_BLUE_HOVER,
                TEXT_MUTED,
                PRIMARY_BLUE,
                8
        );
        btn.setBorder(BorderFactory.createEmptyBorder(6, 16, 6, 16));
        return btn;
    }
}
