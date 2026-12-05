import javax.swing.JLabel;
import javax.swing.SwingUtilities;

/**
 * StatusBarObserver is a Concrete Observer in the Observer Pattern.
 *
 * It updates the application's status indicators with connection health,
 * current location, temperature, and alert flags.
 */
public class StatusBarObserver implements WeatherObserver {

    private final JLabel statusLabel;
    private final JLabel connectionLabel;

    public StatusBarObserver(JLabel statusLabel, JLabel connectionLabel) {
        this.statusLabel = statusLabel;
        this.connectionLabel = connectionLabel;
    }

    public StatusBarObserver(JLabel statusLabel) {
        this(statusLabel, null);
    }

    @Override
    public void onWeatherUpdate(WeatherData weatherData, String providerName, WeatherAlert alert) {
        SwingUtilities.invokeLater(() -> {
            if (statusLabel != null) {
                if (weatherData.isMock()) {
                    statusLabel.setText("Offline Demo");
                } else {
                    statusLabel.setText("Live");
                }
            }

            if (connectionLabel != null) {
                if (weatherData.isMock()) {
                    connectionLabel.setText("Offline demo");
                    connectionLabel.setForeground(new java.awt.Color(0x02, 0x84, 0xC7));
                } else {
                    connectionLabel.setText("Live weather");
                    connectionLabel.setForeground(new java.awt.Color(0x05, 0x96, 0x69));
                }
            }
        });
    }

    @Override
    public void onError(String errorMessage) {
        SwingUtilities.invokeLater(() -> {
            if (statusLabel != null) {
                statusLabel.setText("Unable to update");
            }
            if (connectionLabel != null) {
                connectionLabel.setText("Unable to update");
                connectionLabel.setForeground(new java.awt.Color(0xDC, 0x26, 0x26));
            }
        });
    }
}