/**
 * WeatherProvider is the Product interface in the Factory Method Pattern.
 *
 * In accordance with clean separation of concerns:
 * - The provider is strictly responsible for communicating with its source
 *   (e.g., Live OpenWeather API, Live WeatherAPI, or local Mock file/simulation).
 * - It returns the raw native response (e.g. raw JSON string).
 * - It does NOT convert data into WeatherData; that responsibility is delegated
 *   to the corresponding WeatherAdapter (Structural Pattern).
 */
public interface WeatherProvider {

    /**
     * Returns the human-readable display name of this provider.
     */
    String getProviderName();

    /**
     * Fetches raw native weather data from this provider for the specified city/location.
     *
     * @param location the name of the city (e.g., "London", "Chennai")
     * @return the raw native response string (typically JSON)
     * @throws Exception if network failure, invalid key, or retrieval error occurs
     */
    String fetchRawWeather(String location) throws Exception;

    /**
     * Indicates whether this provider connects to a live external network service
     * or operates as an offline simulation.
     */
    boolean isLive();
}