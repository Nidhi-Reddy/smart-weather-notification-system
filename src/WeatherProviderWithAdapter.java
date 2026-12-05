/**
 * WeatherProviderWithAdapter demonstrates how the Adapter Pattern (Structural)
 * integrates seamlessly with the Factory Method Pattern (Creational).
 *
 * It wraps a concrete WeatherProvider and its corresponding WeatherAdapter
 * into a single unified fetch-and-adapt pipeline.
 */
public class WeatherProviderWithAdapter {

    private final WeatherProvider provider;
    private final WeatherAdapter adapter;

    public WeatherProviderWithAdapter(WeatherProvider provider, WeatherAdapter adapter) {
        if (provider == null || adapter == null) {
            throw new IllegalArgumentException("Provider and Adapter must not be null.");
        }
        this.provider = provider;
        this.adapter = adapter;
    }

    /**
     * Fetches raw native data using the provider, then adapts it into unified WeatherData.
     *
     * @param location the target city or location
     * @return unified WeatherData
     * @throws Exception if fetching or adaptation fails
     */
    public WeatherData fetchAndAdapt(String location) throws Exception {
        String rawResponse = provider.fetchRawWeather(location);
        return adapter.adaptWeatherData(rawResponse);
    }

    public WeatherProvider getProvider() {
        return provider;
    }

    public WeatherAdapter getAdapter() {
        return adapter;
    }
}
