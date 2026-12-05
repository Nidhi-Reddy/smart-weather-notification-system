import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

/**
 * AlertsPanel provides a dedicated Weather Alerts & Monitoring Center.
 *
 * It displays active smart alerts, tracked historical deltas, alert threshold rules,
 * and allows simulating condition transitions during faculty evaluations.
 */
public class AlertsPanel extends JPanel implements WeatherObserver {

    private JLabel activeStatusTitle;
    private JLabel activeStatusDesc;
    private JLabel activeStatusDetails;
    private JPanel activeAlertCard;

    private final List<String> alertHistory = new ArrayList<>();
    private JTextArea historyArea;
    private String lastRecordedAlertKey = null;

    private final Runnable onSimulationTriggered;

    public AlertsPanel(Runnable onSimulationTriggered) {
        this.onSimulationTriggered = onSimulationTriggered;
        setLayout(new BorderLayout(14, 14));
        setBackground(UITheme.BG_WINDOW);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildContent(), BorderLayout.CENTER);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout(8, 8));
        header.setOpaque(false);

        JLabel title = new JLabel("WEATHER ALERTS & MONITORING");
        title.setFont(UITheme.FONT_TITLE_LARGE);
        title.setForeground(UITheme.TEXT_MAIN);

        JLabel subtitle = new JLabel("Smart weather alerts powered by the Observer Pattern. Alerts are generated only on significant changes.");
        subtitle.setFont(UITheme.FONT_BODY);
        subtitle.setForeground(UITheme.TEXT_MUTED);

        header.add(title, BorderLayout.NORTH);
        header.add(subtitle, BorderLayout.SOUTH);
        return header;
    }

    private JScrollPane buildContent() {
        JPanel container = new JPanel();
        container.setLayout(new BoxLayout(container, BoxLayout.Y_AXIS));
        container.setOpaque(false);

        // 1. Current Active Alert Banner Card
        container.add(buildActiveAlertCard());
        container.add(Box.createVerticalStrut(14));

        // 2. Alert Rules & Simulation Row
        JPanel middleRow = new JPanel(new GridLayout(1, 2, 14, 14));
        middleRow.setOpaque(false);
        middleRow.add(buildThresholdsCard());
        middleRow.add(buildSimulationCard());
        container.add(middleRow);
        container.add(Box.createVerticalStrut(14));

        // 3. Alerts History Feed
        container.add(buildHistoryCard());

        JScrollPane scroll = new JScrollPane(container);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(14);
        return scroll;
    }

    private JPanel buildActiveAlertCard() {
        activeAlertCard = UITheme.createCardPanel();
        activeAlertCard.setLayout(new BorderLayout(10, 10));

        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);

        activeStatusTitle = new JLabel("No active alerts");
        activeStatusTitle.setFont(UITheme.FONT_TITLE_MEDIUM);
        activeStatusTitle.setForeground(UITheme.ACCENT_GREEN);

        activeStatusDesc = new JLabel("Weather conditions are currently within normal thresholds.");
        activeStatusDesc.setFont(UITheme.FONT_BODY);
        activeStatusDesc.setForeground(UITheme.TEXT_MUTED);

        activeStatusDetails = new JLabel("No active weather advisories at this time.");
        activeStatusDetails.setFont(UITheme.FONT_SMALL);
        activeStatusDetails.setForeground(UITheme.TEXT_FAINT);

        textPanel.add(activeStatusTitle);
        textPanel.add(Box.createVerticalStrut(4));
        textPanel.add(activeStatusDesc);
        textPanel.add(Box.createVerticalStrut(2));
        textPanel.add(activeStatusDetails);

        activeAlertCard.add(textPanel, BorderLayout.CENTER);
        return activeAlertCard;
    }

    private JPanel buildThresholdsCard() {
        JPanel card = UITheme.createCardPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Smart Alert Thresholds");
        title.setFont(UITheme.FONT_TITLE_MEDIUM);
        title.setForeground(UITheme.TEXT_MAIN);

        card.add(title);
        card.add(Box.createVerticalStrut(8));

        String[] rules = {
                "- Condition Shift: Sudden transitions (e.g. Sunny -> Thunderstorm)",
                "- Temperature Delta: Rapid shift of +/-3.0 C between readings",
                "- Elevated Humidity: Relative air humidity exceeding 85%",
                "- Strong Wind Warning: Wind velocity exceeding 12.0 m/s (~43 km/h)",
                "- Temperature Extremes: Heatwave (>= 38 C) or freezing (<= 5 C)"
        };

        for (String rule : rules) {
            JLabel lbl = new JLabel("<html>" + rule + "</html>");
            lbl.setFont(UITheme.FONT_BODY);
            lbl.setForeground(UITheme.TEXT_MUTED);
            card.add(lbl);
            card.add(Box.createVerticalStrut(4));
        }

        return card;
    }

    private JPanel buildSimulationCard() {
        JPanel card = UITheme.createCardPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Demonstration & Viva Controls");
        title.setFont(UITheme.FONT_TITLE_MEDIUM);
        title.setForeground(UITheme.PRIMARY_BLUE);

        JLabel desc = new JLabel("Simulate sudden weather transitions offline to trigger smart alerts across the Observer pipeline:");
        desc.setFont(UITheme.FONT_BODY);
        desc.setForeground(UITheme.TEXT_MUTED);

        JButton simBtn = UITheme.createPrimaryButton("Trigger Offline Condition Shift");
        simBtn.addActionListener(e -> {
            if (onSimulationTriggered != null) {
                onSimulationTriggered.run();
            }
        });

        card.add(title);
        card.add(Box.createVerticalStrut(4));
        card.add(desc);
        card.add(Box.createVerticalStrut(12));
        card.add(simBtn);

        return card;
    }

    private JPanel buildHistoryCard() {
        JPanel card = UITheme.createCardPanel();
        card.setLayout(new BorderLayout(8, 8));

        JLabel title = new JLabel("Alerts & Notification History");
        title.setFont(UITheme.FONT_TITLE_MEDIUM);
        title.setForeground(UITheme.TEXT_MAIN);

        historyArea = new JTextArea(8, 40);
        historyArea.setEditable(false);
        historyArea.setFont(UITheme.FONT_BODY);
        historyArea.setBackground(new Color(0xF8, 0xFA, 0xFC));
        historyArea.setForeground(UITheme.TEXT_MAIN);
        historyArea.setText("No recent alerts recorded. System started with normal conditions.\n");

        JScrollPane scroll = new JScrollPane(historyArea);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.CARD_BORDER));

        card.add(title, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    @Override
    public void onWeatherUpdate(WeatherData weatherData, String providerName, WeatherAlert alert) {
        String time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));

        if (alert != null) {
            activeStatusTitle.setText("[ALERT] " + alert.getTitle());
            activeStatusTitle.setForeground(alert.getSeverity() == WeatherAlert.Severity.CRITICAL ? UITheme.ACCENT_RED : UITheme.ACCENT_AMBER);
            activeStatusDesc.setText(alert.getMessage());
            activeStatusDetails.setText(String.format("Location: %s | Details: %s | Time: %s",
                    weatherData.getFormattedLocation(), alert.getDetails(), alert.getTimestamp()));

            activeAlertCard.setBackground(alert.getSeverity() == WeatherAlert.Severity.CRITICAL ? UITheme.ACCENT_RED_BG : UITheme.ACCENT_AMBER_BG);
            activeAlertCard.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(alert.getSeverity() == WeatherAlert.Severity.CRITICAL ? UITheme.ACCENT_RED : UITheme.ACCENT_AMBER, 1, true),
                    BorderFactory.createEmptyBorder(14, 16, 14, 16)
            ));

            String alertKey = weatherData.getCity() + ":" + alert.getAlertType() + ":" + alert.getTitle();
            if (!alertKey.equals(lastRecordedAlertKey)) {
                lastRecordedAlertKey = alertKey;
                String entry = String.format("[%s] [ALERT] %s in %s: %s (%s)%n",
                        time, alert.getTitle(), weatherData.getCity(), alert.getMessage(), alert.getDetails());
                alertHistory.add(entry);
                historyArea.append(entry);
            }
        } else {
            lastRecordedAlertKey = null;
            activeStatusTitle.setText("No active alerts");
            activeStatusTitle.setForeground(UITheme.ACCENT_GREEN);
            activeStatusDesc.setText("Weather conditions are currently within normal thresholds.");
            activeStatusDetails.setText(String.format("Current weather in %s is %s (%.1f C). No significant weather changes detected. Updated at %s via %s.",
                    weatherData.getFormattedLocation(), weatherData.getCondition(), weatherData.getTemperature(), time, providerName));

            activeAlertCard.setBackground(UITheme.CARD_BG);
            activeAlertCard.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(UITheme.CARD_BORDER, 1, true),
                    BorderFactory.createEmptyBorder(14, 16, 14, 16)
            ));
        }
    }

    @Override
    public void onError(String errorMessage) {
        activeStatusTitle.setText("Weather Service Update");
        activeStatusTitle.setForeground(UITheme.TEXT_MUTED);
        activeStatusDesc.setText(errorMessage);
        activeStatusDetails.setText("");
    }
}
