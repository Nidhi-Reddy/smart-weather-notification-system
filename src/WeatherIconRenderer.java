import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import javax.swing.JComponent;

/**
 * WeatherIconRenderer draws crisp, professional vector weather icons using Java 2D.
 *
 * It visually communicates the condition immediately (Sunny, Partly Cloudy, Cloudy/Overcast,
 * Rain, Heavy Rain, Thunderstorm, Snow, Fog/Mist) with zero reliance on emojis or
 * missing operating system Unicode characters.
 */
public class WeatherIconRenderer extends JComponent {

    public enum ConditionCategory {
        SUNNY,
        PARTLY_CLOUDY,
        CLOUDY,
        RAIN,
        HEAVY_RAIN,
        THUNDERSTORM,
        SNOW,
        FOG
    }

    private String condition = "Clear";
    private ConditionCategory category = ConditionCategory.SUNNY;

    public WeatherIconRenderer(int size) {
        setPreferredSize(new Dimension(size, size));
        setMinimumSize(new Dimension(size, size));
        setOpaque(false);
    }

    public void setCondition(String condition) {
        this.condition = (condition == null || condition.trim().isEmpty()) ? "Clear" : condition.trim();
        this.category = mapConditionToCategory(this.condition);
        repaint();
    }

    public ConditionCategory getCategory() {
        return category;
    }

    public static ConditionCategory mapConditionToCategory(String condition) {
        if (condition == null) return ConditionCategory.SUNNY;
        String c = condition.toLowerCase().trim();

        if (c.contains("thunder") || c.contains("storm") || c.contains("lightning") || c.contains("squall") || c.contains("tornado")) {
            return ConditionCategory.THUNDERSTORM;
        }
        if (c.contains("heavy rain") || c.contains("torrential") || c.contains("extreme rain") || c.contains("heavy intensity")) {
            return ConditionCategory.HEAVY_RAIN;
        }
        if (c.contains("rain") || c.contains("drizzle") || c.contains("shower")) {
            return ConditionCategory.RAIN;
        }
        if (c.contains("snow") || c.contains("sleet") || c.contains("blizzard") || c.contains("ice") || c.contains("flurr")) {
            return ConditionCategory.SNOW;
        }
        if (c.contains("fog") || c.contains("mist") || c.contains("haze") || c.contains("smoke") || c.contains("dust") || c.contains("sand")) {
            return ConditionCategory.FOG;
        }
        if (c.contains("partly") || c.contains("scattered clouds") || c.contains("few clouds") || c.contains("broken clouds")) {
            return ConditionCategory.PARTLY_CLOUDY;
        }
        if (c.contains("overcast") || c.contains("cloud")) {
            return ConditionCategory.CLOUDY;
        }
        if (c.contains("sun") || c.contains("clear")) {
            return ConditionCategory.SUNNY;
        }

        return ConditionCategory.CLOUDY;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

        int w = getWidth();
        int h = getHeight();
        int size = Math.min(w, h);
        int ox = (w - size) / 2;
        int oy = (h - size) / 2;

        switch (category) {
            case SUNNY:
                drawSunny(g2, ox, oy, size);
                break;
            case PARTLY_CLOUDY:
                drawPartlyCloudy(g2, ox, oy, size);
                break;
            case CLOUDY:
                drawOvercastClouds(g2, ox, oy, size);
                break;
            case RAIN:
                drawRain(g2, ox, oy, size);
                break;
            case HEAVY_RAIN:
                drawHeavyRain(g2, ox, oy, size);
                break;
            case THUNDERSTORM:
                drawThunderstorm(g2, ox, oy, size);
                break;
            case SNOW:
                drawSnow(g2, ox, oy, size);
                break;
            case FOG:
                drawFog(g2, ox, oy, size);
                break;
        }

        g2.dispose();
    }

