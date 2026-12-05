import java.util.HashMap;
import java.util.Map;

/**
 * WeatherChangeDetector provides intelligent weather-change and threshold alert detection.
 *
 * This powers the "SMART" aspect of the Smart Weather Notification System.
 * It maintains the previous successful WeatherData readings per location, and
 * detects meaningful weather changes and threshold alerts:
 * - Condition transitions (e.g. Clear -> Rain, Sunny -> Thunderstorm)
 * - Rapid temperature shifts (>= 3.0 C change)
 * - Excessive humidity (> 85%)
 * - Gale/strong winds (>= 12.0 m/s)
 * - Extreme temperatures (>= 38 C or <= 5 C)
 */
public class WeatherChangeDetector {

    // Historical readings keyed by normalized city name
    private static final Map<String, WeatherData> history = new HashMap<>();

    // Configurable sensitivity thresholds
    public static final double TEMP_CHANGE_THRESHOLD = 3.0; // C
    public static final int HIGH_HUMIDITY_THRESHOLD = 85;   // %
    public static final double HIGH_WIND_THRESHOLD = 12.0;  // m/s
    public static final double EXTREME_HEAT_THRESHOLD = 38.0; // C
    public static final double EXTREME_COLD_THRESHOLD = 5.0;  // C

    /**
     * Evaluates current weather data against historical readings for the same city,
     * detecting any meaningful changes or alerts.
     *
     * @param current the newly retrieved WeatherData
     * @return a WeatherAlert if a significant change or threshold alert is detected, or null if normal
     */
    public static WeatherAlert evaluate(WeatherData current) {
        if (current == null) return null;

        String key = current.getCity().toLowerCase().trim();
        WeatherData previous = history.get(key);

        // Update history with the latest reading
        history.put(key, current);

        // 1. If previous reading exists for this city, check delta changes
        if (previous != null) {
            ConditionCategory prevCat = normalizeCategory(previous.getCondition());
            ConditionCategory currCat = normalizeCategory(current.getCondition());

            // Check meaningful condition category change (e.g., Clear -> Rain, Cloudy -> Thunderstorm)
            // Does NOT trigger if both remain in the same category (e.g. Overcast Clouds -> Cloudy)
            if (prevCat != currCat) {
                boolean isStorm = currCat == ConditionCategory.THUNDERSTORM;
                WeatherAlert.Severity severity = isStorm ? WeatherAlert.Severity.CRITICAL : WeatherAlert.Severity.WARNING;

                return new WeatherAlert(
                        WeatherAlert.AlertType.CONDITION_CHANGE,
                        severity,
                        "Weather Condition Changed",
                        String.format("Weather shifted from %s to %s in %s",
                                previous.getCondition(), current.getCondition(), current.getFormattedLocation()),
                        String.format("%s -> %s (Temp: %.1f C)",
                                previous.getCondition(), current.getCondition(), current.getTemperature())
                );
            }

            // Check significant temperature jump
            double tempDiff = current.getTemperature() - previous.getTemperature();
            if (Math.abs(tempDiff) >= TEMP_CHANGE_THRESHOLD) {
                String direction = tempDiff > 0 ? "risen" : "dropped";
                return new WeatherAlert(
                        WeatherAlert.AlertType.TEMPERATURE_SPIKE,
                        WeatherAlert.Severity.WARNING,
                        "Significant Temperature Shift",
                        String.format("Temperature has %s by %.1f C in %s",
                                direction, Math.abs(tempDiff), current.getFormattedLocation()),
                        String.format("%.1f C -> %.1f C (Delta: %+.1f C)",
                                previous.getTemperature(), current.getTemperature(), tempDiff)
                );
            }
        }

        // 2. Absolute threshold alert detection (evaluates even on first reading)
        if (current.getWindSpeed() >= HIGH_WIND_THRESHOLD) {
            return new WeatherAlert(
                    WeatherAlert.AlertType.HIGH_WIND,
                    WeatherAlert.Severity.CRITICAL,
                    "High Wind Speed Alert",
                    String.format("Hazardous wind speeds of %.1f m/s detected in %s",
                            current.getWindSpeed(), current.getFormattedLocation()),
                    String.format("Wind speed: %.1f m/s (Threshold: %.1f m/s)",
                            current.getWindSpeed(), HIGH_WIND_THRESHOLD)
            );
        }

        if (current.getTemperature() >= EXTREME_HEAT_THRESHOLD) {
            return new WeatherAlert(
                    WeatherAlert.AlertType.EXTREME_TEMPERATURE,
                    WeatherAlert.Severity.WARNING,
                    "Extreme Heatwave Alert",
                    String.format("Excessive heat of %.1f C detected in %s",
                            current.getTemperature(), current.getFormattedLocation()),
                    String.format("Temperature: %.1f C (Heatwave threshold: %.1f C)",
                            current.getTemperature(), EXTREME_HEAT_THRESHOLD)
            );
        }

        if (current.getTemperature() <= EXTREME_COLD_THRESHOLD) {
            return new WeatherAlert(
                    WeatherAlert.AlertType.EXTREME_TEMPERATURE,
                    WeatherAlert.Severity.WARNING,
                    "Extreme Cold Weather Alert",
                    String.format("Near-freezing temperature of %.1f C detected in %s",
                            current.getTemperature(), current.getFormattedLocation()),
                    String.format("Temperature: %.1f C (Cold threshold: %.1f C)",
                            current.getTemperature(), EXTREME_COLD_THRESHOLD)
            );
        }

        if (current.getHumidity() >= HIGH_HUMIDITY_THRESHOLD) {
            return new WeatherAlert(
                    WeatherAlert.AlertType.HIGH_HUMIDITY,
                    WeatherAlert.Severity.WARNING,
                    "High Humidity Advisory",
                    String.format("Elevated humidity levels of %d%% in %s",
                            current.getHumidity(), current.getFormattedLocation()),
                    String.format("Humidity: %d%% (Advisory threshold: %d%%)",
                            current.getHumidity(), HIGH_HUMIDITY_THRESHOLD)
            );
        }

        return null;
    }

    public static WeatherData getPrevious(String city) {
        if (city == null) return null;
        return history.get(city.toLowerCase().trim());
    }

    public static void clearHistory() {
        history.clear();
    }

    public enum ConditionCategory {
        CLEAR,
        CLOUDY,
        RAIN,
        THUNDERSTORM,
        SNOW,
        FOG,
        OTHER
    }

    public static ConditionCategory normalizeCategory(String condition) {
        if (condition == null || condition.trim().isEmpty()) {
            return ConditionCategory.CLEAR;
        }
        String c = condition.toLowerCase().trim();

        if (c.contains("thunder") || c.contains("storm") || c.contains("lightning") || c.contains("squall") || c.contains("tornado")) {
            return ConditionCategory.THUNDERSTORM;
        }
        if (c.contains("rain") || c.contains("drizzle") || c.contains("shower") || c.contains("torrential")) {
            return ConditionCategory.RAIN;
        }
        if (c.contains("snow") || c.contains("sleet") || c.contains("blizzard") || c.contains("ice") || c.contains("flurr")) {
            return ConditionCategory.SNOW;
        }
        if (c.contains("fog") || c.contains("mist") || c.contains("haze") || c.contains("smoke") || c.contains("dust") || c.contains("sand")) {
            return ConditionCategory.FOG;
        }
        if (c.contains("cloud") || c.contains("overcast")) {
            return ConditionCategory.CLOUDY;
        }
        if (c.contains("sun") || c.contains("clear") || c.contains("fair")) {
            return ConditionCategory.CLEAR;
        }

        return ConditionCategory.OTHER;
    }
}
