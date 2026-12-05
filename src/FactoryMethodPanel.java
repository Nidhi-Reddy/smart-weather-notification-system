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
 * FactoryMethodPanel is an educational and interactive studio for the
 * Factory Method Pattern (GoF Creational Pattern) styled with a light-first theme.
 */
public class FactoryMethodPanel extends JPanel {

    private JComboBox<String> sandboxBox;
    private JTextArea sandboxLog;
    private JPanel sandbox;

    public FactoryMethodPanel() {
        setLayout(new BorderLayout(14, 14));
        setBackground(UITheme.BG_WINDOW);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildContent(), BorderLayout.CENTER);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout(8, 8));
        header.setOpaque(false);

        JLabel title = new JLabel("FACTORY METHOD PATTERN - CREATIONAL");
        title.setFont(UITheme.FONT_TITLE_LARGE);
        title.setForeground(UITheme.TEXT_MAIN);

        JLabel subtitle = new JLabel("Encapsulates object creation so client components remain decoupled from concrete provider implementations.");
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
                "- GoF Category: Creational Pattern.\n" +
                "- Intent: Defines an interface for creating objects, delegating instantiation to a dedicated factory.\n" +
                "- Core Question: \"What provider object should be created?\""));

        grid.add(createCard("2. Problem Solved",
                "- Without Factory: Client would instantiate concrete classes directly (new OpenWeatherProvider()).\n" +
                "- High Coupling: Adding or modifying provider constructors would break the dashboard.\n" +
                "- Duplicated Selection: Provider choice logic would be repeated everywhere weather is fetched."));

        grid.add(createCard("3. Applied Architecture in this Project",
                "- Creator: WeatherProviderFactory (centralized createProvider method).\n" +
                "- Product Interface: WeatherProvider (fetchRawWeather, getProviderName, isLive).\n" +
                "- Concrete Products: OpenWeatherProvider, WeatherAPIProvider, MockWeatherProvider.\n" +
                "- Automatic Mode: Factory dynamically resolves available live credentials."));

        grid.add(createCard("4. Open/Closed Principle & Viva Highlights",
                "- Adding a 4th provider requires ONLY writing that class and adding one case in the factory.\n" +
                "- The dashboard and client code remain completely untouched and un-recompiled.\n" +
                "- Strictly satisfies the Open/Closed Principle (Open for extension, Closed for modification)."));

        container.add(grid);
        container.add(Box.createVerticalStrut(14));

        // 2. Interactive Live Factory Sandbox
        container.add(buildSandbox());

        JScrollPane scroll = new JScrollPane(container);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(14);
        return scroll;
    }

    private JPanel buildSandbox() {
        sandbox = UITheme.createCardPanel();
        sandbox.setLayout(new BorderLayout(10, 10));

        JPanel top = new JPanel(new BorderLayout(10, 10));
        top.setOpaque(false);

        JLabel title = new JLabel("Live Factory Method Sandbox");
        title.setFont(UITheme.FONT_TITLE_MEDIUM);
        title.setForeground(UITheme.TEXT_MAIN);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        controls.setOpaque(false);

        JLabel selLabel = new JLabel("Provider Type:");
        selLabel.setFont(UITheme.FONT_BODY_BOLD);
        selLabel.setForeground(UITheme.TEXT_MAIN);

        sandboxBox = new JComboBox<>(new String[]{"Automatic", "OpenWeather", "WeatherAPI", "Mock", "UnknownService"});
        sandboxBox.setFont(UITheme.FONT_BODY);
        sandboxBox.setBackground(Color.WHITE);
        sandboxBox.setForeground(UITheme.TEXT_MAIN);

        JButton testBtn = UITheme.createPrimaryButton("Test Factory Method");
        testBtn.addActionListener(e -> runFactorySandboxTest());

        controls.add(selLabel);
        controls.add(sandboxBox);
        controls.add(testBtn);

        top.add(title, BorderLayout.WEST);
        top.add(controls, BorderLayout.EAST);

        sandboxLog = new JTextArea(10, 40);
        sandboxLog.setEditable(false);
        sandboxLog.setFont(UITheme.FONT_BODY);
        sandboxLog.setBackground(new Color(0xF8, 0xFA, 0xFC));
        sandboxLog.setForeground(UITheme.TEXT_MAIN);
        sandboxLog.setText(">> Ready to test WeatherProviderFactory.createProvider(type). Click 'Test Factory Method'.\n\n");

        JScrollPane logScroll = new JScrollPane(sandboxLog);
        logScroll.setPreferredSize(new Dimension(500, 200));
        logScroll.setBorder(BorderFactory.createLineBorder(UITheme.CARD_BORDER));

        sandbox.add(top, BorderLayout.NORTH);
        sandbox.add(logScroll, BorderLayout.CENTER);

        return sandbox;
    }

    private void runFactorySandboxTest() {
        String type = (String) sandboxBox.getSelectedItem();
        String time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));

        StringBuilder sb = new StringBuilder();
        sb.append(String.format("[%s] Factory Method executed successfully%n%n", time));

        try {
            WeatherProvider provider = WeatherProviderFactory.createProvider(type);
            sb.append("Factory Method\n");
            sb.append("        |\n");
            sb.append("        v\n");
            sb.append("WeatherProviderFactory\n");
            sb.append("        |\n");
            sb.append("        v\n");
            sb.append(String.format("Concrete Provider (%s)%n%n", provider.getClass().getSimpleName()));
            sb.append(String.format("Requested:%n%s%n%n", type));
            sb.append(String.format("Created:%n%s%n%n", provider.getClass().getSimpleName()));
            sb.append(String.format("Provider:%n%s%n%n", provider.getProviderName()));
            sb.append(String.format("Type:%n%s%n", provider.isLive() ? "Live Provider" : "Offline Demo"));
        } catch (Exception ex) {
            sb.append(String.format("Requested:%n%s%n%n", type));
            sb.append(String.format("Status:%nRejected - %s%n", ex.getMessage()));
        }
        sb.append("--------------------------------------------------\n\n");
        sandboxLog.append(sb.toString());
        sandboxLog.setCaretPosition(sandboxLog.getDocument().getLength());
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