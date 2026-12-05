import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.plaf.basic.BasicButtonUI;

/**
 * MainFrame is the main application window hosting the modern navigation sidebar
 * and CardLayout multi-view system.
 */
public class MainFrame extends JFrame {

    public static final String PAGE_WEATHER = "WEATHER";
    public static final String PAGE_ALERTS = "ALERTS";
    public static final String PAGE_PATTERNS = "PATTERNS";
    public static final String PAGE_ACTIVITY = "ACTIVITY";
    public static final String PAGE_ABOUT = "ABOUT";

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentCards = new JPanel(cardLayout);
    private final List<JButton> navButtons = new ArrayList<>();

    private WeatherDashboardPanel dashboardPanel;
    private AlertsPanel alertsPanel;
    private ActivityFeedPanel activityPanel;
    private DesignPatternsPanel patternsPanel;
    private AboutPanel aboutPanel;

    public MainFrame() {
        setTitle("Smart Weather Notification System - GoF Architecture");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 760);
        setMinimumSize(new Dimension(960, 660));
        setLocationRelativeTo(null);

        initUI();
    }

    private void initUI() {
        contentCards.setBackground(UITheme.BG_WINDOW);

        // Instantiate pages
        dashboardPanel = new WeatherDashboardPanel();
        alertsPanel = new AlertsPanel(() -> dashboardPanel.triggerOfflineSimulation());
        activityPanel = new ActivityFeedPanel();
        patternsPanel = new DesignPatternsPanel();
        aboutPanel = new AboutPanel();

        // Wire Observer Pattern connections
        dashboardPanel.registerObserver(alertsPanel);
        dashboardPanel.registerObserver(activityPanel);
        dashboardPanel.setTechnicalTraceConsumer(activityPanel::logTechnicalTrace);

        // Add to cards
        contentCards.add(dashboardPanel, PAGE_WEATHER);
        contentCards.add(alertsPanel, PAGE_ALERTS);
        contentCards.add(patternsPanel, PAGE_PATTERNS);
        contentCards.add(activityPanel, PAGE_ACTIVITY);
        contentCards.add(aboutPanel, PAGE_ABOUT);

        setLayout(new BorderLayout());
        add(buildSidebar(), BorderLayout.WEST);
        add(contentCards, BorderLayout.CENTER);

        // Default to Weather Dashboard
        if (!navButtons.isEmpty()) {
            switchPage(PAGE_WEATHER, navButtons.get(0));
        }
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(UITheme.BG_SIDEBAR);
        sidebar.setPreferredSize(new Dimension(250, 0));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, UITheme.CARD_BORDER));

        // 1. App Header & Branding (Vector Brand Logo)
        JPanel brandPanel = new JPanel(new BorderLayout(12, 0));
        brandPanel.setOpaque(false);
        brandPanel.setBorder(BorderFactory.createEmptyBorder(22, 18, 20, 18));

        JLabel brandLogo = new JLabel(AppVectorIcons.createNavIcon(AppVectorIcons.IconType.BRAND, 32));

        JPanel brandTextPanel = new JPanel(new GridLayout(2, 1, 0, 2));
        brandTextPanel.setOpaque(false);

        JLabel brandTitle = new JLabel("SMART WEATHER");
        brandTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        brandTitle.setForeground(UITheme.TEXT_MAIN);

        JLabel brandSub = new JLabel("Live weather monitoring");
        brandSub.setFont(UITheme.FONT_SMALL);
        brandSub.setForeground(UITheme.TEXT_MUTED);

        brandTextPanel.add(brandTitle);
        brandTextPanel.add(brandSub);

        brandPanel.add(brandLogo, BorderLayout.WEST);
        brandPanel.add(brandTextPanel, BorderLayout.CENTER);

        sidebar.add(brandPanel, BorderLayout.NORTH);

        // 2. Navigation Items with pure Java2D vector icons
        JPanel menuPanel = new JPanel();
        menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));
        menuPanel.setOpaque(false);
        menuPanel.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        JButton weatherBtn = createNavButton("Weather", PAGE_WEATHER, AppVectorIcons.createNavIcon(AppVectorIcons.IconType.WEATHER, 18));
        JButton alertsBtn = createNavButton("Alerts", PAGE_ALERTS, AppVectorIcons.createNavIcon(AppVectorIcons.IconType.ALERTS, 18));
        JButton patternsBtn = createNavButton("Design Patterns", PAGE_PATTERNS, AppVectorIcons.createNavIcon(AppVectorIcons.IconType.PATTERNS, 18));
        JButton activityBtn = createNavButton("Activity", PAGE_ACTIVITY, AppVectorIcons.createNavIcon(AppVectorIcons.IconType.ACTIVITY, 18));
        JButton aboutBtn = createNavButton("About", PAGE_ABOUT, AppVectorIcons.createNavIcon(AppVectorIcons.IconType.ABOUT, 18));

        menuPanel.add(weatherBtn);
        menuPanel.add(Box.createVerticalStrut(4));
        menuPanel.add(alertsBtn);
        menuPanel.add(Box.createVerticalStrut(4));
        menuPanel.add(patternsBtn);
        menuPanel.add(Box.createVerticalStrut(4));
        menuPanel.add(activityBtn);
        menuPanel.add(Box.createVerticalStrut(4));
        menuPanel.add(aboutBtn);

        sidebar.add(menuPanel, BorderLayout.CENTER);

        // 3. Footer
        JPanel footer = new JPanel();
        footer.setLayout(new BoxLayout(footer, BoxLayout.Y_AXIS));
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createEmptyBorder(16, 20, 20, 20));

        JLabel statusPill = new JLabel("System Ready");
        statusPill.setFont(UITheme.FONT_SMALL_BOLD);
        statusPill.setForeground(UITheme.ACCENT_GREEN);

        JLabel techNote = new JLabel("v2.0 | GoF Architecture");
        techNote.setFont(UITheme.FONT_SMALL);
        techNote.setForeground(UITheme.TEXT_FAINT);

        footer.add(statusPill);
        footer.add(Box.createVerticalStrut(4));
        footer.add(techNote);

        sidebar.add(footer, BorderLayout.SOUTH);

        return sidebar;
    }

    private JButton createNavButton(String title, String pageKey, Icon icon) {
        JButton btn = new JButton(title) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

                boolean isActive = getBackground().equals(UITheme.PRIMARY_BLUE_LIGHT);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);

                if (isActive) {
                    g2.setColor(UITheme.PRIMARY_BLUE);
                    g2.fillRoundRect(0, 4, 4, getHeight() - 8, 3, 3);
                }

                // Paint vector icon
                int textStartX = 18;
                if (icon != null) {
                    int iconY = (getHeight() - icon.getIconHeight()) / 2;
                    icon.paintIcon(this, g2, 16, iconY);
                    textStartX = 16 + icon.getIconWidth() + 12;
                }

                g2.setFont(getFont());
                g2.setColor(getForeground());
                FontMetrics fm = g2.getFontMetrics();
                int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                g2.drawString(getText(), textStartX, y);

                g2.dispose();
            }
        };

        btn.setUI(new BasicButtonUI());
        btn.setFont(UITheme.FONT_BODY_BOLD);
        btn.setForeground(UITheme.TEXT_MAIN);
        btn.setBackground(Color.WHITE);
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(226, 42));
        btn.setPreferredSize(new Dimension(226, 42));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (!btn.getBackground().equals(UITheme.PRIMARY_BLUE_LIGHT)) {
                    btn.setBackground(new Color(0xF1, 0xF5, 0xF9));
                    btn.repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (!btn.getBackground().equals(UITheme.PRIMARY_BLUE_LIGHT)) {
                    btn.setBackground(Color.WHITE);
                    btn.repaint();
                }
            }
        });

        btn.addActionListener(e -> switchPage(pageKey, btn));
        navButtons.add(btn);
        return btn;
    }

    private void switchPage(String pageKey, JButton activeBtn) {
        cardLayout.show(contentCards, pageKey);
        for (JButton b : navButtons) {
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

    public void navigateTo(String pageKey) {
        for (int i = 0; i < navButtons.size(); i++) {
            JButton b = navButtons.get(i);
            String target = null;
            if (i == 0) target = PAGE_WEATHER;
            else if (i == 1) target = PAGE_ALERTS;
            else if (i == 2) target = PAGE_PATTERNS;
            else if (i == 3) target = PAGE_ACTIVITY;
            else if (i == 4) target = PAGE_ABOUT;

            if (pageKey.equals(target)) {
                switchPage(pageKey, b);
                break;
            }
        }
    }

    public WeatherDashboardPanel getDashboardPanel() {
        return dashboardPanel;
    }

    public static void showWindow() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}