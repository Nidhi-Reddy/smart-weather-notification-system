import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

/**
 * OpenWeatherProvider is a concrete product in the Factory Method Pattern.
 *
 * It connects to the live OpenWeather Current Weather REST API and retrieves
 * the native OpenWeather raw JSON response.
 *
 * Responsibilities:
 * - Network communication using standard Java HttpClient
 * - Secure API key resolution via ApiConfig
 * - HTTP status code error handling
 * - Returning the un-parsed, raw JSON payload
 */
public class OpenWeatherProvider implements WeatherProvider {

    private static final String BASE_URL = "https://api.openweathermap.org/data/2.5/weather";
    private static final Duration TIMEOUT = Duration.ofSeconds(8);

    private final HttpClient httpClient;

    public OpenWeatherProvider() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(TIMEOUT)
                .build();
    }

    @Override
    public String getProviderName() {
        return "OpenWeather";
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

        String apiKey = ApiConfig.getOpenWeatherKey();
        if (apiKey == null || apiKey.trim().isEmpty()) {
            throw new IllegalStateException("Live weather service is unavailable.");
        }

        String resolvedLocation = LocationResolver.resolve(location);
        String encodedCity = URLEncoder.encode(resolvedLocation, StandardCharsets.UTF_8);
        String url = String.format("%s?q=%s&appid=%s&units=metric", BASE_URL, encodedCity, apiKey);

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
            throw new Exception("Connection to OpenWeather timed out. Please check your internet connection.", e);
        } catch (java.io.IOException e) {
            throw new Exception("Network error connecting to OpenWeather: " + e.getMessage(), e);
        }

        int statusCode = response.statusCode();
        String body = response.body();

        if (statusCode == 200) {
            return body;
        } else if (statusCode == 401) {
            throw new Exception("OpenWeather API key is invalid or unauthorized (HTTP 401).");
        } else if (statusCode == 404) {
            throw new Exception("City '" + location + "' was not found on OpenWeather (HTTP 404).");
        } else if (statusCode == 429) {
            throw new Exception("OpenWeather rate limit exceeded (HTTP 429). Please wait a moment.");
        } else {
            throw new Exception("OpenWeather returned HTTP error " + statusCode + ": " + body);
        }
    }
}