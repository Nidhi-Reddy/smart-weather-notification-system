import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * DesignPatternsPanel unifies the educational studios for the three GoF patterns:
 * 1. Factory Method (Creational)
 * 2. Adapter (Structural)
 * 3. Observer (Behavioral)
 *
 * It provides a sleek top tab switcher between the three pattern studios.
 */
public class DesignPatternsPanel extends JPanel {

    private static final String TAB_FACTORY = "Factory";
    private static final String TAB_ADAPTER = "Adapter";
    private static final String TAB_OBSERVER = "Observer";

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cards = new JPanel(cardLayout);
    private final List<JButton> tabButtons = new ArrayList<>();

    public DesignPatternsPanel() {
        setLayout(new BorderLayout());
        setBackground(UITheme.BG_WINDOW);

        // Header Tab Switcher Bar
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(Color.WHITE);
        topBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.CARD_BORDER));

        JPanel tabRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 12));
        tabRow.setOpaque(false);

        JLabel label = new JLabel("GoF Pattern Studios:");
        label.setFont(UITheme.FONT_BODY_BOLD);
        label.setForeground(UITheme.TEXT_MUTED);
        tabRow.add(label);

        JButton factoryBtn = createTabButton("1. Factory Method (Creational)", TAB_FACTORY);
        JButton adapterBtn = createTabButton("2. Adapter (Structural)", TAB_ADAPTER);
        JButton observerBtn = createTabButton("3. Observer (Behavioral)", TAB_OBSERVER);

        tabRow.add(factoryBtn);
        tabRow.add(adapterBtn);
        tabRow.add(observerBtn);
        topBar.add(tabRow, BorderLayout.WEST);

        // Content Pages
        cards.setOpaque(false);
        cards.add(new FactoryMethodPanel(), TAB_FACTORY);
        cards.add(new AdapterPatternPanel(), TAB_ADAPTER);
        cards.add(new ObserverPatternPanel(), TAB_OBSERVER);

        add(topBar, BorderLayout.NORTH);
        add(cards, BorderLayout.CENTER);

        // Default to Factory
        switchTab(TAB_FACTORY, factoryBtn);
    }

    private JButton createTabButton(String title, String key) {
        JButton btn = new JButton(title) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);

                boolean isActive = getBackground().equals(UITheme.PRIMARY_BLUE_LIGHT);
                g2.setColor(isActive ? UITheme.PRIMARY_BLUE : UITheme.CARD_BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);

                g2.setFont(getFont());
                g2.setColor(getForeground());
                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                g2.drawString(getText(), x, y);

                g2.dispose();
            }
        };
        btn.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        btn.setFont(UITheme.FONT_BODY_BOLD);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(215, 34));
        btn.addActionListener(e -> switchTab(key, btn));
        tabButtons.add(btn);
        return btn;
    }

    private void switchTab(String key, JButton activeBtn) {
        cardLayout.show(cards, key);
        for (JButton b : tabButtons) {
            if (b == activeBtn) {
                b.setBackground(UITheme.PRIMARY_BLUE_LIGHT);
                b.setForeground(UITheme.PRIMARY_BLUE);
            } else {
                b.setBackground(Color.WHITE);
                b.setForeground(UITheme.TEXT_MAIN);
            }
            b.repaint();
        }
    }
}
