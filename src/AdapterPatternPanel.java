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
 * AdapterPatternPanel is an educational and interactive studio for the
 * Adapter Pattern (GoF Structural Pattern) styled with a light-first theme.
 */
public class AdapterPatternPanel extends JPanel {

    private JComboBox<String> adapterSelectBox;
    private JTextArea inputPayloadArea;
    private JTextArea outputModelArea;
    private JPanel sandbox;

    public AdapterPatternPanel() {
        setLayout(new BorderLayout(14, 14));
        setBackground(UITheme.BG_WINDOW);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildContent(), BorderLayout.CENTER);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout(8, 8));
        header.setOpaque(false);

        JLabel title = new JLabel("ADAPTER PATTERN - STRUCTURAL");
        title.setFont(UITheme.FONT_TITLE_LARGE);
        title.setForeground(UITheme.TEXT_MAIN);

        JLabel subtitle = new JLabel("Normalizes incompatible provider JSON structures into the unified WeatherData domain model.");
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
                "- GoF Category: Structural Pattern.\n" +
                "- Intent: Converts the interface/structure of a payload into another format expected by the domain.\n" +
                "- Core Question: \"How can different weather-provider response formats be converted into one common application format?\""));

        grid.add(createCard("2. Why Providers Differ",
                "- OpenWeather: Uses 'main.temp', 'weather[0].description', wind in m/s.\n" +
                "- WeatherAPI: Uses 'current.temp_c', 'current.condition.text', wind in km/h ('wind_kph').\n" +
                "- Mock: Uses 'city_name', 'temperature_c', 'weather_desc'.\n" +
                "- Without Adapter: Application code would be littered with provider checks and messy parsing."));

        grid.add(createCard("3. Genuine Adaptation (No Shortcuts)",
                "- Target Interface: WeatherAdapter (adaptWeatherData(String rawJson)).\n" +
                "- Adapters: OpenWeatherAdapter, WeatherAPIAdapter, MockWeatherAdapter.\n" +
                "- Normalized Model: WeatherData has NO provider-specific parsing; it only holds unified data.\n" +
                "- Wind Normalization: WeatherAPIAdapter automatically converts km/h to m/s."));

        grid.add(createCard("4. Viva Architecture Breakdown",
                "User Search Action\n" +
                "   | (Factory Method)\n" +
                "Concrete Provider fetches RAW native JSON\n" +
                "   | (Adapter Pattern)\n" +
                "Concrete Adapter parses specific fields & normalizes units\n" +
                "   |\n" +
                "Unified WeatherData delivered to dashboard & observers."));

        container.add(grid);
        container.add(Box.createVerticalStrut(14));

        // 2. Interactive Live Adapter Transformation Sandbox
        container.add(buildTransformationSandbox());

        JScrollPane scroll = new JScrollPane(container);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(14);
        return scroll;
    }

    private JPanel buildTransformationSandbox() {
        sandbox = UITheme.createCardPanel();
        sandbox.setLayout(new BorderLayout(10, 10));

        JPanel top = new JPanel(new BorderLayout(10, 10));
        top.setOpaque(false);

        JLabel title = new JLabel("Live Adapter Transformation Sandbox");
        title.setFont(UITheme.FONT_TITLE_MEDIUM);
        title.setForeground(UITheme.TEXT_MAIN);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        controls.setOpaque(false);

        JLabel selLabel = new JLabel("Sample Payload:");
        selLabel.setFont(UITheme.FONT_BODY_BOLD);
        selLabel.setForeground(UITheme.TEXT_MAIN);

        adapterSelectBox = new JComboBox<>(new String[]{"OpenWeather Sample", "WeatherAPI Sample", "Mock Sample"});
        adapterSelectBox.setFont(UITheme.FONT_BODY);
        adapterSelectBox.setBackground(Color.WHITE);
        adapterSelectBox.setForeground(UITheme.TEXT_MAIN);
        adapterSelectBox.addActionListener(e -> loadSamplePayload());

        JButton adaptBtn = UITheme.createPrimaryButton("Run Adapter Transformation");
        adaptBtn.addActionListener(e -> runAdapterTransformation());

        controls.add(selLabel);
        controls.add(adapterSelectBox);
        controls.add(adaptBtn);

        top.add(title, BorderLayout.WEST);
        top.add(controls, BorderLayout.EAST);

        JPanel splitView = new JPanel(new GridLayout(1, 2, 12, 12));
        splitView.setOpaque(false);

        // Left Input
        JPanel left = new JPanel(new BorderLayout(6, 6));
        left.setOpaque(false);
        JLabel inLabel = new JLabel("1. Provider Raw Native JSON Payload (Input):");
        inLabel.setFont(UITheme.FONT_BODY_BOLD);
        inLabel.setForeground(UITheme.ACCENT_AMBER);

        inputPayloadArea = new JTextArea(10, 25);
        inputPayloadArea.setFont(UITheme.FONT_MONO);
        inputPayloadArea.setBackground(new Color(0xF8, 0xFA, 0xFC));
        inputPayloadArea.setForeground(UITheme.TEXT_MAIN);
        JScrollPane inScroll = new JScrollPane(inputPayloadArea);
        inScroll.setPreferredSize(new Dimension(300, 200));
        inScroll.setBorder(BorderFactory.createLineBorder(UITheme.CARD_BORDER));

        left.add(inLabel, BorderLayout.NORTH);
        left.add(inScroll, BorderLayout.CENTER);

        // Right Output
        JPanel right = new JPanel(new BorderLayout(6, 6));
        right.setOpaque(false);
        JLabel outLabel = new JLabel("2. Unified WeatherData Domain Object (Output):");
        outLabel.setFont(UITheme.FONT_BODY_BOLD);
        outLabel.setForeground(UITheme.PRIMARY_BLUE);

        outputModelArea = new JTextArea(10, 25);
        outputModelArea.setEditable(false);
        outputModelArea.setFont(UITheme.FONT_MONO);
        outputModelArea.setBackground(new Color(0xF8, 0xFA, 0xFC));
        outputModelArea.setForeground(UITheme.TEXT_MAIN);
        JScrollPane outScroll = new JScrollPane(outputModelArea);
        outScroll.setPreferredSize(new Dimension(300, 200));
        outScroll.setBorder(BorderFactory.createLineBorder(UITheme.CARD_BORDER));

        right.add(outLabel, BorderLayout.NORTH);
        right.add(outScroll, BorderLayout.CENTER);

        splitView.add(left);
        splitView.add(right);

        sandbox.add(top, BorderLayout.NORTH);
        sandbox.add(splitView, BorderLayout.CENTER);

        loadSamplePayload();
        return sandbox;
    }

    private void loadSamplePayload() {
        int idx = adapterSelectBox.getSelectedIndex();
        if (idx == 0) {
            inputPayloadArea.setText("{\n" +
                    "  \"name\": \"Chennai\",\n" +
                    "  \"sys\": { \"country\": \"IN\" },\n" +
                    "  \"main\": {\n" +
                    "    \"temp\": 31.5,\n" +
                    "    \"feels_like\": 35.2,\n" +
                    "    \"humidity\": 72\n" +
                    "  },\n" +
                    "  \"weather\": [\n" +
                    "    { \"description\": \"Sunny\", \"main\": \"Clear\" }\n" +
                    "  ],\n" +
                    "  \"wind\": { \"speed\": 5.2 }\n" +
                    "}");
        } else if (idx == 1) {
            inputPayloadArea.setText("{\n" +
                    "  \"location\": {\n" +
                    "    \"name\": \"Mumbai\",\n" +
                    "    \"country\": \"India\"\n" +
                    "  },\n" +
                    "  \"current\": {\n" +
                    "    \"temp_c\": 28.2,\n" +
                    "    \"feelslike_c\": 31.0,\n" +
                    "    \"humidity\": 85,\n" +
                    "    \"condition\": { \"text\": \"Partly cloudy\" },\n" +
                    "    \"wind_kph\": 18.0\n" +
                    "  }\n" +
                    "}");
        } else {
            inputPayloadArea.setText("{\n" +
                    "  \"city_name\": \"Delhi\",\n" +
                    "  \"country_code\": \"IN\",\n" +
                    "  \"temperature_c\": 24.0,\n" +
                    "  \"feels_like\": 22.5,\n" +
                    "  \"humid_percent\": 60,\n" +
                    "  \"weather_desc\": \"Rainy\",\n" +
                    "  \"wind_speed_mps\": 3.6\n" +
                    "}");
        }
        outputModelArea.setText(">> Click 'Run Adapter Transformation' to parse and normalize.\n");
    }

    private void runAdapterTransformation() {
        int idx = adapterSelectBox.getSelectedIndex();
        String provider = (idx == 0) ? "OpenWeather" : (idx == 1) ? "WeatherAPI" : "Mock";
        String raw = inputPayloadArea.getText();
        String time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));

        try {
            WeatherAdapter adapter = WeatherAdapterManager.getAdapter(provider);
            WeatherData data = adapter.adaptWeatherData(raw);

            StringBuilder sb = new StringBuilder();
            sb.append(String.format("[%s] Transformation completed%n%n", time));
            sb.append("RAW PROVIDER DATA\n");
            sb.append("        |\n");
            sb.append("        v\n");
            sb.append(String.format("   %s%n", adapter.getClass().getSimpleName()));
            sb.append("        |\n");
            sb.append("        v\n");
            sb.append("   WeatherData\n\n");
            sb.append("Converted Fields:\n");
            sb.append(String.format("- Temperature: %.1f C%n", data.getTemperature()));
            sb.append(String.format("- Humidity:    %d%%%n", data.getHumidity()));
            sb.append(String.format("- Condition:   %s%n", data.getCondition()));
            sb.append(String.format("- Feels Like:  %.1f C%n", data.getFeelsLike()));
            sb.append(String.format("- Wind:        %.1f m/s%n", data.getWindSpeed()));
            sb.append(String.format("%nLocation: %s, %s (Source: %s)%n", data.getCity(), data.getCountry(), data.getProviderName()));

            outputModelArea.setText(sb.toString());
            SwingUtilities.invokeLater(() -> sandbox.scrollRectToVisible(new java.awt.Rectangle(0, 0, sandbox.getWidth(), sandbox.getHeight())));
        } catch (Exception ex) {
            outputModelArea.setText(String.format("[%s] Transformation Error: %s%n", time, ex.getMessage()));
        }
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
