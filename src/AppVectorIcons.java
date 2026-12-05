import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.AbstractButton;
import javax.swing.Icon;

/**
 * AppVectorIcons provides pure Java2D vector icons.
 *
 * It guarantees 100% reliable rendering on all platforms without relying on
 * operating system emoji fonts, character glyphs, or external image assets.
 * Zero broken square boxes can ever occur.
 */
public class AppVectorIcons {

    public enum IconType {
        BRAND,
        WEATHER,
        ALERTS,
        PATTERNS,
        ACTIVITY,
        ABOUT
    }

    /**
     * Creates a vector icon of the specified type with dynamic state-based coloring.
     */
    public static Icon createNavIcon(IconType type, int size) {
        return new VectorNavIcon(type, size);
    }

    private static class VectorNavIcon implements Icon {
        private final IconType type;
        private final int size;

        public VectorNavIcon(IconType type, int size) {
            this.type = type;
            this.size = size;
        }

        @Override
        public int getIconWidth() {
            return size;
        }

        @Override
        public int getIconHeight() {
            return size;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

            // Determine color from component state if it's a button
            Color iconColor = UITheme.TEXT_MUTED;
            if (c instanceof AbstractButton) {
                AbstractButton btn = (AbstractButton) c;
                if (btn.getBackground().equals(UITheme.PRIMARY_BLUE_LIGHT)) {
                    iconColor = UITheme.PRIMARY_BLUE;
                } else if (btn.getModel().isRollover()) {
                    iconColor = UITheme.TEXT_MAIN;
                }
            }

            switch (type) {
                case BRAND:
                    drawBrand(g2, x, y, size);
                    break;
                case WEATHER:
                    drawWeather(g2, x, y, size, iconColor);
                    break;
                case ALERTS:
                    drawAlerts(g2, x, y, size, iconColor);
                    break;
                case PATTERNS:
                    drawPatterns(g2, x, y, size, iconColor);
                    break;
                case ACTIVITY:
                    drawActivity(g2, x, y, size, iconColor);
                    break;
                case ABOUT:
                    drawAbout(g2, x, y, size, iconColor);
                    break;
            }

            g2.dispose();
        }
    }

    // 1. BRAND ICON: Vibrant blue rounded tile with glowing golden sun crest & cloud
    private static void drawBrand(Graphics2D g2, int x, int y, int s) {
        // Rounded background badge
        g2.setColor(UITheme.PRIMARY_BLUE);
        g2.fillRoundRect(x, y, s, s, s / 3, s / 3);

        // Sun disc peaking in top-right
        g2.setColor(new Color(0xFB, 0xBF, 0x24)); // Amber sun
        int sunR = s / 5;
        g2.fillOval(x + s * 5 / 9, y + s / 6, sunR * 2, sunR * 2);

        // White cloud in foreground
        g2.setColor(Color.WHITE);
        int cy = y + s / 2;
        g2.fillOval(x + s / 6, cy, s / 3, s / 3);
        g2.fillOval(x + s / 3, cy - s / 8, s * 4 / 10, s * 4 / 10);
        g2.fillOval(x + s / 2, cy + s / 16, s / 3, s / 3);
        g2.fillRect(x + s / 4, cy + s / 7, s / 2, s / 5);
    }

