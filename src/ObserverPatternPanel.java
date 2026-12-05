import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

/**
 * ObserverPatternPanel is an educational and interactive studio for the
 * Observer Pattern (GoF Behavioral Pattern) styled with a light-first theme.
 */
public class ObserverPatternPanel extends JPanel {

    private JComboBox<String> eventTypeBox;
    private JTextArea dispatcherLog;
    private JPanel sandbox;

    public ObserverPatternPanel() {
        setLayout(new BorderLayout(14, 14));
        setBackground(UITheme.BG_WINDOW);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildContent(), BorderLayout.CENTER);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout(8, 8));
        header.setOpaque(false);

        JLabel title = new JLabel("OBSERVER PATTERN - BEHAVIORAL");
        title.setFont(UITheme.FONT_TITLE_LARGE);
        title.setForeground(UITheme.TEXT_MAIN);

        JLabel subtitle = new JLabel("Defines a one-to-many publish-subscribe dependency so that when weather updates or alerts occur, all registered observers react independently.");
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

        // 1. Conceptual Cards Grid (2x2)
        JPanel grid = new JPanel(new GridLayout(2, 2, 14, 14));
        grid.setOpaque(false);

        grid.add(createCard("1. Definition & Purpose",
                "- GoF Category: Behavioral Pattern.\n" +
                "- Intent: Defines a one-to-many dependency between objects so that when one changes state, all dependents are notified.\n" +
                "- Core Question: \"Who should react when weather data/status/alerts are updated?\""));

        grid.add(createCard("2. Problem Solved",
                "- Without Observer: Data-fetching code would be tightly coupled to UI text areas, status bars, and alert banners.\n" +
                "- High Coupling: Modifying or adding a new notification mechanism would require editing data retrieval logic.\n" +
                "- Single Responsibility Principle: Data retrieval, normalization, logging, status display, and alert banners are isolated."));

        grid.add(createCard("3. Applied Architecture in this Project",
                "- Subject: WeatherSubject (implemented by WeatherDashboardPanel)\n" +
                "- Observer Contract: WeatherObserver (onWeatherUpdate, onError)\n" +
                "- Concrete Observers:\n" +
                "  1. LogObserver: Records execution trace\n" +
                "  2. StatusBarObserver: Updates status bar and connection badge\n" +
                "  3. NotificationObserver: Manages smart alert notifications"));

        grid.add(createCard("4. Viva Architecture Breakdown",
                "Step 1: Weather Data Retrieved & Adapted\n" +
                "Step 2: WeatherChangeDetector evaluates significant weather changes\n" +
                "Step 3: WeatherSubject.notifyObservers(data, provider, alert)\n" +
                "  * LogObserver records execution trace\n" +
                "  * StatusBarObserver updates metrics & badge\n" +
                "  * NotificationObserver triggers smart alert card"));

        container.add(grid);
        container.add(Box.createVerticalStrut(14));

        // 2. Interactive Live Observer Event Dispatcher
        container.add(buildDispatcherSandbox());

        JScrollPane scroll = new JScrollPane(container);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(14);
        return scroll;
    }

    private JPanel buildDispatcherSandbox() {
        sandbox = UITheme.createCardPanel();
        sandbox.setLayout(new BorderLayout(10, 10));

        JPanel top = new JPanel(new BorderLayout(10, 10));
        top.setOpaque(false);

        JLabel title = new JLabel("Live Observer Event Dispatcher Sandbox");
        title.setFont(UITheme.FONT_TITLE_MEDIUM);
        title.setForeground(UITheme.TEXT_MAIN);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        controls.setOpaque(false);

        JLabel selLabel = new JLabel("Simulated Event:");
        selLabel.setFont(UITheme.FONT_BODY_BOLD);
        selLabel.setForeground(UITheme.TEXT_MAIN);

        eventTypeBox = new JComboBox<>(new String[]{
                "Normal Update",
                "Condition Shift",
                "Temperature Spike",
                "System Notice"
        });
        eventTypeBox.setFont(UITheme.FONT_BODY);
        eventTypeBox.setPreferredSize(new Dimension(160, 36));
        eventTypeBox.setBackground(Color.WHITE);
        eventTypeBox.setForeground(UITheme.TEXT_MAIN);

        JButton fireBtn = UITheme.createPrimaryButton("Fire Notification Event");
        fireBtn.addActionListener(e -> runDispatcherTest());

        controls.add(selLabel);
        controls.add(eventTypeBox);
        controls.add(fireBtn);

        top.add(title, BorderLayout.WEST);
        top.add(controls, BorderLayout.EAST);

        dispatcherLog = new JTextArea(10, 40);
        dispatcherLog.setEditable(false);
        dispatcherLog.setFont(UITheme.FONT_BODY);
        dispatcherLog.setBackground(new Color(0xF8, 0xFA, 0xFC));
        dispatcherLog.setForeground(UITheme.TEXT_MAIN);
        dispatcherLog.setText(">> Ready to dispatch simulated events across 3 registered observers. Click 'Fire Notification Event'.\n\n");

        JScrollPane logScroll = new JScrollPane(dispatcherLog);
        logScroll.setPreferredSize(new Dimension(500, 200));
        logScroll.setBorder(BorderFactory.createLineBorder(UITheme.CARD_BORDER));

        sandbox.add(top, BorderLayout.NORTH);
        sandbox.add(logScroll, BorderLayout.CENTER);

        return sandbox;
    }

    private void runDispatcherTest() {
        int idx = eventTypeBox.getSelectedIndex();
        String time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));

        StringBuilder sb = new StringBuilder();
        sb.append(String.format("[%s] Event dispatched successfully%n%n", time));

        if (idx == 3) {
            String errorMsg = "Service timeout while connecting to provider.";
            sb.append("WeatherSubject\n");
            sb.append("    |\n");
            sb.append("    v\n");
            sb.append("LogObserver notified\n");
            sb.append("    |\n");
            sb.append("    v\n");
            sb.append("StatusBarObserver notified\n");
            sb.append("    |\n");
            sb.append("    v\n");
            sb.append("NotificationObserver notified\n\n");
            sb.append("3 observers notified (Error handling mode).\n");
        } else {
            WeatherData mockData;
            WeatherAlert alert = null;

            if (idx == 0) {
                mockData = new WeatherData("Chennai", "IN", 31.0, 33.0, 65, "Clear", 3.5, "OpenWeather", false);
            } else if (idx == 1) {
                mockData = new WeatherData("Chennai", "IN", 23.0, 21.0, 92, "Severe Thunderstorm", 14.2, "OpenWeather", false);
                alert = new WeatherAlert(
                        WeatherAlert.AlertType.CONDITION_CHANGE,
                        WeatherAlert.Severity.CRITICAL,
                        "Weather Condition Changed",
                        "Weather shifted from Sunny to Severe Thunderstorm in Chennai, IN",
                        "Sunny -> Severe Thunderstorm (Temp: 23.0 C | Wind: 14.2 m/s)"
                );
            } else {
                mockData = new WeatherData("Delhi", "IN", 40.5, 44.0, 30, "Sunny", 4.0, "WeatherAPI", false);
                alert = new WeatherAlert(
                        WeatherAlert.AlertType.TEMPERATURE_SPIKE,
                        WeatherAlert.Severity.WARNING,
                        "Significant Temperature Shift",
                        "Temperature has risen by +4.5 C in Delhi, IN",
                        "36.0 C -> 40.5 C (+4.5 C)"
                );
            }

            sb.append("WeatherSubject\n");
            sb.append("    |\n");
            sb.append("    v\n");
            sb.append(String.format("LogObserver notified (%s: %.1f C, %s)%n",
                    mockData.getCity(), mockData.getTemperature(), mockData.getCondition()));
            sb.append("    |\n");
            sb.append("    v\n");
            sb.append(String.format("StatusBarObserver notified (Status: Live | Location: %s)%n",
                    mockData.getCity()));
            sb.append("    |\n");
            sb.append("    v\n");
            if (alert != null) {
                sb.append(String.format("NotificationObserver notified ([ALERT] %s: %s)%n",
                        alert.getTitle(), alert.getMessage()));
            } else {
                sb.append("NotificationObserver notified (Conditions normal; alert banner cleared)\n");
            }
            sb.append("\n3 observers notified\n");
        }
        sb.append("--------------------------------------------------\n\n");
        dispatcherLog.append(sb.toString());
        dispatcherLog.setCaretPosition(dispatcherLog.getDocument().getLength());
        SwingUtilities.invokeLater(() -> sandbox.scrollRectToVisible(new java.awt.Rectangle(0, 0, sandbox.getWidth(), sandbox.getHeight())));
    }

    private JPanel createCard(String title, String content) {
        JPanel card = UITheme.createCardPanel();
        card.setLayout(new BorderLayout(6, 4));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.CARD_BORDER, 1, true),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(UITheme.FONT_BODY_BOLD);
        titleLabel.setForeground(UITheme.PRIMARY_BLUE);

        JTextArea area = new JTextArea(content);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(UITheme.FONT_SMALL);
        area.setForeground(UITheme.TEXT_MAIN);
        area.setOpaque(false);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(area, BorderLayout.CENTER);
        return card;
    }
}