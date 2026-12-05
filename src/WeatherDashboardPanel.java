import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.Timer;

/**
 * WeatherDashboardPanel is the consumer-facing Weather Dashboard.
 *
 * It features a clean, light-first aesthetic, automatic credential resolution,
 * non-blocking asynchronous requests, prominent hero weather card, smart alerts,
 * and reliable high-contrast controls.
 */
public class WeatherDashboardPanel extends JPanel implements WeatherSubject {

    // Controls
    private JTextField searchField;
    private JButton searchButton;
    private JComboBox<String> sourceDropdown;
    private JCheckBox autoRefreshBox;
    private Timer autoRefreshTimer;

    // Hero Weather Elements
    private WeatherIconRenderer weatherIcon;
    private JLabel tempHeroLabel;
    private JLabel conditionHeroLabel;
    private JLabel locationHeroLabel;
    private JLabel feelsLikeHeroLabel;
    private JLabel updatedHeroLabel;
    private JLabel liveBadge;

    // Metrics Cards
    private JLabel humidityVal;
    private JLabel windVal;
    private JLabel sourceVal;
    private JLabel statusVal;

    // Smart Alert Banner
    private JPanel alertCard;
    private JLabel alertTitle;
    private JLabel alertDesc;
    private JLabel alertDetails;
    private JButton dismissAlertBtn;

    // Service Unavailable Fallback Card
    private JPanel unavailableCard;
    private JLabel unavailableDesc;
    private JButton tryAgainBtn;
    private JButton offlineDemoBtn;

    // Observers
    private final List<WeatherObserver> observers = new ArrayList<>();
    private Consumer<String> technicalTraceConsumer;

    public WeatherDashboardPanel() {
        setLayout(new BorderLayout(16, 16));
        setBackground(UITheme.BG_WINDOW);
        setBorder(BorderFactory.createEmptyBorder(18, 24, 18, 24));

        add(buildTopHeader(), BorderLayout.NORTH);
        add(buildCenterScroll(), BorderLayout.CENTER);

        // Register default GoF Observers
        initDefaultObservers();

        // Fetch initial default city
        SwingUtilities.invokeLater(() -> fetchWeather("Chennai"));
    }

    private void initDefaultObservers() {
        registerObserver(new NotificationObserver(this::displaySmartAlert));
        registerObserver(new StatusBarObserver(statusVal, liveBadge));
        registerObserver(new LogObserver(null));
    }

    public void setTechnicalTraceConsumer(Consumer<String> consumer) {
        this.technicalTraceConsumer = consumer;
    }

    private JPanel buildTopHeader() {
        JPanel header = new JPanel(new BorderLayout(12, 12));
        header.setOpaque(false);

        // Greeting & Title
        JPanel titlePanel = new JPanel(new GridLayout(2, 1, 0, 2));
        titlePanel.setOpaque(false);

        JLabel greeting = new JLabel(getGreeting() + "!");
        greeting.setFont(UITheme.FONT_TITLE_LARGE);
        greeting.setForeground(UITheme.TEXT_MAIN);

        JLabel subtitle = new JLabel("Live weather monitoring with smart notifications");
        subtitle.setFont(UITheme.FONT_BODY);
        subtitle.setForeground(UITheme.TEXT_MUTED);

        titlePanel.add(greeting);
        titlePanel.add(subtitle);

        // Search & Source Row
        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchRow.setOpaque(false);

        searchField = new JTextField(10);
        searchField.setFont(UITheme.FONT_BODY);
        searchField.setPreferredSize(new Dimension(130, 36));
        searchField.setBackground(Color.WHITE);
        searchField.setForeground(UITheme.TEXT_MAIN);
        searchField.setCaretColor(UITheme.TEXT_MAIN);
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.CARD_BORDER, 1, true),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        searchField.addActionListener(e -> fetchWeather(searchField.getText()));

        searchButton = UITheme.createPrimaryButton("Search");
        searchButton.setPreferredSize(new Dimension(80, 36));
        searchButton.addActionListener(e -> fetchWeather(searchField.getText()));

