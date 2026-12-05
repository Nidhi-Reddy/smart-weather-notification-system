import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * WeatherData is the common, unified application model for weather information.
 *
 * In accordance with clean architecture and the Adapter Pattern:
 * - This class does NOT contain any provider-specific JSON parsing logic.
 * - It represents normalized weather metrics regardless of which external service
 *   (OpenWeather, WeatherAPI, or Mock) supplied the raw data.
 * - Provider-specific formats are converted into this model by their respective Adapters.
 */
public class WeatherData {

    private final String city;
    private final String country;
    private final double temperature;
    private final double feelsLike;
    private final int humidity;
    private final String condition;
    private final double windSpeed; // Normalized to meters per second (m/s)
    private final String providerName;
    private final String timestamp;
    private final boolean isMock;
    private WeatherAlert associatedAlert;

    public WeatherData(String city, String country, double temperature, double feelsLike,
                       int humidity, String condition, double windSpeed,
                       String providerName, boolean isMock) {
        this.city = (city == null || city.trim().isEmpty()) ? "Unknown City" : city.trim();
        this.country = (country == null || country.trim().isEmpty()) ? "" : country.trim();
        this.temperature = temperature;
        this.feelsLike = feelsLike;
        this.humidity = Math.max(0, Math.min(100, humidity));
        this.condition = (condition == null || condition.trim().isEmpty()) ? "Clear" : condition.trim();
        this.windSpeed = Math.max(0.0, windSpeed);
        this.providerName = (providerName == null) ? "Unknown Provider" : providerName.trim();
        this.isMock = isMock;
        this.timestamp = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
    }

    /**
     * Backward-compatible convenience constructor.
     */
    public WeatherData(String city, double temperature, int humidity, String condition) {
        this(city, "", temperature, temperature, humidity, condition, 0.0, "WeatherProvider", false);
    }

    public String getCity() { return city; }
    public String getCountry() { return country; }
    public double getTemperature() { return temperature; }
    public double getFeelsLike() { return feelsLike; }
    public int getHumidity() { return humidity; }
    public String getCondition() { return condition; }
    public double getWindSpeed() { return windSpeed; }
    public String getProviderName() { return providerName; }
    public String getTimestamp() { return timestamp; }
    public boolean isMock() { return isMock; }

    public WeatherAlert getAssociatedAlert() { return associatedAlert; }
    public void setAssociatedAlert(WeatherAlert alert) { this.associatedAlert = alert; }

    public String getFormattedLocation() {
        if (country == null || country.trim().isEmpty()) {
            return city;
        }
        String c = country.trim();
        if ("India".equalsIgnoreCase(c)) {
            c = "IN";
        } else if ("United States of America".equalsIgnoreCase(c) || "United States".equalsIgnoreCase(c) || "USA".equalsIgnoreCase(c)) {
            c = "US";
        } else if ("United Kingdom".equalsIgnoreCase(c) || "UK".equalsIgnoreCase(c)) {
            c = "GB";
        } else if ("Japan".equalsIgnoreCase(c)) {
            c = "JP";
        }
        return city + ", " + c;
    }

    public String getFormattedTemperature() {
        return String.format("%.1f C", temperature);
    }

    public String getFormattedFeelsLike() {
        return String.format("%.1f C", feelsLike);
    }

    public String getFormattedHumidity() {
        return humidity + "%";
    }

    public String getFormattedWindSpeed() {
        return String.format("%.1f m/s", windSpeed);
    }

    @Override
    public String toString() {
        return String.format("Weather in %s | Temp: %.1f C (Feels like: %.1f C) | Humidity: %d%% | Wind: %.1f m/s | Condition: %s [%s%s]",
                getFormattedLocation(), temperature, feelsLike, humidity, windSpeed, condition,
                providerName, (isMock ? " - OFFLINE MOCK" : " - LIVE"));
    }
}