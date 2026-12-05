import java.util.ArrayList;
import java.util.List;

/**
 * WeatherAdapterManager manages registered WeatherAdapters and resolves
 * the appropriate adapter for a given provider type.
 *
 * This centralizes adapter selection and makes it simple to plug in
 * new adapters for additional weather services.
 */
public class WeatherAdapterManager {

    private static final List<WeatherAdapter> adapters = new ArrayList<>();

    static {
        // Register concrete adapters
        adapters.add(new OpenWeatherAdapter());
        adapters.add(new WeatherAPIAdapter());
        adapters.add(new MockWeatherAdapter());
    }

    /**
     * Resolves the matching adapter capable of handling the specified provider type.
     *
     * @param providerType the provider identifier (e.g., "OpenWeather", "WeatherAPI", "Mock")
     * @return the matching WeatherAdapter, or null if none registered
     */
    public static WeatherAdapter getAdapter(String providerType) {
        if (providerType == null) return null;
        for (WeatherAdapter adapter : adapters) {
            if (adapter.canHandle(providerType)) {
                return adapter;
            }
        }
        return null;
    }

    /**
     * Registers a new or custom adapter.
     */
    public static void registerAdapter(WeatherAdapter adapter) {
        if (adapter != null && !adapters.contains(adapter)) {
            adapters.add(adapter);
        }
    }

    /**
     * Convenient pipeline method to adapt raw provider data directly.
     *
     * @param providerType the provider identifier
     * @param rawResponse the raw native response payload from the provider
     * @return normalized WeatherData
     * @throws Exception if no adapter is found or parsing fails
     */
    public static WeatherData adapt(String providerType, String rawResponse) throws Exception {
        WeatherAdapter adapter = getAdapter(providerType);
        if (adapter == null) {
            throw new IllegalArgumentException("No adapter found to handle provider type: " + providerType);
        }
        return adapter.adaptWeatherData(rawResponse);
    }
}
