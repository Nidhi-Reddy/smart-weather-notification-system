import java.util.Map;

/**
 * MockWeatherAdapter is a Concrete Adapter in the Adapter Pattern.
 *
 * It converts the distinct mock/simulation JSON response into the unified WeatherData model.
 *
 * Mock format structure:
 * {
 *   "city_name": "Delhi",
 *   "country_code": "IN",
 *   "temperature_c": 24.0,
 *   "feels_like": 22.5,
 *   "humid_percent": 60,
 *   "weather_desc": "Rainy",
 *   "wind_speed_mps": 3.6
 * }
 */
public class MockWeatherAdapter implements WeatherAdapter {

    @Override
    public WeatherData adaptWeatherData(String rawResponse) throws Exception {
        if (rawResponse == null || rawResponse.trim().isEmpty()) {
            throw new IllegalArgumentException("Empty response received from Mock provider.");
        }

        Map<String, Object> root = SimpleJsonParser.parse(rawResponse);

        String city = extractString(root, "city_name", "Delhi");
        String country = extractString(root, "country_code", "SIM");
        double temp = extractDouble(root, "temperature_c", 25.0);
        double feelsLike = extractDouble(root, "feels_like", temp);
        int humidity = extractInt(root, "humid_percent", 50);
        String condition = extractString(root, "weather_desc", "Clear");
        double windSpeed = extractDouble(root, "wind_speed_mps", 4.0);

        return new WeatherData(city, country, temp, feelsLike, humidity, condition, windSpeed, "Mock", true);
    }

    @Override
    public boolean canHandle(String providerType) {
        return providerType != null &&
                (providerType.equalsIgnoreCase("Mock") ||
                 providerType.equalsIgnoreCase("MockWeatherProvider") ||
                 providerType.equalsIgnoreCase("MockWeatherAdapter"));
    }

    private String extractString(Map<String, Object> map, String key, String defaultVal) {
        Object val = map.get(key);
        if (val instanceof String) {
            return ((String) val).trim();
        }
        return defaultVal;
    }

    private double extractDouble(Map<String, Object> map, String key, double defaultVal) {
        Object val = map.get(key);
        if (val instanceof Number) {
            return ((Number) val).doubleValue();
        }
        return defaultVal;
    }

    private int extractInt(Map<String, Object> map, String key, int defaultVal) {
        Object val = map.get(key);
        if (val instanceof Number) {
            return ((Number) val).intValue();
        }
        return defaultVal;
    }
}