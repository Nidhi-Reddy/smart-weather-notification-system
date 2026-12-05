import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

/**
 * WeatherAPIProvider is a concrete product in the Factory Method Pattern.
 *
 * It connects to the live WeatherAPI Current Weather REST API and retrieves
 * the native WeatherAPI raw JSON response.
 *
 * Responsibilities:
 * - Network communication using standard Java HttpClient
 * - Secure API key resolution via ApiConfig
 * - HTTP status code error handling
 * - Returning the un-parsed, raw JSON payload in WeatherAPI's distinct schema
 */
public class WeatherAPIProvider implements WeatherProvider {

    private static final String BASE_URL = "https://api.weatherapi.com/v1/current.json";
    private static final Duration TIMEOUT = Duration.ofSeconds(8);

    private final HttpClient httpClient;

    public WeatherAPIProvider() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(TIMEOUT)
                .build();
    }

    @Override
    public String getProviderName() {
        return "WeatherAPI";
    }

    @Override
    public boolean isLive() {
        return true;
    }

    @Override
    public String fetchRawWeather(String location) throws Exception {
        if (location == null || location.trim().isEmpty()) {
            throw new IllegalArgumentException("City name cannot be empty.");
        }

        String apiKey = ApiConfig.getWeatherApiKey();
        if (apiKey == null || apiKey.trim().isEmpty()) {
            throw new IllegalStateException("Live weather service is unavailable.");
        }

        String resolvedLocation = LocationResolver.resolve(location);
        String encodedCity = URLEncoder.encode(resolvedLocation, StandardCharsets.UTF_8);
        String url = String.format("%s?key=%s&q=%s&aqi=no", BASE_URL, apiKey, encodedCity);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(TIMEOUT)
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<String> response;
        try {
            response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (java.net.http.HttpConnectTimeoutException e) {
            throw new Exception("Connection to WeatherAPI timed out. Please check your internet connection.", e);
        } catch (java.io.IOException e) {
            throw new Exception("Network error connecting to WeatherAPI: " + e.getMessage(), e);
        }

        int statusCode = response.statusCode();
        String body = response.body();

        if (statusCode == 200) {
            return body;
        } else if (statusCode == 401 || statusCode == 403) {
            throw new Exception("WeatherAPI key is invalid or unauthorized (HTTP " + statusCode + ").");
        } else if (statusCode == 400 || statusCode == 404) {
            throw new Exception("Location '" + location + "' was not found on WeatherAPI.");
        } else {
            throw new Exception("WeatherAPI returned HTTP error " + statusCode + ": " + body);
        }
    }
}