        sourceDropdown = new JComboBox<>(new String[]{
                "Automatic (Recommended)",
                "OpenWeather (Live API)",
                "WeatherAPI (Live API)",
                "Offline Demo (Mock Data)"
        });
        sourceDropdown.setFont(UITheme.FONT_BODY);
        sourceDropdown.setPreferredSize(new Dimension(195, 36));
        sourceDropdown.setBackground(Color.WHITE);
        sourceDropdown.setForeground(UITheme.TEXT_MAIN);

        searchRow.add(searchField);
        searchRow.add(searchButton);
        searchRow.add(sourceDropdown);

        header.add(titlePanel, BorderLayout.CENTER);
        header.add(searchRow, BorderLayout.EAST);

        return header;
    }

    private JScrollPane buildCenterScroll() {
        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setOpaque(false);

        // Quick City Pills Row
        center.add(buildQuickCitiesRow());
        center.add(Box.createVerticalStrut(10));

        // Service Unavailable Fallback Banner (hidden by default)
        center.add(buildUnavailableCard());
        center.add(Box.createVerticalStrut(8));

        // Smart Alert Card
        center.add(buildSmartAlertCard());
        center.add(Box.createVerticalStrut(12));

        // Middle Section: Hero Weather Card & Metrics Grid
        JPanel middleSplit = new JPanel(new GridLayout(1, 2, 16, 16));
        middleSplit.setOpaque(false);
        middleSplit.add(buildHeroWeatherCard());
        middleSplit.add(buildMetricsGrid());
        center.add(middleSplit);
        center.add(Box.createVerticalStrut(12));

        // Bottom Controls Row: Auto Refresh
        center.add(buildBottomRow());

        JScrollPane scroll = new JScrollPane(center);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(14);
        return scroll;
    }

    private JPanel buildQuickCitiesRow() {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        row.setOpaque(false);

        JLabel label = new JLabel("Popular Cities:");
        label.setFont(UITheme.FONT_SMALL_BOLD);
        label.setForeground(UITheme.TEXT_MUTED);
        row.add(label);

        String[] cities = {"Chennai", "Mumbai", "Delhi", "London", "New York", "Tokyo"};
        for (String c : cities) {
            JButton pill = UITheme.createPillButton(c);
            pill.addActionListener(e -> {
                searchField.setText(c);
                fetchWeather(c);
            });
            row.add(pill);
        }

        return row;
    }

    private JPanel buildUnavailableCard() {
        unavailableCard = new JPanel(new BorderLayout(12, 10)) {
            @Override
            public Dimension getMaximumSize() {
                Dimension pref = getPreferredSize();
                return new Dimension(Integer.MAX_VALUE, pref.height);
            }
        };
        unavailableCard.setBackground(UITheme.ACCENT_AMBER_BG);
        unavailableCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.ACCENT_AMBER, 1, true),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)
        ));
        unavailableCard.setVisible(false);

        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);

        JLabel title = new JLabel("Live weather service is unavailable right now.");
        title.setFont(UITheme.FONT_TITLE_MEDIUM);
        title.setForeground(UITheme.ACCENT_AMBER);

        unavailableDesc = new JLabel("Could not connect to live weather providers. You can try again or use the offline demonstration.");
        unavailableDesc.setFont(UITheme.FONT_BODY);
        unavailableDesc.setForeground(UITheme.TEXT_MAIN);

        textPanel.add(title);
        textPanel.add(Box.createVerticalStrut(2));
        textPanel.add(unavailableDesc);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);

        tryAgainBtn = UITheme.createPrimaryButton("Try Again");
        tryAgainBtn.addActionListener(e -> fetchWeather(searchField.getText()));

        offlineDemoBtn = UITheme.createSecondaryButton("Use Offline Demo");
        offlineDemoBtn.addActionListener(e -> {
            sourceDropdown.setSelectedIndex(3); // Offline Demo
            fetchWeather(searchField.getText());
        });

        buttons.add(tryAgainBtn);
        buttons.add(offlineDemoBtn);

        unavailableCard.add(textPanel, BorderLayout.CENTER);
        unavailableCard.add(buttons, BorderLayout.EAST);
        return unavailableCard;
    }

    private JPanel buildSmartAlertCard() {
        alertCard = new JPanel(new BorderLayout(16, 0)) {
            @Override
            public Dimension getMaximumSize() {
                Dimension pref = getPreferredSize();
                return new Dimension(Integer.MAX_VALUE, pref.height);
            }
        };
        alertCard.setBackground(UITheme.CARD_BG);
        alertCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.CARD_BORDER, 1, true),
                BorderFactory.createEmptyBorder(12, 18, 12, 18)
        ));

        // Left/Center: Text content stack
        JPanel textStack = new JPanel();
        textStack.setLayout(new BoxLayout(textStack, BoxLayout.Y_AXIS));
        textStack.setOpaque(false);

        alertTitle = new JLabel("Weather Status: Normal");
        alertTitle.setFont(UITheme.FONT_TITLE_MEDIUM);
        alertTitle.setForeground(UITheme.ACCENT_GREEN);
        alertTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        alertDesc = new JLabel("<html>No significant weather changes detected.</html>");
        alertDesc.setFont(UITheme.FONT_BODY);
        alertDesc.setForeground(UITheme.TEXT_MUTED);
        alertDesc.setAlignmentX(Component.LEFT_ALIGNMENT);

        alertDetails = new JLabel("");
        alertDetails.setFont(UITheme.FONT_SMALL);
        alertDetails.setForeground(UITheme.PRIMARY_BLUE);
        alertDetails.setAlignmentX(Component.LEFT_ALIGNMENT);

        textStack.add(alertTitle);
        textStack.add(Box.createVerticalStrut(4));
        textStack.add(alertDesc);
        textStack.add(Box.createVerticalStrut(3));
        textStack.add(alertDetails);

        // Right (EAST): Center the compact Dismiss button vertically relative to alert content
        JPanel buttonWrapper = new JPanel(new GridBagLayout());
        buttonWrapper.setOpaque(false);

        dismissAlertBtn = UITheme.createSecondaryButton("Dismiss");
        dismissAlertBtn.setFont(UITheme.FONT_BODY_BOLD);
        Dimension btnDim = new Dimension(96, 38);
        dismissAlertBtn.setPreferredSize(btnDim);
        dismissAlertBtn.setMinimumSize(btnDim);
        dismissAlertBtn.setMaximumSize(btnDim);
        dismissAlertBtn.setVisible(false);
        dismissAlertBtn.addActionListener(e -> clearAlertBanner());

        buttonWrapper.add(dismissAlertBtn);

        alertCard.add(textStack, BorderLayout.CENTER);
        alertCard.add(buttonWrapper, BorderLayout.EAST);
        return alertCard;
    }

    private JPanel buildHeroWeatherCard() {
        JPanel card = UITheme.createCardPanel();
        card.setLayout(new BorderLayout(16, 16));

        // Top Status Header (Location + Live Badge)
        JPanel topHeader = new JPanel(new BorderLayout());
        topHeader.setOpaque(false);

        locationHeroLabel = new JLabel("Loading location...");
        locationHeroLabel.setFont(UITheme.FONT_TITLE_MEDIUM);
        locationHeroLabel.setForeground(UITheme.TEXT_MAIN);

        liveBadge = new JLabel("Live weather");
        liveBadge.setFont(UITheme.FONT_BODY_BOLD);
        liveBadge.setForeground(UITheme.ACCENT_GREEN);

        topHeader.add(locationHeroLabel, BorderLayout.WEST);
        topHeader.add(liveBadge, BorderLayout.EAST);
        card.add(topHeader, BorderLayout.NORTH);

        // Center Content: Weather Icon + Big Temperature
        JPanel center = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 10));
        center.setOpaque(false);

        weatherIcon = new WeatherIconRenderer(90);

        JPanel textStack = new JPanel();
        textStack.setLayout(new BoxLayout(textStack, BoxLayout.Y_AXIS));
        textStack.setOpaque(false);

        tempHeroLabel = new JLabel("-- C");
        tempHeroLabel.setFont(UITheme.FONT_HERO_TEMP);
        tempHeroLabel.setForeground(UITheme.TEXT_MAIN);

        conditionHeroLabel = new JLabel("Fetching...");
        conditionHeroLabel.setFont(UITheme.FONT_TITLE_MEDIUM);
        conditionHeroLabel.setForeground(UITheme.PRIMARY_BLUE);

        feelsLikeHeroLabel = new JLabel("Feels like: -- C ");
        feelsLikeHeroLabel.setFont(UITheme.FONT_BODY);
        feelsLikeHeroLabel.setForeground(UITheme.TEXT_MUTED);

        textStack.add(tempHeroLabel);
        textStack.add(conditionHeroLabel);
        textStack.add(feelsLikeHeroLabel);

        center.add(weatherIcon);
        center.add(textStack);
        card.add(center, BorderLayout.CENTER);

        // Bottom Timestamp
        updatedHeroLabel = new JLabel("Updated: Just now");
        updatedHeroLabel.setFont(UITheme.FONT_SMALL);
        updatedHeroLabel.setForeground(UITheme.TEXT_FAINT);
        card.add(updatedHeroLabel, BorderLayout.SOUTH);

        return card;
    }

    private JPanel buildMetricsGrid() {
        JPanel grid = new JPanel(new GridLayout(2, 2, 12, 12));
        grid.setOpaque(false);

        humidityVal = new JLabel("--%");
        windVal = new JLabel("-- m/s");
        sourceVal = new JLabel("Automatic");
        statusVal = new JLabel("Live");

        grid.add(createMetricCard("Humidity", humidityVal, "Relative humidity"));
        grid.add(createMetricCard("Wind Speed", windVal, "Normalized metric velocity"));
        grid.add(createMetricCard("Weather Source", sourceVal, "Resolved via Factory"));
        grid.add(createMetricCard("Status", statusVal, "Observer monitored"));

        return grid;
    }

    private JPanel createMetricCard(String title, JLabel value, String subtitle) {
        JPanel p = UITheme.createCardPanel();
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.CARD_BORDER, 1, true),
                BorderFactory.createEmptyBorder(12, 8, 12, 8)
        ));
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));

        JLabel t = new JLabel(title + " ");
        t.setFont(UITheme.FONT_SMALL_BOLD);
        t.setForeground(UITheme.TEXT_MUTED);

        value.setFont(UITheme.FONT_TITLE_MEDIUM);
        value.setForeground(UITheme.TEXT_MAIN);

        JLabel sub = new JLabel(subtitle + " ");
        sub.setFont(UITheme.FONT_SMALL);
        sub.setForeground(UITheme.TEXT_FAINT);

        p.add(t);
        p.add(Box.createVerticalStrut(4));
        p.add(value);
        p.add(Box.createVerticalStrut(2));
        p.add(sub);
        return p;
    }

    private JPanel buildBottomRow() {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);

        JPanel refreshPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        refreshPanel.setOpaque(false);

        autoRefreshBox = new JCheckBox("Auto refresh every 60s");
        autoRefreshBox.setFont(UITheme.FONT_BODY);
        autoRefreshBox.setForeground(UITheme.TEXT_MUTED);
        autoRefreshBox.setOpaque(false);
        autoRefreshBox.addActionListener(e -> toggleAutoRefresh());

        refreshPanel.add(autoRefreshBox);
        row.add(refreshPanel, BorderLayout.WEST);

        return row;
    }

    // ==========================================
    // EXECUTION PIPELINE (FACTORY -> ADAPTER -> OBSERVER)
    // ==========================================

    public void triggerOfflineSimulation() {
        sourceDropdown.setSelectedIndex(3); // Offline Demo (Mock Data)
        MockWeatherProvider.advanceSimulation();
        fetchWeather(searchField.getText());
    }

    public void fetchWeather(String cityInput) {
        String city = (cityInput == null || cityInput.trim().isEmpty()) ? "Chennai" : cityInput.trim();
        searchField.setText(city);

        int selectedIdx = sourceDropdown.getSelectedIndex();
        String requestedType;
        if (selectedIdx == 1) {
            requestedType = "OpenWeather";
        } else if (selectedIdx == 2) {
            requestedType = "WeatherAPI";
        } else if (selectedIdx == 3) {
            requestedType = "Mock";
        } else {
            requestedType = "Automatic";
        }

        searchButton.setEnabled(false);
        searchButton.setText("Updating...");
        conditionHeroLabel.setText("Updating weather for " + city + "...");
        statusVal.setText("Updating weather...");

        final String targetCity = LocationResolver.resolve(city);
        final String providerType = requestedType;

        SwingWorker<WeatherData, Void> worker = new SwingWorker<>() {
            @Override
            protected WeatherData doInBackground() throws Exception {
                String time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));

                // 1. FACTORY METHOD PATTERN
                logTrace(String.format("[%s] [FACTORY METHOD] Requesting creation for: %s", time, providerType));
                WeatherProvider provider = WeatherProviderFactory.createProvider(providerType);
                logTrace(String.format("[%s] [FACTORY METHOD] Provider instantiated: %s (isLive=%s)",
                        time, provider.getClass().getSimpleName(), provider.isLive()));

                // 2. RETRIEVE RAW NATIVE RESPONSE
                logTrace(String.format("[%s] [PROVIDER] Fetching raw native response for '%s'...", time, targetCity));
                String rawResponse = provider.fetchRawWeather(targetCity);
                logTrace(String.format("[%s] [PROVIDER] Native payload received (%d bytes)", time, rawResponse.length()));

                // 3. ADAPTER PATTERN
                WeatherAdapter adapter = WeatherAdapterManager.getAdapter(provider.getProviderName());
                if (adapter == null) {
                    throw new IllegalStateException("No adapter registered for: " + provider.getProviderName());
                }
                logTrace(String.format("[%s] [ADAPTER] Converting raw response using %s...",
                        time, adapter.getClass().getSimpleName()));

                WeatherData unifiedData = adapter.adaptWeatherData(rawResponse);
                logTrace(String.format("[%s] [ADAPTER] Normalized WeatherData created: %s, %s (%.1f C, %s)",
                        time, unifiedData.getCity(), unifiedData.getCountry(),
                        unifiedData.getTemperature(), unifiedData.getCondition()));

                // 4. SMART CHANGE DETECTION
                WeatherAlert alert = WeatherChangeDetector.evaluate(unifiedData);
                if (alert != null) {
                    unifiedData.setAssociatedAlert(alert);
                    logTrace(String.format("[%s] [DETECTOR] Smart Alert detected: %s (%s)",
                            time, alert.getTitle(), alert.getDetails()));
                }

                return unifiedData;
            }

            @Override
            protected void done() {
                try {
                    WeatherData data = get();
                    unavailableCard.setVisible(false);
                    displayWeather(data);

                    // 5. OBSERVER PATTERN NOTIFICATION
                    String time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
                    logTrace(String.format("[%s] [OBSERVER] WeatherSubject notifying %d registered observers...",
                            time, observers.size()));

                    notifyObservers(data, data.getProviderName(), data.getAssociatedAlert());

                } catch (Exception e) {
                    Throwable cause = (e.getCause() != null) ? e.getCause() : e;
                    String errorMsg = cause.getMessage();
                    if (errorMsg == null || errorMsg.trim().isEmpty()) {
                        errorMsg = "Weather service temporarily unavailable.";
                    }

                    // Friendly fallback UI without technical error jargon
                    unavailableCard.setVisible(true);
                    unavailableDesc.setText("Unable to update weather for " + targetCity + ". Check internet connection or use offline demo.");
                    conditionHeroLabel.setText("Service Unavailable");
                    liveBadge.setText("Unable to update");
                    liveBadge.setForeground(UITheme.ACCENT_RED);
                    statusVal.setText("Unable to update");

                    notifyError(errorMsg);
                } finally {
                    searchButton.setEnabled(true);
                    searchButton.setText("Search");
                }
            }
        };

        worker.execute();
    }

    private void displayWeather(WeatherData data) {
        tempHeroLabel.setText(data.getFormattedTemperature());
        conditionHeroLabel.setText(data.getCondition());
        locationHeroLabel.setText(data.getFormattedLocation());
        feelsLikeHeroLabel.setText("Feels like: " + data.getFormattedFeelsLike() + " ");
        updatedHeroLabel.setText("Updated: " + data.getTimestamp());

        weatherIcon.setCondition(data.getCondition());

        humidityVal.setText(data.getFormattedHumidity());
        windVal.setText(data.getFormattedWindSpeed());
        sourceVal.setText(data.getProviderName());

        if (data.isMock()) {
            statusVal.setText("Offline Demo");
            sourceVal.setText("Mock");
            liveBadge.setText("Offline demo");
            liveBadge.setForeground(new Color(0x02, 0x84, 0xC7)); // Sky blue
        } else {
            statusVal.setText("Live");
            sourceVal.setText(data.getProviderName());
            liveBadge.setText("Live weather");
            liveBadge.setForeground(UITheme.ACCENT_GREEN);
        }

        displaySmartAlert(data.getAssociatedAlert());
    }

    public void displaySmartAlert(WeatherAlert alert) {
        if (alert != null) {
            alertTitle.setText("[ALERT] " + alert.getTitle());
            alertTitle.setForeground(alert.getSeverity() == WeatherAlert.Severity.CRITICAL ? UITheme.ACCENT_RED : UITheme.ACCENT_AMBER);
            alertDesc.setText("<html>" + alert.getMessage() + "</html>");
            alertDetails.setText("Analysis: " + alert.getDetails() + " (" + alert.getTimestamp() + ")");
            alertCard.setBackground(alert.getSeverity() == WeatherAlert.Severity.CRITICAL ? UITheme.ACCENT_RED_BG : UITheme.ACCENT_AMBER_BG);
            alertCard.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(alert.getSeverity() == WeatherAlert.Severity.CRITICAL ? UITheme.ACCENT_RED : UITheme.ACCENT_AMBER, 1, true),
                    BorderFactory.createEmptyBorder(12, 18, 12, 18)
            ));
            dismissAlertBtn.setVisible(true);
            alertCard.revalidate();
            alertCard.repaint();
        } else {
            clearAlertBanner();
        }
    }

    private void clearAlertBanner() {
        alertTitle.setText("Weather Status: Normal");
        alertTitle.setForeground(UITheme.ACCENT_GREEN);
        alertDesc.setText("<html>No significant weather changes detected.</html>");
        alertDetails.setText("");
        alertCard.setBackground(UITheme.CARD_BG);
        alertCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.CARD_BORDER, 1, true),
                BorderFactory.createEmptyBorder(12, 18, 12, 18)
        ));
        dismissAlertBtn.setVisible(false);
        alertCard.revalidate();
        alertCard.repaint();
    }

    private void toggleAutoRefresh() {
        if (autoRefreshBox.isSelected()) {
            autoRefreshTimer = new Timer(60_000, e -> fetchWeather(searchField.getText()));
            autoRefreshTimer.start();
        } else {
            if (autoRefreshTimer != null) {
                autoRefreshTimer.stop();
                autoRefreshTimer = null;
            }
        }
    }

    private void logTrace(String msg) {
        if (technicalTraceConsumer != null) {
            technicalTraceConsumer.accept(msg);
        }
    }

    private String getGreeting() {
        int hour = LocalTime.now().getHour();
        if (hour < 12) return "Good morning";
        if (hour < 17) return "Good afternoon";
        return "Good evening";
    }

    // ==========================================
    // WEATHERSUBJECT IMPLEMENTATION (OBSERVER)
    // ==========================================

    @Override
    public void registerObserver(WeatherObserver observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    @Override
    public void removeObserver(WeatherObserver observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers(WeatherData weatherData, String providerName, WeatherAlert alert) {
        for (WeatherObserver obs : observers) {
            try {
                obs.onWeatherUpdate(weatherData, providerName, alert);
            } catch (Exception ignored) {}
        }
    }

    @Override
    public void notifyError(String errorMessage) {
        for (WeatherObserver obs : observers) {
            try {
                obs.onError(errorMessage);
            } catch (Exception ignored) {}
        }
    }

    public List<WeatherObserver> getObservers() {
        return new ArrayList<>(observers);
    }

    public void selectSource(int index) {
        if (sourceDropdown != null && index >= 0 && index < sourceDropdown.getItemCount()) {
            sourceDropdown.setSelectedIndex(index);
        }
    }

    public String getStatusText() {
        return statusVal != null ? statusVal.getText() : "";
    }

    public String getSourceText() {
        return sourceVal != null ? sourceVal.getText() : "";
    }

    public String getTempText() {
        return tempHeroLabel != null ? tempHeroLabel.getText() : "";
    }

    public String getLocationText() {
        return locationHeroLabel != null ? locationHeroLabel.getText() : "";
    }

    public String getConditionText() {
        return conditionHeroLabel != null ? conditionHeroLabel.getText() : "";
    }

    public JButton getDismissAlertBtn() {
        return dismissAlertBtn;
    }

    public JPanel getAlertCard() {
        return alertCard;
    }
}
