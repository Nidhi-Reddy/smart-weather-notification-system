/**
 * WeatherObserver is the Observer interface in the Observer Pattern (Behavioral Pattern).
 *
 * Responsibilities:
 * - Defines the notification contract for all interested subscribers.
 * - Allows different application components (logging, status display, alert banners)
 *   to react to weather data updates and smart alerts independently.
 * - Answers the fundamental Behavioral design question:
 *   "Who should react when weather data/status/alerts are updated?"
 */
public interface WeatherObserver {

    /**
     * Called by the Subject when new weather data (and any associated smart alert) is available.
     *
     * @param weatherData the updated unified WeatherData
     * @param providerName the name of the provider that supplied the data
     * @param alert the smart notification alert, or null if conditions are normal
     */
    void onWeatherUpdate(WeatherData weatherData, String providerName, WeatherAlert alert);

    /**
     * Backward-compatible overload without alert.
     */
    default void update(WeatherData weatherData, String providerName) {
        onWeatherUpdate(weatherData, providerName, null);
    }

    /**
     * Called by the Subject when an error occurs during weather processing.
     *
     * @param errorMessage descriptive error message
     */
    default void onError(String errorMessage) {}
}