    // 2. WEATHER NAV ICON: Crisp outlined weather cloud with subtle sun rays
    private static void drawWeather(Graphics2D g2, int x, int y, int s, Color col) {
        g2.setColor(col);
        float strokeW = Math.max(1.6f, s / 10f);
        g2.setStroke(new BasicStroke(strokeW, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        // Sun arc peaking top-right
        g2.drawArc(x + s / 2, y + s / 8, s / 3, s / 3, 20, 160);

        // Outlined cloud
        int left = x + s / 6;
        int bottom = y + s * 3 / 4;
        int right = x + s * 5 / 6;
        int width = right - left;

        // Bottom flat base
        g2.drawLine(left + s / 10, bottom, right - s / 10, bottom);
        // Left puff
        g2.drawArc(left, bottom - s / 3, s / 3, s / 3, 90, 180);
        // Top main puff
        g2.drawArc(left + s / 6, bottom - s / 2, s * 4 / 10, s * 4 / 10, 30, 150);
        // Right puff
        g2.drawArc(right - s / 3, bottom - s * 3 / 10, s * 3 / 10, s * 3 / 10, 270, 180);
    }

    // 3. ALERTS NAV ICON: Clean outlined notification bell with clapper
    private static void drawAlerts(Graphics2D g2, int x, int y, int s, Color col) {
        g2.setColor(col);
        float strokeW = Math.max(1.6f, s / 10f);
        g2.setStroke(new BasicStroke(strokeW, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        int cx = x + s / 2;
        // Top loop
        g2.drawOval(cx - s / 12, y + s / 8, s / 6, s / 6);

        // Bell body
        int topY = y + s / 4;
        int rimY = y + s * 2 / 3;
        int bellLeft = cx - s / 3;
        int bellRight = cx + s / 3;

        // Curved sides
        g2.drawLine(cx - s / 6, topY, bellLeft, rimY);
        g2.drawLine(cx + s / 6, topY, bellRight, rimY);
        g2.drawLine(cx - s / 6, topY, cx + s / 6, topY);
        // Rim bottom
        g2.drawLine(bellLeft, rimY, bellRight, rimY);

        // Clapper
        g2.fillOval(cx - s / 12, rimY + 1, s / 6, s / 6);
    }

    // 4. PATTERNS NAV ICON: 3 connected nodes forming a clean structural pattern graph
    private static void drawPatterns(Graphics2D g2, int x, int y, int s, Color col) {
        g2.setColor(col);
        float strokeW = Math.max(1.5f, s / 12f);
        g2.setStroke(new BasicStroke(strokeW, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        int r = Math.max(2, s / 7);
        // Top node
        int x1 = x + s / 2;
        int y1 = y + s / 4;
        // Bottom left node
        int x2 = x + s / 4;
        int y2 = y + s * 3 / 4;
        // Bottom right node
        int x3 = x + s * 3 / 4;
        int y3 = y + s * 3 / 4;

        // Connecting lines
        g2.drawLine(x1, y1, x2, y2);
        g2.drawLine(x1, y1, x3, y3);
        g2.drawLine(x2, y2, x3, y3);

        // Nodes (solid circles)
        g2.fillOval(x1 - r, y1 - r, r * 2, r * 2);
        g2.fillOval(x2 - r, y2 - r, r * 2, r * 2);
        g2.fillOval(x3 - r, y3 - r, r * 2, r * 2);
    }

    // 5. ACTIVITY NAV ICON: Clean activity / timeline pulse waveform
    private static void drawActivity(Graphics2D g2, int x, int y, int s, Color col) {
        g2.setColor(col);
        float strokeW = Math.max(1.6f, s / 10f);
        g2.setStroke(new BasicStroke(strokeW, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        int midY = y + s / 2;
        int x0 = x + s / 8;
        int x1 = x + s / 3;
        int x2 = x + s * 5 / 12;
        int x3 = x + s * 7 / 12;
        int x4 = x + s * 2 / 3;
        int x5 = x + s * 7 / 8;

        int peakY = y + s / 5;
        int troughY = y + s * 4 / 5;

        g2.drawLine(x0, midY, x1, midY);
        g2.drawLine(x1, midY, x2, peakY);
        g2.drawLine(x2, peakY, x3, troughY);
        g2.drawLine(x3, troughY, x4, peakY + (midY - peakY) / 2);
        g2.drawLine(x4, peakY + (midY - peakY) / 2, x4 + s / 14, midY);
        g2.drawLine(x4 + s / 14, midY, x5, midY);
    }

    // 6. ABOUT NAV ICON: Clean circular info icon with centered 'i'
    private static void drawAbout(Graphics2D g2, int x, int y, int s, Color col) {
        g2.setColor(col);
        float strokeW = Math.max(1.6f, s / 10f);
        g2.setStroke(new BasicStroke(strokeW, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        // Circle
        int inset = s / 8;
        int d = s - inset * 2;
        g2.drawOval(x + inset, y + inset, d, d);

        int cx = x + s / 2;
        // Dot of 'i'
        int dotR = Math.max(1, s / 14);
        g2.fillOval(cx - dotR, y + s / 3 - dotR, dotR * 2, dotR * 2);

        // Stem of 'i'
        g2.drawLine(cx, y + s * 9 / 20, cx, y + s * 7 / 10);
    }
}
