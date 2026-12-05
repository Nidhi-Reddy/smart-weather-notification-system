import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

/**
 * LogObserver is a Concrete Observer in the Observer Pattern.
 *
 * It records formatted runtime trace events and pattern execution milestones
 * into the activity log text area on the dashboard.
 */
public class LogObserver implements WeatherObserver {

    private final JTextArea logArea;

    public LogObserver(JTextArea logArea) {
        this.logArea = logArea;
    }

    @Override
    public void onWeatherUpdate(WeatherData weatherData, String providerName, WeatherAlert alert) {
        if (logArea == null) return;

        String time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("[%s] [OBSERVER-LOG] Received update from %s:%n", time, providerName));
        sb.append(String.format("       Location: %s | Temp: %s | Humidity: %s | Wind: %s | Condition: %s%n",
                weatherData.getFormattedLocation(),
                weatherData.getFormattedTemperature(),
                weatherData.getFormattedHumidity(),
                weatherData.getFormattedWindSpeed(),
                weatherData.getCondition()));

        if (alert != null) {
            sb.append(String.format("       >>> SMART ALERT DISPATCHED: [%s] %s - %s (%s)%n",
                    alert.getSeverity(), alert.getTitle(), alert.getMessage(), alert.getDetails()));
        }

        SwingUtilities.invokeLater(() -> {
            logArea.append(sb.toString());
            logArea.setCaretPosition(logArea.getDocument().getLength());
        });
    }

    @Override
    public void onError(String errorMessage) {
        if (logArea == null) return;
        String time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        String entry = String.format("[%s] [OBSERVER-LOG] [ERROR] %s%n", time, errorMessage);
        SwingUtilities.invokeLater(() -> {
            logArea.append(entry);
            logArea.setCaretPosition(logArea.getDocument().getLength());
        });
    }
}