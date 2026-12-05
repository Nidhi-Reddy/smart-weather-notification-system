/**
 * WeatherSubject is the Subject interface in the Observer Pattern (Behavioral Pattern).
 *
 * Responsibilities:
 * - Manages observer subscriptions (registration and removal).
 * - Broadcasts weather updates, smart alerts, and error events to all registered observers.
 * - Decouples weather fetching and adaptation from UI presentation and side-effects.
 */
public interface WeatherSubject {

    /**
     * Registers an observer to receive weather updates and alerts.
     */
    void registerObserver(WeatherObserver observer);

    /**
     * Removes an existing observer from notifications.
     */
    void removeObserver(WeatherObserver observer);

    /**
     * Broadcasts weather updates and smart alerts to all registered observers.
     *
     * @param weatherData the normalized WeatherData
     * @param providerName the provider name
     * @param alert the smart alert, or null if normal
     */
    void notifyObservers(WeatherData weatherData, String providerName, WeatherAlert alert);

    /**
     * Broadcasts an error event to all registered observers.
     *
     * @param errorMessage descriptive error message
     */
    void notifyError(String errorMessage);
}