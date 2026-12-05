import java.util.function.Consumer;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/**
 * NotificationObserver is a Concrete Observer in the Observer Pattern.
 *
 * Responsibilities:
 * - Listens for WeatherAlert notifications emitted by WeatherSubject.
 * - Dispatches smart alerts to the dashboard's dedicated in-app notification banner.
 * - Optionally presents a modal notification dialog if the user has explicitly
 *   toggled popup alerts on.
 */
public class NotificationObserver implements WeatherObserver {

    private final Consumer<WeatherAlert> alertBannerConsumer;
    private boolean popupsEnabled = false;

    public NotificationObserver(Consumer<WeatherAlert> alertBannerConsumer, boolean popupsEnabled) {
        this.alertBannerConsumer = alertBannerConsumer;
        this.popupsEnabled = popupsEnabled;
    }

    public NotificationObserver(Consumer<WeatherAlert> alertBannerConsumer) {
        this(alertBannerConsumer, false);
    }

    public void setPopupsEnabled(boolean popupsEnabled) {
        this.popupsEnabled = popupsEnabled;
    }

    public boolean isPopupsEnabled() {
        return popupsEnabled;
    }

    @Override
    public void onWeatherUpdate(WeatherData weatherData, String providerName, WeatherAlert alert) {
        SwingUtilities.invokeLater(() -> {
            // Update the in-app Smart Alert banner/card on the dashboard
            if (alertBannerConsumer != null) {
                alertBannerConsumer.accept(alert);
            }

            // If popups are explicitly enabled and a significant alert occurred, show dialog
            if (popupsEnabled && alert != null) {
                String message = String.format(
                        "SMART WEATHER ALERT%n%n" +
                        "Location: %s%n" +
                        "Provider: %s%n" +
                        "Title: %s%n" +
                        "Details: %s%n" +
                        "Time: %s",
                        weatherData.getFormattedLocation(),
                        providerName,
                        alert.getTitle(),
                        alert.getDetails(),
                        alert.getTimestamp()
                );
                int msgType = (alert.getSeverity() == WeatherAlert.Severity.CRITICAL)
                        ? JOptionPane.WARNING_MESSAGE
                        : JOptionPane.INFORMATION_MESSAGE;

                JOptionPane.showMessageDialog(null, message, "Smart Weather Alert", msgType);
            }
        });
    }

    @Override
    public void onError(String errorMessage) {
        SwingUtilities.invokeLater(() -> {
            if (popupsEnabled) {
                JOptionPane.showMessageDialog(
                        null,
                        "Weather System Notice:\n" + errorMessage,
                        "Weather Notification",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });
    }
}