    // ==========================================
    // 1. CLEAR / SUNNY
    // Proper warm golden sun disc with 8 radiating rays
    // ==========================================
    private void drawSunny(Graphics2D g2, int x, int y, int s) {
        int cx = x + s / 2;
        int cy = y + s / 2;
        int r = (int) (s * 0.22);

        // Radiating rays
        g2.setColor(new Color(0xF5, 0x9E, 0x0B)); // Amber 500
        float strokeW = Math.max(2.5f, s / 20f);
        g2.setStroke(new BasicStroke(strokeW, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        int rayInner = (int) (r * 1.35);
        int rayOuter = (int) (r * 1.85);

        for (int i = 0; i < 8; i++) {
            double angle = i * Math.PI / 4.0;
            int x1 = cx + (int) (Math.cos(angle) * rayInner);
            int y1 = cy + (int) (Math.sin(angle) * rayInner);
            int x2 = cx + (int) (Math.cos(angle) * rayOuter);
            int y2 = cy + (int) (Math.sin(angle) * rayOuter);
            g2.drawLine(x1, y1, x2, y2);
        }

        // Sun disc body
        g2.setColor(new Color(0xFB, 0xBF, 0x24)); // Amber 400
        g2.fillOval(cx - r, cy - r, r * 2, r * 2);

        // Core warm glow
        g2.setColor(new Color(0xF5, 0x9E, 0x0B));
        g2.setStroke(new BasicStroke(Math.max(1.5f, s / 35f)));
        g2.drawOval(cx - r, cy - r, r * 2, r * 2);
    }

    // ==========================================
    // 2. PARTLY CLOUDY
    // Sun disc + visible rays peaking behind crisp cumulus cloud
    // ==========================================
    private void drawPartlyCloudy(Graphics2D g2, int x, int y, int s) {
        // Sun in upper-right
        int sunCx = x + (int) (s * 0.65);
        int sunCy = y + (int) (s * 0.35);
        int sunR = (int) (s * 0.16);

        // Sun rays (top & right rays)
        g2.setColor(new Color(0xF5, 0x9E, 0x0B));
        g2.setStroke(new BasicStroke(Math.max(2f, s / 24f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        double[] visibleAngles = {-Math.PI / 2, -Math.PI / 4, 0, -3 * Math.PI / 4};
        int rayInner = (int) (sunR * 1.3);
        int rayOuter = (int) (sunR * 1.8);
        for (double a : visibleAngles) {
            int x1 = sunCx + (int) (Math.cos(a) * rayInner);
            int y1 = sunCy + (int) (Math.sin(a) * rayInner);
            int x2 = sunCx + (int) (Math.cos(a) * rayOuter);
            int y2 = sunCy + (int) (Math.sin(a) * rayOuter);
            g2.drawLine(x1, y1, x2, y2);
        }

        // Sun disc
        g2.setColor(new Color(0xFB, 0xBF, 0x24));
        g2.fillOval(sunCx - sunR, sunCy - sunR, sunR * 2, sunR * 2);

        // Foreground puffy cloud
        drawCloudShape(g2, x + (int) (s * 0.08), y + (int) (s * 0.28), (int) (s * 0.8),
                new Color(0xF1, 0xF5, 0xF9), new Color(0x94, 0xA3, 0xB8), true);
    }

    // ==========================================
    // 3. CLOUDY / OVERCAST
    // Layered, recognizable cloud silhouette with rounded lobes and soft depth
    // ==========================================
    private void drawOvercastClouds(Graphics2D g2, int x, int y, int s) {
        // Back cloud (cooler slate tone, offset up and right)
        drawCloudShape(g2, x + (int) (s * 0.22), y + (int) (s * 0.18), (int) (s * 0.72),
                new Color(0x94, 0xA3, 0xB8), new Color(0x64, 0x74, 0x8B), false);

        // Front cloud (crisp light cumulus with distinct rounded cloud lobes)
        drawCloudShape(g2, x + (int) (s * 0.06), y + (int) (s * 0.32), (int) (s * 0.82),
                new Color(0xE2, 0xE8, 0xF0), new Color(0x47, 0x55, 0x69), true);
    }

    // ==========================================
    // 4. RAIN
    // Cloud + distinct falling raindrops
    // ==========================================
    private void drawRain(Graphics2D g2, int x, int y, int s) {
        // Cloud at top
        drawCloudShape(g2, x + (int) (s * 0.1), y + (int) (s * 0.12), (int) (s * 0.8),
                new Color(0xCB, 0xD5, 0xE1), new Color(0x64, 0x74, 0x8B), true);

        // Falling raindrops
        g2.setColor(new Color(0x02, 0x84, 0xC7)); // Sky blue 600
        g2.setStroke(new BasicStroke(Math.max(2.5f, s / 22f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        int baseY = y + (int) (s * 0.68);
        int dropLen = (int) (s * 0.18);
        int dx = (int) (dropLen * 0.35); // slight angle

        int[] dropX = {
                x + (int) (s * 0.28),
                x + (int) (s * 0.44),
                x + (int) (s * 0.60),
                x + (int) (s * 0.74)
        };

        for (int rx : dropX) {
            g2.drawLine(rx, baseY, rx - dx, baseY + dropLen);
        }
    }

    // ==========================================
    // 5. HEAVY RAIN
    // Darker storm cloud + denser angled rainfall streaks
    // ==========================================
    private void drawHeavyRain(Graphics2D g2, int x, int y, int s) {
        // Darker storm cloud
        drawCloudShape(g2, x + (int) (s * 0.1), y + (int) (s * 0.12), (int) (s * 0.8),
                new Color(0x64, 0x74, 0x8B), new Color(0x33, 0x41, 0x55), true);

        // Intense rainfall streaks in two staggered rows
        g2.setColor(new Color(0x02, 0x84, 0xC7));
        g2.setStroke(new BasicStroke(Math.max(2.5f, s / 22f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        int dropLen = (int) (s * 0.16);
        int dx = (int) (dropLen * 0.4);

        int[] row1X = { x + (int) (s * 0.24), x + (int) (s * 0.42), x + (int) (s * 0.60), x + (int) (s * 0.76) };
        int row1Y = y + (int) (s * 0.64);
        for (int rx : row1X) {
            g2.drawLine(rx, row1Y, rx - dx, row1Y + dropLen);
        }

        int[] row2X = { x + (int) (s * 0.33), x + (int) (s * 0.51), x + (int) (s * 0.68) };
        int row2Y = y + (int) (s * 0.76);
        for (int rx : row2X) {
            g2.drawLine(rx, row2Y, rx - dx, row2Y + dropLen);
        }
    }

    // ==========================================
    // 6. THUNDERSTORM
    // Storm cloud + bold sharp zigzag lightning bolt
    // ==========================================
    private void drawThunderstorm(Graphics2D g2, int x, int y, int s) {
        // Dark thundercloud
        drawCloudShape(g2, x + (int) (s * 0.1), y + (int) (s * 0.1), (int) (s * 0.8),
                new Color(0x47, 0x55, 0x69), new Color(0x1E, 0x29, 0x3B), true);

        // Sharp golden lightning bolt
        int lcx = x + (int) (s * 0.5);
        int lcy = y + (int) (s * 0.54);

        Path2D bolt = new Path2D.Double();
        bolt.moveTo(lcx + s * 0.02, lcy);
        bolt.lineTo(lcx - s * 0.10, lcy + s * 0.20);
        bolt.lineTo(lcx - s * 0.01, lcy + s * 0.20);
        bolt.lineTo(lcx - s * 0.08, lcy + s * 0.38); // bottom tip
        bolt.lineTo(lcx + s * 0.12, lcy + s * 0.14);
        bolt.lineTo(lcx + s * 0.02, lcy + s * 0.14);
        bolt.closePath();

        // Bolt glow & stroke
        g2.setColor(new Color(0xF5, 0x9E, 0x0B)); // Amber 500
        g2.fill(bolt);
        g2.setColor(new Color(0xD9, 0x77, 0x06)); // Amber 600 outline
        g2.setStroke(new BasicStroke(Math.max(1.5f, s / 35f)));
        g2.draw(bolt);
    }

    // ==========================================
    // 7. SNOW
    // Cloud + distinct 6-pointed snowflakes
    // ==========================================
    private void drawSnow(Graphics2D g2, int x, int y, int s) {
        // Cloud at top
        drawCloudShape(g2, x + (int) (s * 0.1), y + (int) (s * 0.12), (int) (s * 0.8),
                new Color(0xCB, 0xD5, 0xE1), new Color(0x94, 0xA3, 0xB8), true);

        // Snowflakes below
        int[][] centers = {
                { x + (int) (s * 0.28), y + (int) (s * 0.74) },
                { x + (int) (s * 0.50), y + (int) (s * 0.80) },
                { x + (int) (s * 0.72), y + (int) (s * 0.74) }
        };

        int flakeR = (int) (s * 0.09);
        g2.setColor(new Color(0x38, 0xBD, 0xF8)); // Ice Blue
        g2.setStroke(new BasicStroke(Math.max(1.8f, s / 30f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        for (int[] pt : centers) {
            int cx = pt[0];
            int cy = pt[1];
            for (int i = 0; i < 3; i++) {
                double angle = i * Math.PI / 3.0;
                int dx = (int) (Math.cos(angle) * flakeR);
                int dy = (int) (Math.sin(angle) * flakeR);
                g2.drawLine(cx - dx, cy - dy, cx + dx, cy + dy);
            }
            g2.fillOval(cx - 2, cy - 2, 4, 4);
        }
    }

    // ==========================================
    // 8. FOG / MIST
    // Clean layered rounded horizontal fog bars
    // ==========================================
    private void drawFog(Graphics2D g2, int x, int y, int s) {
        g2.setColor(new Color(0x94, 0xA3, 0xB8)); // Slate 400
        float strokeW = Math.max(3.5f, s / 14f);
        g2.setStroke(new BasicStroke(strokeW, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        int cx = x + s / 2;
        int cy = y + s / 2;
        int step = (int) (s * 0.14);

        int[][] bars = {
                { cx - (int)(s * 0.25), cx + (int)(s * 0.25), cy - step * 2 },
                { cx - (int)(s * 0.38), cx + (int)(s * 0.34), cy - step },
                { cx - (int)(s * 0.32), cx + (int)(s * 0.38), cy },
                { cx - (int)(s * 0.36), cx + (int)(s * 0.28), cy + step },
                { cx - (int)(s * 0.22), cx + (int)(s * 0.22), cy + step * 2 }
        };

        for (int[] b : bars) {
            g2.drawLine(b[0], b[2], b[1], b[2]);
        }
    }

    /**
     * Helper to render a recognizable puffy cumulus cloud with distinct rounded domes and flat base.
     */
    private void drawCloudShape(Graphics2D g2, int cx, int cy, int cw, Color fillColor, Color outlineColor, boolean drawOutline) {
        int leftPuffX = cx + (int) (cw * 0.12);
        int leftPuffY = cy + (int) (cw * 0.20);
        int leftPuffD = (int) (cw * 0.36);

        int centerPuffX = cx + (int) (cw * 0.30);
        int centerPuffY = cy + (int) (cw * 0.04);
        int centerPuffD = (int) (cw * 0.48);

        int rightPuffX = cx + (int) (cw * 0.58);
        int rightPuffY = cy + (int) (cw * 0.22);
        int rightPuffD = (int) (cw * 0.34);

        int baseLeft = cx + (int) (cw * 0.16);
        int baseTop = cy + (int) (cw * 0.34);
        int baseW = (int) (cw * 0.68);
        int baseH = (int) (cw * 0.22);
        int arc = (int) (cw * 0.18);

        // Fill body
        g2.setColor(fillColor);
        g2.fillOval(leftPuffX, leftPuffY, leftPuffD, leftPuffD);
        g2.fillOval(centerPuffX, centerPuffY, centerPuffD, centerPuffD);
        g2.fillOval(rightPuffX, rightPuffY, rightPuffD, rightPuffD);
        g2.fillRoundRect(baseLeft, baseTop, baseW, baseH, arc, arc);

        if (drawOutline) {
            g2.setColor(outlineColor);
            g2.setStroke(new BasicStroke(Math.max(1.8f, cw / 30f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            // Subtle contour arcs defining cloud lobes
            g2.drawArc(leftPuffX, leftPuffY, leftPuffD, leftPuffD, 90, 180);
            g2.drawArc(centerPuffX, centerPuffY, centerPuffD, centerPuffD, 20, 160);
            g2.drawArc(rightPuffX, rightPuffY, rightPuffD, rightPuffD, 270, 180);
            g2.drawLine(baseLeft + arc / 2, baseTop + baseH, baseLeft + baseW - arc / 2, baseTop + baseH);
        }
    }
}
