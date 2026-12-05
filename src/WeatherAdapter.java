/**
 * WeatherAdapter is the Target interface in the Adapter Pattern (Structural Pattern).
 *
 * Responsibilities:
 * - Defines the standard interface required by the application domain.
 * - Converts provider-specific raw response structures (e.g. nested JSON from
 *   OpenWeather, WeatherAPI, or Mock formats) into the unified WeatherData domain model.
 * - Answers the fundamental Structural design question:
 *   "How can different weather-provider response formats be converted into one common application format?"
 */
public interface WeatherAdapter {

    /**
     * Adapts a raw native provider response string into the unified WeatherData model.
     *
     * @param rawResponse the raw native response payload (e.g., JSON string)
     * @return a normalized WeatherData instance
     * @throws Exception if parsing fails or essential data cannot be extracted
     */
    WeatherData adaptWeatherData(String rawResponse) throws Exception;

    /**
     * Determines whether this adapter can process responses from the given provider type.
     *
     * @param providerType the provider type identifier (e.g. "OpenWeather")
     * @return true if this adapter can process that provider's format
     */
    boolean canHandle(String providerType);
}