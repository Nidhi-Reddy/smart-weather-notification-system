import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileReader;
import java.io.IOException;
import java.util.Properties;

/**
 * ApiConfig securely and invisibly manages API credentials for live weather providers.
 *
 * Credentials are developer configuration, NOT user input.
 * Priority of discovery:
 * 1. Environment variables (OPENWEATHER_API_KEY, WEATHERAPI_KEY)
 * 2. Local .env file (KEY=VALUE format, automatically gitignored)
 * 3. Local weather_config.properties file (gitignored)
 * 4. System properties (-Dopenweather.api.key=..., -Dweatherapi.key=...)
 *
 * Keys are NEVER hardcoded in source code, NEVER displayed to users in the UI,
 * and NEVER printed into logs.
 */
public class ApiConfig {

    private static final String CONFIG_FILE = "weather_config.properties";
    private static final String ENV_FILE = ".env";

    private static final Properties localProperties = new Properties();

    static {
        loadConfig();
    }

    private static void loadConfig() {
        // 1. Read .env file if present
        File envFile = new File(ENV_FILE);
        if (envFile.exists() && envFile.isFile()) {
            try (BufferedReader reader = new BufferedReader(new FileReader(envFile))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    line = line.trim();
                    if (line.isEmpty() || line.startsWith("#")) continue;
                    if (line.startsWith("export ")) {
                        line = line.substring(7).trim();
                    }
                    int eq = line.indexOf('=');
                    if (eq > 0) {
                        String k = line.substring(0, eq).trim();
                        String v = line.substring(eq + 1).trim();
                        if ((v.startsWith("\"") && v.endsWith("\"")) || (v.startsWith("'") && v.endsWith("'"))) {
                            v = v.substring(1, v.length() - 1);
                        }
                        localProperties.put(k, v);
                    }
                }
            } catch (IOException ignored) {
                // Silently ignore
            }
        }

        // 2. Read weather_config.properties if present
        File propFile = new File(CONFIG_FILE);
        if (propFile.exists() && propFile.isFile()) {
            try (FileInputStream in = new FileInputStream(propFile)) {
                localProperties.load(in);
            } catch (IOException ignored) {
                // Silently ignore
            }
        }
    }

    /**
     * Resolves the OpenWeather API key automatically without user intervention.
     */
    public static String getOpenWeatherKey() {
        String env = System.getenv("OPENWEATHER_API_KEY");
        if (env != null && !env.trim().isEmpty()) {
            return env.trim();
        }
        String prop = localProperties.getProperty("OPENWEATHER_API_KEY");
        if (prop != null && !prop.trim().isEmpty()) {
            return prop.trim();
        }
        String sysProp = System.getProperty("openweather.api.key");
        if (sysProp != null && !sysProp.trim().isEmpty()) {
            return sysProp.trim();
        }
        return null;
    }

    /**
     * Resolves the WeatherAPI key automatically without user intervention.
     */
    public static String getWeatherApiKey() {
        String env = System.getenv("WEATHERAPI_KEY");
        if (env != null && !env.trim().isEmpty()) {
            return env.trim();
        }
        String prop = localProperties.getProperty("WEATHERAPI_KEY");
        if (prop != null && !prop.trim().isEmpty()) {
            return prop.trim();
        }
        String sysProp = System.getProperty("weatherapi.key");
        if (sysProp != null && !sysProp.trim().isEmpty()) {
            return sysProp.trim();
        }
        return null;
    }

    public static boolean hasOpenWeatherKey() {
        String key = getOpenWeatherKey();
        return key != null && !key.trim().isEmpty();
    }

    public static boolean hasWeatherApiKey() {
        String key = getWeatherApiKey();
        return key != null && !key.trim().isEmpty();
    }

    public static boolean hasLiveService() {
        return hasOpenWeatherKey() || hasWeatherApiKey();
    }

    /**
     * Determines which live provider is ready to be used automatically.
     * Returns "OpenWeather" if configured, otherwise "WeatherAPI" if configured,
     * or null if no live provider is configured.
     */
    public static String getAutomaticProvider() {
        if (hasOpenWeatherKey()) {
            return "OpenWeather";
        } else if (hasWeatherApiKey()) {
            return "WeatherAPI";
        }
        return null;
    }

    /**
     * Safely masks an API key so secrets are never exposed in logs or diagnostics.
     */
    public static String maskKey(String key) {
        if (key == null || key.trim().isEmpty()) {
            return "[Not Configured]";
        }
        String trimmed = key.trim();
        if (trimmed.length() <= 4) {
            return "****";
        }
        String start = trimmed.substring(0, 2);
        String end = trimmed.substring(trimmed.length() - 2);
        return start + "****" + end;
    }
}
