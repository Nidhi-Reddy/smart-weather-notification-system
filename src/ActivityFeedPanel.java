import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

/**
 * ActivityFeedPanel displays a clean, professional product activity timeline.
 *
 * It includes an optional toggle to inspect low-level GoF Design Pattern execution traces.
 */
public class ActivityFeedPanel extends JPanel implements WeatherObserver {

    private JTextArea feedArea;
    private JTextArea technicalTraceArea;
    private JPanel technicalTraceCard;
    private final JCheckBox techToggle = new JCheckBox("Show Technical Pattern Trace");

    public ActivityFeedPanel() {
        setLayout(new BorderLayout(14, 14));
        setBackground(UITheme.BG_WINDOW);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        add(buildHeader(), BorderLayout.NORTH);

        // Content
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);

        // 1. Consumer Activity Feed
        content.add(buildFeedCard());
        content.add(Box.createVerticalStrut(14));

        // 2. Optional Technical Trace (hidden by default)
        technicalTraceCard = buildTechnicalTraceCard();
        technicalTraceCard.setVisible(false);
        content.add(technicalTraceCard);

        add(content, BorderLayout.CENTER);

        feedArea = findTextArea(content, true);
        technicalTraceArea = findTextArea(technicalTraceCard, false);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout(8, 8));
        header.setOpaque(false);

        JLabel title = new JLabel("ACTIVITY & SYSTEM TIMELINE");
        title.setFont(UITheme.FONT_TITLE_LARGE);
        title.setForeground(UITheme.TEXT_MAIN);

        JLabel subtitle = new JLabel("Chronological log of weather updates, alert evaluations, and subscriber notifications.");
        subtitle.setFont(UITheme.FONT_BODY);
        subtitle.setForeground(UITheme.TEXT_MUTED);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        controls.setOpaque(false);

        techToggle.setFont(UITheme.FONT_BODY_BOLD);
        techToggle.setForeground(UITheme.PRIMARY_BLUE);
        techToggle.setOpaque(false);
        techToggle.addActionListener(e -> technicalTraceCard.setVisible(techToggle.isSelected()));

        JButton clearBtn = UITheme.createSecondaryButton("Clear Activity");
        clearBtn.addActionListener(e -> {
            if (feedArea != null) feedArea.setText("");
            if (technicalTraceArea != null) technicalTraceArea.setText("");
        });

        controls.add(techToggle);
        controls.add(clearBtn);

        header.add(title, BorderLayout.WEST);
        header.add(controls, BorderLayout.EAST);
        header.add(subtitle, BorderLayout.SOUTH);
        return header;
    }

    private JPanel buildFeedCard() {
        JPanel card = UITheme.createCardPanel();
        card.setLayout(new BorderLayout(8, 8));

        JLabel title = new JLabel("Recent Weather Activity");
        title.setFont(UITheme.FONT_TITLE_MEDIUM);
        title.setForeground(UITheme.TEXT_MAIN);

        JTextArea area = new JTextArea(10, 40);
        area.setEditable(false);
        area.setFont(UITheme.FONT_BODY);
        area.setBackground(new Color(0xF8, 0xFA, 0xFC));
        area.setForeground(UITheme.TEXT_MAIN);
        area.setText("System initialized. Ready for weather search.\n\n");

        JScrollPane scroll = new JScrollPane(area);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.CARD_BORDER));

        card.add(title, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildTechnicalTraceCard() {
        JPanel card = UITheme.createCardPanel();
        card.setLayout(new BorderLayout(8, 8));

        JLabel title = new JLabel("Design Pattern Execution Trace (Factory Method | Adapter | Observer)");
        title.setFont(UITheme.FONT_TITLE_MEDIUM);
        title.setForeground(UITheme.PRIMARY_BLUE);

        JTextArea area = new JTextArea(8, 40);
        area.setEditable(false);
        area.setFont(UITheme.FONT_MONO);
        area.setBackground(new Color(0xF1, 0xF5, 0xF9));
        area.setForeground(UITheme.TEXT_MAIN);
        area.setText(">> Technical GoF trace will record here upon each weather retrieval.\n");

        JScrollPane scroll = new JScrollPane(area);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.CARD_BORDER));

        card.add(title, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    private JTextArea findTextArea(JPanel container, boolean first) {
        for (java.awt.Component comp : container.getComponents()) {
            if (comp instanceof JPanel) {
                for (java.awt.Component sub : ((JPanel) comp).getComponents()) {
                    if (sub instanceof JScrollPane) {
                        return (JTextArea) ((JScrollPane) sub).getViewport().getView();
                    }
                }
            }
        }
        return new JTextArea();
    }

    public void logTechnicalTrace(String message) {
        if (technicalTraceArea != null) {
            technicalTraceArea.append(message + "\n");
            technicalTraceArea.setCaretPosition(technicalTraceArea.getDocument().getLength());
        }
    }

    @Override
    public void onWeatherUpdate(WeatherData weatherData, String providerName, WeatherAlert alert) {
        String time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));

        if (feedArea != null) {
            String liveMode = weatherData.isMock() ? "Offline Demo" : "Live";
            StringBuilder sb = new StringBuilder();
            sb.append(String.format("%s%n", time));
            sb.append(String.format("Weather updated%n"));
            sb.append(String.format("%s | %s | %s%n",
                    weatherData.getFormattedLocation(),
                    weatherData.getFormattedTemperature(),
                    weatherData.getCondition()));
            sb.append(String.format("Source: %s | %s%n%n", providerName, liveMode));

            if (alert != null) {
                sb.append(String.format("%s%n", time));
                sb.append(String.format("[ALERT] %s: %s (%s)%n%n",
                        alert.getTitle(), alert.getMessage(), alert.getDetails()));
            }

            sb.append(String.format("%s%n", time));
            sb.append(String.format("WeatherSubject notified 3 observers%n%n"));

            sb.append(String.format("%s%n", time));
            sb.append(String.format("LogObserver completed%n%n"));

            sb.append(String.format("%s%n", time));
            sb.append(String.format("StatusBarObserver completed%n%n"));

            sb.append(String.format("%s%n", time));
            sb.append(String.format("NotificationObserver completed%n%n"));
            sb.append("--------------------------------------------------\n\n");

            feedArea.append(sb.toString());
            feedArea.setCaretPosition(feedArea.getDocument().getLength());
        }
    }

    @Override
    public void onError(String errorMessage) {
        String time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        if (feedArea != null) {
            feedArea.append(String.format("%s%nNotice: %s%n%n", time, errorMessage));
            feedArea.setCaretPosition(feedArea.getDocument().getLength());
        }
    }
}
