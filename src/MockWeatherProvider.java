import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * MockWeatherProvider is a concrete product in the Factory Method Pattern.
 *
 * It provides deterministic offline weather responses for testing, development,
 * and viva presentations without requiring active internet access or API credentials.
 *
 * It returns raw mock JSON conforming to the Mock provider's distinct schema:
 * {
 *   "city_name": "...",
 *   "country_code": "IN",
 *   "temperature_c": ...,
 *   "feels_like": ...,
 *   "humid_percent": ...,
 *   "weather_desc": "...",
 *   "wind_speed_mps": ...
 * }
 */
public class MockWeatherProvider implements WeatherProvider {

    private static final String DATA_FILE = "data/mockweather.json";

    // Simulation toggle to allow demonstrating weather change & alerts offline
    private static int simulationStep = 0;

    @Override
    public String getProviderName() {
        return "Mock";
    }

    @Override
    public boolean isLive() {
        return false;
    }

    /**
     * Cycles to the next simulation state for offline change-detection demonstrations.
     */
    public static void advanceSimulation() {
        simulationStep = (simulationStep + 1) % 4;
    }

    public static void resetSimulation() {
        simulationStep = 0;
    }

    @Override
    public String fetchRawWeather(String location) throws Exception {
        String city = (location == null || location.trim().isEmpty()) ? "Delhi" : location.trim();
        String displayCity = city.contains(",") ? city.substring(0, city.indexOf(',')).trim() : city;

        // If file exists and we are on initial step, read from file
        File file = new File(DATA_FILE);
        if (file.exists() && simulationStep == 0 && (city.equalsIgnoreCase("Delhi") || city.equalsIgnoreCase("Delhi,IN"))) {
            try {
                return new String(Files.readAllBytes(Path.of(DATA_FILE)), StandardCharsets.UTF_8);
            } catch (Exception ignored) {
                // Fall through to dynamic generator
            }
        }

        // Dynamic mock generator based on simulation step
        // Allows testing Sunny -> Stormy -> Heatwave -> Rainy transitions offline
        double temp;
        double feels;
        int humidity;
        String desc;
        double wind;

        switch (simulationStep) {
            case 1:
                // Sudden Severe Thunderstorm (triggers condition change + high wind alert)
                temp = 19.5;
                feels = 17.0;
                humidity = 92;
                desc = "Severe Thunderstorm";
                wind = 14.5;
                break;
            case 2:
                // Heatwave Condition (triggers high temp alert)
                temp = 39.0;
                feels = 43.5;
                humidity = 35;
                desc = "Extreme Heat";
                wind = 3.2;
                break;
            case 3:
                // Heavy Monsoonal Rain (triggers high humidity & condition change)
                temp = 22.0;
                feels = 21.0;
                humidity = 88;
                desc = "Heavy Rain";
                wind = 8.0;
                break;
            case 0:
            default:
                // Calm clear day
                temp = 26.5;
                feels = 27.0;
                humidity = 58;
                desc = "Clear Skies";
                wind = 4.2;
                break;
        }

        return String.format(java.util.Locale.US,
                "{\n" +
                "  \"city_name\": \"%s\",\n" +
                "  \"country_code\": \"SIM\",\n" +
                "  \"temperature_c\": %.1f,\n" +
                "  \"feels_like\": %.1f,\n" +
                "  \"humid_percent\": %d,\n" +
                "  \"weather_desc\": \"%s\",\n" +
                "  \"wind_speed_mps\": %.1f\n" +
                "}",
                displayCity, temp, feels, humidity, desc, wind);
    }
}