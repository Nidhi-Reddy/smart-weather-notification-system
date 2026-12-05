import java.util.Map;

/**
 * WeatherAPIAdapter is a Concrete Adapter in the Adapter Pattern.
 *
 * It converts the native WeatherAPI JSON response into the unified WeatherData model.
 *
 * WeatherAPI native response structure:
 * {
 *   "location": {
 *     "name": "Mumbai",
 *     "country": "India"
 *   },
 *   "current": {
 *     "temp_c": 28.2,
 *     "feelslike_c": 31.0,
 *     "humidity": 85,
 *     "condition": {
 *       "text": "Partly cloudy"
 *     },
 *     "wind_kph": 18.0
 *   }
 * }
 *
 * Note: WeatherAPI provides wind speed in km/h ('wind_kph'), which this adapter
 * converts to m/s (dividing by 3.6) to normalize into the unified application format.
 */
public class WeatherAPIAdapter implements WeatherAdapter {

    @Override
    public WeatherData adaptWeatherData(String rawResponse) throws Exception {
        if (rawResponse == null || rawResponse.trim().isEmpty()) {
            throw new IllegalArgumentException("Empty response received from WeatherAPI.");
        }

        Map<String, Object> root = SimpleJsonParser.parse(rawResponse);

        // 1. Extract Location info
        String city = "Unknown City";
        String country = "";
        Object locObj = root.get("location");
        if (locObj instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, Object> loc = (Map<String, Object>) locObj;
            city = extractString(loc, "name", "Unknown City");
            country = extractString(loc, "country", "");
        }

        // 2. Extract Current conditions & metrics
        double temp = 0.0;
        double feelsLike = 0.0;
        int humidity = 0;
        String condition = "Clear";
        double windSpeedMps = 0.0;

        Object currentObj = root.get("current");
        if (currentObj instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, Object> current = (Map<String, Object>) currentObj;
            temp = extractDouble(current, "temp_c", 0.0);
            feelsLike = extractDouble(current, "feelslike_c", temp);
            humidity = extractInt(current, "humidity", 0);

            // Extract Condition text from nested condition object
            Object condObj = current.get("condition");
            if (condObj instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<String, Object> condMap = (Map<String, Object>) condObj;
                condition = extractString(condMap, "text", "Clear");
            }

            // Wind in km/h converted to m/s
            double windKph = extractDouble(current, "wind_kph", 0.0);
            windSpeedMps = windKph / 3.6;
        }

        return new WeatherData(city, country, temp, feelsLike, humidity, condition, windSpeedMps, "WeatherAPI", false);
    }

    @Override
    public boolean canHandle(String providerType) {
        return providerType != null &&
                (providerType.equalsIgnoreCase("WeatherAPI") ||
                 providerType.equalsIgnoreCase("WeatherAPIProvider") ||
                 providerType.equalsIgnoreCase("WeatherAPIAdapter"));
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