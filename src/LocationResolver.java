import java.util.HashMap;
import java.util.Map;

/**
 * LocationResolver maps popular and ambiguous city queries to explicit
 * City,CountryCode pairs (e.g. "Delhi" -> "Delhi,IN") to eliminate
 * geographic ambiguity across distinct live weather providers.
 *
 * Specific mappings:
 * - Chennai  -> Chennai,IN
 * - Mumbai   -> Mumbai,IN
 * - Delhi    -> Delhi,IN
 * - London   -> London,GB
 * - New York -> New York,US
 * - Tokyo    -> Tokyo,JP
 */
public class LocationResolver {

    private static final Map<String, String> CITY_MAPPINGS = new HashMap<>();

    static {
        CITY_MAPPINGS.put("chennai", "Chennai,IN");
        CITY_MAPPINGS.put("chennai,in", "Chennai,IN");
        CITY_MAPPINGS.put("chennai, in", "Chennai,IN");
        CITY_MAPPINGS.put("chennai, india", "Chennai,IN");

        CITY_MAPPINGS.put("mumbai", "Mumbai,IN");
        CITY_MAPPINGS.put("mumbai,in", "Mumbai,IN");
        CITY_MAPPINGS.put("mumbai, in", "Mumbai,IN");
        CITY_MAPPINGS.put("mumbai, india", "Mumbai,IN");
        CITY_MAPPINGS.put("bombay", "Mumbai,IN");

        CITY_MAPPINGS.put("delhi", "Delhi,IN");
        CITY_MAPPINGS.put("delhi,in", "Delhi,IN");
        CITY_MAPPINGS.put("delhi, in", "Delhi,IN");
        CITY_MAPPINGS.put("delhi, india", "Delhi,IN");
        CITY_MAPPINGS.put("new delhi", "Delhi,IN");

        CITY_MAPPINGS.put("london", "London,GB");
        CITY_MAPPINGS.put("london,gb", "London,GB");
        CITY_MAPPINGS.put("london, gb", "London,GB");
        CITY_MAPPINGS.put("london, uk", "London,GB");
        CITY_MAPPINGS.put("london, united kingdom", "London,GB");

        CITY_MAPPINGS.put("new york", "New York,US");
        CITY_MAPPINGS.put("new york,us", "New York,US");
        CITY_MAPPINGS.put("new york, us", "New York,US");
        CITY_MAPPINGS.put("new york, usa", "New York,US");
        CITY_MAPPINGS.put("nyc", "New York,US");

        CITY_MAPPINGS.put("tokyo", "Tokyo,JP");
        CITY_MAPPINGS.put("tokyo,jp", "Tokyo,JP");
        CITY_MAPPINGS.put("tokyo, jp", "Tokyo,JP");
        CITY_MAPPINGS.put("tokyo, japan", "Tokyo,JP");
    }

    /**
     * Disambiguates a city name query into an explicit city + country code query.
     */
    public static String resolve(String query) {
        if (query == null || query.trim().isEmpty()) {
            return "Chennai,IN";
        }
        String trimmed = query.trim();
        String lower = trimmed.toLowerCase();

        if (CITY_MAPPINGS.containsKey(lower)) {
            return CITY_MAPPINGS.get(lower);
        }

        return trimmed;
    }
}
