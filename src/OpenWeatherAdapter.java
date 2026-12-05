import java.util.List;
import java.util.Map;

/**
 * OpenWeatherAdapter is a Concrete Adapter in the Adapter Pattern.
 *
 * It converts the native OpenWeather JSON response into the unified WeatherData model.
 *
 * OpenWeather native response structure:
 * {
 *   "name": "London",
 *   "sys": { "country": "GB" },
 *   "main": {
 *     "temp": 15.2,
 *     "feels_like": 14.8,
 *     "humidity": 76
 *   },
 *   "weather": [
 *     { "description": "scattered clouds", "main": "Clouds" }
 *   ],
 *   "wind": {
 *     "speed": 4.1
 *   }
 * }
 */
public class OpenWeatherAdapter implements WeatherAdapter {

    @Override
    public WeatherData adaptWeatherData(String rawResponse) throws Exception {
        if (rawResponse == null || rawResponse.trim().isEmpty()) {
            throw new IllegalArgumentException("Empty response received from OpenWeather.");
        }

        Map<String, Object> root = SimpleJsonParser.parse(rawResponse);

        // 1. Extract City & Country
        String city = extractString(root, "name", "Unknown City");
        String country = "";
        Object sysObj = root.get("sys");
        if (sysObj instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, Object> sys = (Map<String, Object>) sysObj;
            country = extractString(sys, "country", "");
        }

        // 2. Extract Main metrics (temperature, feels_like, humidity)
        double temp = 0.0;
        double feelsLike = 0.0;
        int humidity = 0;

        Object mainObj = root.get("main");
        if (mainObj instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, Object> main = (Map<String, Object>) mainObj;
            temp = extractDouble(main, "temp", 0.0);
            feelsLike = extractDouble(main, "feels_like", temp);
            humidity = extractInt(main, "humidity", 0);
        }

        // 3. Extract Condition from weather array: weather[0].description
        String condition = "Clear";
        Object weatherObj = root.get("weather");
        if (weatherObj instanceof List) {
            @SuppressWarnings("unchecked")
            List<Object> weatherList = (List<Object>) weatherObj;
            if (!weatherList.isEmpty() && weatherList.get(0) instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<String, Object> firstWeather = (Map<String, Object>) weatherList.get(0);
                String desc = extractString(firstWeather, "description", null);
                if (desc == null) {
                    desc = extractString(firstWeather, "main", "Clear");
                }
                condition = capitalize(desc);
            }
        }

        // 4. Extract Wind Speed
        double windSpeed = 0.0;
        Object windObj = root.get("wind");
        if (windObj instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, Object> wind = (Map<String, Object>) windObj;
            windSpeed = extractDouble(wind, "speed", 0.0);
        }

        return new WeatherData(city, country, temp, feelsLike, humidity, condition, windSpeed, "OpenWeather", false);
    }

    @Override
    public boolean canHandle(String providerType) {
        return providerType != null &&
                (providerType.equalsIgnoreCase("OpenWeather") ||
                 providerType.equalsIgnoreCase("OpenWeatherProvider") ||
                 providerType.equalsIgnoreCase("OpenWeatherAdapter"));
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

    private String capitalize(String str) {
        if (str == null || str.isEmpty()) return "Clear";
        String[] words = str.split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String w : words) {
            if (!w.isEmpty()) {
                sb.append(Character.toUpperCase(w.charAt(0)));
                if (w.length() > 1) {
                    sb.append(w.substring(1).toLowerCase());
                }
                sb.append(" ");
            }
        }
        return sb.toString().trim();
    }
}