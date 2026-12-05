/**
 * WeatherProviderFactory is the Creator in the Factory Method Pattern (Creational Pattern).
 *
 * Responsibilities:
 * - Centralizes object creation logic for WeatherProvider products.
 * - Decouples client components from knowing or instantiating concrete provider classes.
 * - Supports automatic selection of the configured live provider.
 * - Answers the fundamental Creational design question:
 *   "What provider object should be created?"
 */
public class WeatherProviderFactory {

    /**
     * Factory Method:
     * Instantiates and returns the concrete WeatherProvider matching the requested type.
     *
     * @param providerType one of "Automatic", "OpenWeather", "WeatherAPI", "Mock" (case-insensitive)
     * @return a concrete WeatherProvider implementation
     * @throws IllegalStateException if "Automatic" is requested but no live credentials are found
     * @throws IllegalArgumentException if the provider type is unknown
     */
    public static WeatherProvider createProvider(String providerType) {
        if (providerType == null || providerType.trim().isEmpty()) {
            throw new IllegalArgumentException("Provider type cannot be null or empty.");
        }

        String normalized = providerType.trim();

        if (normalized.equalsIgnoreCase("Automatic")) {
            String auto = ApiConfig.getAutomaticProvider();
            if (auto == null) {
                throw new IllegalStateException("Live weather service is unavailable.");
            }
            return createProvider(auto);
        } else if (normalized.equalsIgnoreCase("OpenWeather")) {
            return new OpenWeatherProvider();
        } else if (normalized.equalsIgnoreCase("WeatherAPI")) {
            return new WeatherAPIProvider();
        } else if (normalized.equalsIgnoreCase("Mock")) {
            return new MockWeatherProvider();
        } else {
            throw new IllegalArgumentException(
                    "Unknown provider type: '" + providerType + "'. "
                    + "Supported types: Automatic, OpenWeather, WeatherAPI, Mock.");
        }
    }
}