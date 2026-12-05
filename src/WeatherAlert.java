import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * WeatherAlert represents an actionable smart notification detected
 * by analyzing current and historical weather data.
 *
 * It is passed through the Observer Pattern to alert interested components
 * (such as UI notification banners, status bars, and activity logs).
 */
public class WeatherAlert {

    public enum AlertType {
        CONDITION_CHANGE,
        TEMPERATURE_SPIKE,
        HIGH_HUMIDITY,
        HIGH_WIND,
        EXTREME_TEMPERATURE,
        INFO
    }

    public enum Severity {
        INFO,
        WARNING,
        CRITICAL
    }

    private final AlertType alertType;
    private final Severity severity;
    private final String title;
    private final String message;
    private final String details;
    private final String timestamp;

    public WeatherAlert(AlertType alertType, Severity severity, String title, String message, String details) {
        this.alertType = alertType;
        this.severity = severity;
        this.title = title;
        this.message = message;
        this.details = details;
        this.timestamp = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
    }

    public AlertType getAlertType() { return alertType; }
    public Severity getSeverity() { return severity; }
    public String getTitle() { return title; }
    public String getMessage() { return message; }
    public String getDetails() { return details; }
    public String getTimestamp() { return timestamp; }

    @Override
    public String toString() {
        return String.format("[%s] %s: %s (%s) at %s", severity, title, message, details, timestamp);
    }
}
