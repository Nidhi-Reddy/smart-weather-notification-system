import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

/**
 * AboutPanel provides comprehensive academic documentation, pattern comparisons,
 * technical architecture specs, and viva evaluation cheatsheets in a light-first theme.
 */
public class AboutPanel extends JPanel {

    public AboutPanel() {
        setLayout(new BorderLayout(14, 14));
        setBackground(UITheme.BG_WINDOW);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildContent(), BorderLayout.CENTER);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout(8, 8));
        header.setOpaque(false);

        JLabel title = new JLabel("ABOUT - SMART WEATHER NOTIFICATION SYSTEM");
        title.setFont(UITheme.FONT_TITLE_LARGE);
        title.setForeground(UITheme.TEXT_MAIN);

        JLabel subtitle = new JLabel("Academic Prototype demonstrating Factory Method, Adapter, and Observer GoF Design Patterns.");
        subtitle.setFont(UITheme.FONT_BODY);
        subtitle.setForeground(UITheme.PRIMARY_BLUE);

        header.add(title, BorderLayout.NORTH);
        header.add(subtitle, BorderLayout.SOUTH);
        return header;
    }

    private JScrollPane buildContent() {
        JPanel container = new JPanel();
        container.setLayout(new BoxLayout(container, BoxLayout.Y_AXIS));
        container.setOpaque(false);

        // 1. Project Overview & Features Row
        JPanel infoGrid = new JPanel(new GridLayout(1, 2, 14, 14));
        infoGrid.setOpaque(false);

        infoGrid.add(createCard("Project Overview",
                "- Project Title: Smart Weather Notification System\n" +
                "- Objective: Practical implementation of three GoF Design Patterns in a desktop application.\n" +
                "- Technologies: Java Standard Library (Java 17+), Java Swing Desktop GUI, java.net.http.HttpClient, Zero-dependency JSON Parser.\n" +
                "- Developers: Noel Ninan Sheri, Srinidhi Reddy, Saharsh Ojha\n" +
                "- Course: Design Patterns & Object-Oriented Software Architecture"));

        infoGrid.add(createCard("Application Features",
                "- Live REST Services: Real-time weather from OpenWeather and WeatherAPI.\n" +
                "- Automatic Source Selection: Automatically detects and connects to configured live services.\n" +
                "- Offline Demo Mode: MockWeatherProvider with condition transition simulations.\n" +
                "- Smart Weather Alerts: Detects condition shifts, temperature jumps, high humidity, and winds.\n" +
                "- Zero Key Leakage: Credentials resolved invisibly from environment or local config without exposing keys in UI or logs."));

        container.add(infoGrid);
        container.add(Box.createVerticalStrut(14));

        // 2. Pattern Comparison Matrix Table
        container.add(buildComparisonTable());
        container.add(Box.createVerticalStrut(14));

        // 3. Design Pattern Implementation Guide
        container.add(createCard("Design Pattern Implementation Guide",
                "1. FACTORY METHOD (Creational):\n" +
                "   \"We use Factory Method to decouple the client dashboard from concrete weather providers. " +
                "When the user searches, WeatherProviderFactory.createProvider() instantiates the appropriate " +
                "provider (OpenWeather, WeatherAPI, or Mock). The client works strictly through the WeatherProvider product interface.\"\n\n" +
                "2. ADAPTER PATTERN (Structural):\n" +
                "   \"We use the Adapter pattern because external weather services return completely different JSON schemas and units. " +
                "OpenWeather uses 'main.temp' and 'weather[0].description', while WeatherAPI uses 'current.temp_c' and 'wind_kph'. " +
                "Adapters (OpenWeatherAdapter, WeatherAPIAdapter, MockWeatherAdapter) convert these heterogeneous payloads " +
                "into our normalized WeatherData domain model without pass-through shortcuts.\"\n\n" +
                "3. OBSERVER PATTERN (Behavioral):\n" +
                "   \"We use Observer to broadcast weather updates and smart alerts to multiple independent subscribers. " +
                "WeatherSubject maintains registered observers. When new data arrives, LogObserver records the update, " +
                "StatusBarObserver updates indicators, and NotificationObserver updates the in-app alert card without coupling data fetching to the UI.\""));

        JScrollPane scroll = new JScrollPane(container);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(14);
        return scroll;
    }

    private JPanel buildComparisonTable() {
        JPanel panel = UITheme.createCardPanel();
        panel.setLayout(new BorderLayout(8, 8));

        JLabel title = new JLabel("GoF Design Pattern Comparison Matrix");
        title.setFont(UITheme.FONT_TITLE_MEDIUM);
        title.setForeground(UITheme.TEXT_MAIN);

        String[] cols = {"Design Pattern", "GoF Category", "Primary Role in this System", "Core Question Answered"};
        Object[][] data = {
                {"Factory Method", "Creational", "Encapsulates concrete provider object creation", "\"What provider object should be created?\""},
                {"Adapter", "Structural", "Converts incompatible provider JSON into WeatherData", "\"How can different formats work together?\""},
                {"Observer", "Behavioral", "Notifies subscribers of weather updates & smart alerts", "\"Who should react when weather data changes?\""}
        };

        DefaultTableModel model = new DefaultTableModel(data, cols) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(model);
        table.setFont(UITheme.FONT_BODY);
        table.setRowHeight(28);
        table.setBackground(Color.WHITE);
        table.setForeground(UITheme.TEXT_MAIN);
        table.setGridColor(UITheme.CARD_BORDER);

        JTableHeader th = table.getTableHeader();
        th.setFont(UITheme.FONT_BODY_BOLD);
        th.setBackground(new Color(0xF1, 0xF5, 0xF9));
        th.setForeground(UITheme.TEXT_MAIN);
        th.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.CARD_BORDER));

        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(JLabel.CENTER);
        table.getColumnModel().getColumn(1).setCellRenderer(center);

        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setBorder(BorderFactory.createLineBorder(UITheme.CARD_BORDER));
        tableScroll.setPreferredSize(new Dimension(700, 115));

        panel.add(title, BorderLayout.NORTH);
        panel.add(tableScroll, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createCard(String title, String content) {
        JPanel card = UITheme.createCardPanel();
        card.setLayout(new BorderLayout(8, 8));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(UITheme.FONT_TITLE_MEDIUM);
        titleLabel.setForeground(UITheme.PRIMARY_BLUE);

        JTextArea area = new JTextArea(content);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(UITheme.FONT_BODY);
        area.setForeground(UITheme.TEXT_MAIN);
        area.setOpaque(false);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(area, BorderLayout.CENTER);
        return card;
    }
}