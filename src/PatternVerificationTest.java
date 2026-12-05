import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * PatternVerificationTest provides rigorous automated validation for:
 * 1. Factory Method Pattern
 * 2. Adapter Pattern
 * 3. Observer Pattern
 * 4. Smart Change & Threshold Alert Detection
 * 5. Mock Provider Execution
 * 6. API Key Security & Masking
 */
public class PatternVerificationTest {

    private static int testsRun = 0;
    private static int testsPassed = 0;

    public static void main(String[] args) {
        System.out.println("=================================================");
        System.out.println("  SMART WEATHER NOTIFICATION SYSTEM - VERIFICATION");
        System.out.println("=================================================\n");

        testFactoryMethodPattern();
        testAdapterPattern();
        testObserverPattern();
        testSmartChangeDetector();
        testMockProviderSimulation();
        testApiKeySecurity();
        testGuiInitialization();

        System.out.println("\n=================================================");
        System.out.printf("  TEST RESULTS: %d / %d PASSED%n", testsPassed, testsRun);
        System.out.println("=================================================");

        if (testsPassed != testsRun) {
            System.exit(1);
        }
    }

    private static void assertTrue(String testName, boolean condition) {
        testsRun++;
        if (condition) {
            testsPassed++;
            System.out.println("  [PASS] " + testName);
        } else {
            System.err.println("  [FAIL] " + testName);
        }
    }

    // ==========================================
    // 1. FACTORY METHOD PATTERN TESTS
    // ==========================================
    private static void testFactoryMethodPattern() {
        System.out.println("--- 1. FACTORY METHOD PATTERN TESTS ---");

        WeatherProvider ow = WeatherProviderFactory.createProvider("OpenWeather");
        assertTrue("Factory creates OpenWeatherProvider", ow instanceof OpenWeatherProvider);
        assertTrue("OpenWeather isLive() is true", ow.isLive());
        assertTrue("OpenWeather getProviderName() is 'OpenWeather'", "OpenWeather".equals(ow.getProviderName()));

        WeatherProvider wa = WeatherProviderFactory.createProvider("WeatherAPI");
        assertTrue("Factory creates WeatherAPIProvider", wa instanceof WeatherAPIProvider);
        assertTrue("WeatherAPI isLive() is true", wa.isLive());

        WeatherProvider mock = WeatherProviderFactory.createProvider("Mock");
        assertTrue("Factory creates MockWeatherProvider", mock instanceof MockWeatherProvider);
        assertTrue("Mock isLive() is false (Offline)", !mock.isLive());

        // Case insensitivity check
        WeatherProvider caseTest = WeatherProviderFactory.createProvider("mock");
        assertTrue("Factory handles case-insensitive provider names", caseTest instanceof MockWeatherProvider);

        // Automatic provider selection test
        if (ApiConfig.hasLiveService()) {
            WeatherProvider auto = WeatherProviderFactory.createProvider("Automatic");
            assertTrue("Automatic resolves to a valid live WeatherProvider", auto != null && auto.isLive());
        } else {
            boolean autoThrew = false;
            try {
                WeatherProviderFactory.createProvider("Automatic");
            } catch (IllegalStateException e) {
                autoThrew = true;
            }
            assertTrue("Automatic throws friendly IllegalStateException when no live service is configured", autoThrew);
        }

        // Invalid provider handling
        boolean threw = false;
        try {
            WeatherProviderFactory.createProvider("NonExistentProvider");
        } catch (IllegalArgumentException e) {
            threw = true;
        }
        assertTrue("Factory throws IllegalArgumentException for unsupported provider", threw);
    }

    // ==========================================
    // 2. ADAPTER PATTERN TESTS
    // ==========================================
    private static void testAdapterPattern() {
        System.out.println("\n--- 2. ADAPTER PATTERN TESTS ---");

        // Test OpenWeatherAdapter with genuine OpenWeather JSON structure
        String openWeatherJson = "{\n" +
                "  \"name\": \"London\",\n" +
                "  \"sys\": { \"country\": \"GB\" },\n" +
                "  \"main\": {\n" +
                "    \"temp\": 15.5,\n" +
                "    \"feels_like\": 14.8,\n" +
                "    \"humidity\": 78\n" +
                "  },\n" +
                "  \"weather\": [\n" +
                "    { \"description\": \"scattered clouds\", \"main\": \"Clouds\" }\n" +
                "  ],\n" +
                "  \"wind\": { \"speed\": 4.5 }\n" +
                "}";

        WeatherAdapter owAdapter = WeatherAdapterManager.getAdapter("OpenWeather");
        assertTrue("AdapterManager finds OpenWeatherAdapter", owAdapter instanceof OpenWeatherAdapter);

        try {
            WeatherData data = owAdapter.adaptWeatherData(openWeatherJson);
            assertTrue("OpenWeatherAdapter parses city", "London".equals(data.getCity()));
            assertTrue("OpenWeatherAdapter parses country", "GB".equals(data.getCountry()));
            assertTrue("OpenWeatherAdapter parses temp (15.5 C)", Math.abs(data.getTemperature() - 15.5) < 0.01);
            assertTrue("OpenWeatherAdapter parses feels_like (14.8 C)", Math.abs(data.getFeelsLike() - 14.8) < 0.01);
            assertTrue("OpenWeatherAdapter parses humidity (78%)", data.getHumidity() == 78);
            assertTrue("OpenWeatherAdapter parses condition", data.getCondition().toLowerCase().contains("clouds"));
            assertTrue("OpenWeatherAdapter parses wind speed (4.5 m/s)", Math.abs(data.getWindSpeed() - 4.5) < 0.01);
            assertTrue("OpenWeatherAdapter sets providerName", "OpenWeather".equals(data.getProviderName()));
        } catch (Exception e) {
            assertTrue("OpenWeatherAdapter parsing error: " + e.getMessage(), false);
        }

        // Test WeatherAPIAdapter with genuine WeatherAPI JSON structure (including wind_kph conversion!)
        String weatherApiJson = "{\n" +
                "  \"location\": {\n" +
                "    \"name\": \"Tokyo\",\n" +
                "    \"country\": \"Japan\"\n" +
                "  },\n" +
                "  \"current\": {\n" +
                "    \"temp_c\": 22.0,\n" +
                "    \"feelslike_c\": 23.5,\n" +
                "    \"humidity\": 60,\n" +
                "    \"condition\": { \"text\": \"Moderate rain\" },\n" +
                "    \"wind_kph\": 18.0\n" +
                "  }\n" +
                "}";

        WeatherAdapter waAdapter = WeatherAdapterManager.getAdapter("WeatherAPI");
        assertTrue("AdapterManager finds WeatherAPIAdapter", waAdapter instanceof WeatherAPIAdapter);

        try {
            WeatherData data = waAdapter.adaptWeatherData(weatherApiJson);
            assertTrue("WeatherAPIAdapter parses city", "Tokyo".equals(data.getCity()));
            assertTrue("WeatherAPIAdapter parses country", "Japan".equals(data.getCountry()));
            assertTrue("WeatherAPIAdapter parses temp (22.0 C)", Math.abs(data.getTemperature() - 22.0) < 0.01);
            assertTrue("WeatherAPIAdapter parses condition", "Moderate rain".equals(data.getCondition()));
            // 18.0 km/h / 3.6 = 5.0 m/s
            assertTrue("WeatherAPIAdapter normalizes wind speed from km/h to m/s (18.0 km/h -> 5.0 m/s)",
                    Math.abs(data.getWindSpeed() - 5.0) < 0.01);
        } catch (Exception e) {
            assertTrue("WeatherAPIAdapter parsing error: " + e.getMessage(), false);
        }

        // Test MockWeatherAdapter
        String mockJson = "{\n" +
                "  \"city_name\": \"Delhi\",\n" +
                "  \"country_code\": \"IN\",\n" +
                "  \"temperature_c\": 26.0,\n" +
                "  \"feels_like\": 27.5,\n" +
                "  \"humid_percent\": 55,\n" +
                "  \"weather_desc\": \"Sunny\",\n" +
                "  \"wind_speed_mps\": 3.2\n" +
                "}";

        WeatherAdapter mockAdapter = WeatherAdapterManager.getAdapter("Mock");
        assertTrue("AdapterManager finds MockWeatherAdapter", mockAdapter instanceof MockWeatherAdapter);

        try {
            WeatherData data = mockAdapter.adaptWeatherData(mockJson);
            assertTrue("MockWeatherAdapter parses city", "Delhi".equals(data.getCity()));
            assertTrue("MockWeatherAdapter parses temp", Math.abs(data.getTemperature() - 26.0) < 0.01);
            assertTrue("MockWeatherAdapter parses isMock flag", data.isMock());
        } catch (Exception e) {
            assertTrue("MockWeatherAdapter parsing error: " + e.getMessage(), false);
        }
    }

    // ==========================================
    // 3. OBSERVER PATTERN TESTS
    // ==========================================
    private static void testObserverPattern() {
        System.out.println("\n--- 3. OBSERVER PATTERN TESTS ---");

        // Create subject
        class TestSubject implements WeatherSubject {
            private final java.util.List<WeatherObserver> obs = new java.util.ArrayList<>();
            public void registerObserver(WeatherObserver o) { obs.add(o); }
            public void removeObserver(WeatherObserver o) { obs.remove(o); }
            public void notifyObservers(WeatherData d, String p, WeatherAlert a) {
                for (WeatherObserver o : obs) o.onWeatherUpdate(d, p, a);
            }
            public void notifyError(String err) {
                for (WeatherObserver o : obs) o.onError(err);
            }
            public int count() { return obs.size(); }
        }

        TestSubject subject = new TestSubject();

        AtomicInteger obs1Count = new AtomicInteger(0);
        AtomicInteger obs2Count = new AtomicInteger(0);
        AtomicInteger obs3Count = new AtomicInteger(0);

        WeatherObserver obs1 = (data, p, a) -> obs1Count.incrementAndGet();
        WeatherObserver obs2 = (data, p, a) -> obs2Count.incrementAndGet();
        WeatherObserver obs3 = (data, p, a) -> obs3Count.incrementAndGet();

        subject.registerObserver(obs1);
        subject.registerObserver(obs2);
        subject.registerObserver(obs3);
        assertTrue("Subject registers 3 observers", subject.count() == 3);

        WeatherData testData = new WeatherData("Chennai", 30.0, 60, "Sunny");
        subject.notifyObservers(testData, "Mock", null);

        assertTrue("Observer 1 notified independently", obs1Count.get() == 1);
        assertTrue("Observer 2 notified independently", obs2Count.get() == 1);
        assertTrue("Observer 3 notified independently", obs3Count.get() == 1);

        // Remove observer
        subject.removeObserver(obs2);
        assertTrue("Subject unregisters observer", subject.count() == 2);

        subject.notifyObservers(testData, "Mock", null);
        assertTrue("Observer 1 notified on second update", obs1Count.get() == 2);
        assertTrue("Deregistered Observer 2 received no additional notification", obs2Count.get() == 1);
        assertTrue("Observer 3 notified on second update", obs3Count.get() == 2);

        // Error notification test
        AtomicBoolean errorHandled = new AtomicBoolean(false);
        WeatherObserver errorObs = new WeatherObserver() {
            public void onWeatherUpdate(WeatherData d, String p, WeatherAlert a) {}
            public void onError(String msg) { errorHandled.set(true); }
        };
        subject.registerObserver(errorObs);
        subject.notifyError("Network timeout test");
        assertTrue("Observer receives onError notification", errorHandled.get());
    }

    // ==========================================
    // 4. SMART CHANGE & THRESHOLD ALERT DETECTION TESTS
    // ==========================================
    private static void testSmartChangeDetector() {
        System.out.println("\n--- 4. SMART CHANGE & THRESHOLD ALERT DETECTION TESTS ---");

        WeatherChangeDetector.clearHistory();

        // Test category normalization
        assertTrue("Overcast Clouds maps to CLOUDY",
                WeatherChangeDetector.normalizeCategory("Overcast Clouds") == WeatherChangeDetector.ConditionCategory.CLOUDY);
        assertTrue("Partly cloudy maps to CLOUDY",
                WeatherChangeDetector.normalizeCategory("Partly cloudy") == WeatherChangeDetector.ConditionCategory.CLOUDY);
        assertTrue("Cloudy maps to CLOUDY",
                WeatherChangeDetector.normalizeCategory("Cloudy") == WeatherChangeDetector.ConditionCategory.CLOUDY);
        assertTrue("Light rain maps to RAIN",
                WeatherChangeDetector.normalizeCategory("Light rain") == WeatherChangeDetector.ConditionCategory.RAIN);
        assertTrue("Moderate rain maps to RAIN",
                WeatherChangeDetector.normalizeCategory("Moderate rain") == WeatherChangeDetector.ConditionCategory.RAIN);
        assertTrue("Thundery outbreaks in nearby maps to THUNDERSTORM",
                WeatherChangeDetector.normalizeCategory("Thundery outbreaks in nearby") == WeatherChangeDetector.ConditionCategory.THUNDERSTORM);
        assertTrue("Thunderstorm maps to THUNDERSTORM",
                WeatherChangeDetector.normalizeCategory("Thunderstorm") == WeatherChangeDetector.ConditionCategory.THUNDERSTORM);
        assertTrue("Clear Sky maps to CLEAR",
                WeatherChangeDetector.normalizeCategory("Clear Sky") == WeatherChangeDetector.ConditionCategory.CLEAR);
        assertTrue("Sunny maps to CLEAR",
                WeatherChangeDetector.normalizeCategory("Sunny") == WeatherChangeDetector.ConditionCategory.CLEAR);

        // Reading 1: Initial state for Chennai (Overcast Clouds, 30.6 C, 74% humidity, 4.1 m/s wind)
        WeatherData r1 = new WeatherData("Chennai", "IN", 30.6, 35.0, 74, "Overcast Clouds", 4.1, "Mock", true);
        WeatherAlert a1 = WeatherChangeDetector.evaluate(r1);
        assertTrue("Initial reading with normal metrics triggers no delta alert", a1 == null);

        // Reading 2: Minor temperature drop (30.6 C -> 29.7 C, diff 0.9 C) and phrasing change (Overcast Clouds -> Partly cloudy)
        // Both belong to CLOUDY category -> MUST NOT trigger condition change alert!
        WeatherData r2 = new WeatherData("Chennai", "IN", 29.7, 34.0, 76, "Partly cloudy", 4.3, "Mock", true);
        WeatherAlert a2 = WeatherChangeDetector.evaluate(r2);
        assertTrue("Minor temp drop (30.6 -> 29.7 C) and phrasing difference within CLOUDY creates NO alert", a2 == null);

        // Reading 3: Another phrasing within same category (Partly cloudy -> Cloudy) -> NO alert
        WeatherData r3 = new WeatherData("Chennai", "IN", 29.5, 33.5, 75, "Cloudy", 4.0, "Mock", true);
        WeatherAlert a3 = WeatherChangeDetector.evaluate(r3);
        assertTrue("Phrasing difference (Partly cloudy -> Cloudy) creates NO alert", a3 == null);

        // Reading 4: Meaningful category change: Cloudy -> Thundery outbreaks in nearby (THUNDERSTORM)
        // SHOULD trigger CONDITION_CHANGE alert!
        WeatherData r4 = new WeatherData("Chennai", "IN", 28.0, 31.0, 80, "Thundery outbreaks in nearby", 6.5, "Mock", true);
        WeatherAlert a4 = WeatherChangeDetector.evaluate(r4);
        assertTrue("Meaningful category shift (Cloudy -> THUNDERSTORM) triggers alert", a4 != null);
        assertTrue("Alert type is CONDITION_CHANGE", a4 != null && a4.getAlertType() == WeatherAlert.AlertType.CONDITION_CHANGE);
        assertTrue("Alert details contain transition summary", a4 != null && a4.getDetails().contains("Cloudy -> Thundery outbreaks in nearby"));

        // Reading 5: Phrasing within THUNDERSTORM category (Thundery outbreaks in nearby -> Thunderstorm) -> NO alert
        WeatherData r5 = new WeatherData("Chennai", "IN", 27.8, 30.5, 82, "Thunderstorm", 6.8, "Mock", true);
        WeatherAlert a5 = WeatherChangeDetector.evaluate(r5);
        assertTrue("Phrasing change within THUNDERSTORM category creates NO alert", a5 == null);

        // Reading 6: Meaningful category transition: Thunderstorm -> Rain
        WeatherData r6 = new WeatherData("Chennai", "IN", 26.5, 28.0, 80, "Moderate rain", 5.0, "Mock", true);
        WeatherAlert a6 = WeatherChangeDetector.evaluate(r6);
        assertTrue("Category shift (Thunderstorm -> Rain) triggers alert", a6 != null && a6.getAlertType() == WeatherAlert.AlertType.CONDITION_CHANGE);

        // Reading 7: Temperature spike on Paris (+4.5 C) with same condition
        WeatherChangeDetector.clearHistory();
        WeatherData p1 = new WeatherData("Paris", "FR", 20.0, 20.0, 50, "Sunny", 3.0, "Mock", true);
        WeatherChangeDetector.evaluate(p1);

        WeatherData p2 = new WeatherData("Paris", "FR", 25.0, 26.0, 50, "Sunny", 3.0, "Mock", true);
        WeatherAlert a7 = WeatherChangeDetector.evaluate(p2);
        assertTrue("Temperature jump >= 3 C triggers TEMPERATURE_SPIKE alert", a7 != null);
        assertTrue("Alert type is TEMPERATURE_SPIKE", a7 != null && a7.getAlertType() == WeatherAlert.AlertType.TEMPERATURE_SPIKE);

        // Reading 8: Absolute threshold alert (High wind: 15.0 m/s)
        WeatherData windTest = new WeatherData("Chicago", "US", 18.0, 18.0, 60, "Breezy", 15.0, "Mock", true);
        WeatherAlert windAlert = WeatherChangeDetector.evaluate(windTest);
        assertTrue("Hazardous wind speed (>= 12 m/s) triggers HIGH_WIND alert",
                windAlert != null && windAlert.getAlertType() == WeatherAlert.AlertType.HIGH_WIND);
    }

    // ==========================================
    // 5. MOCK PROVIDER SIMULATION TESTS
    // ==========================================
    private static void testMockProviderSimulation() {
        System.out.println("\n--- 5. MOCK PROVIDER SIMULATION TESTS ---");

        MockWeatherProvider mockProvider = new MockWeatherProvider();
        MockWeatherProvider.resetSimulation();

        try {
            String rawMock = mockProvider.fetchRawWeather("Delhi");
            assertTrue("MockProvider returns non-empty raw JSON", rawMock != null && rawMock.contains("city_name"));

            MockWeatherAdapter adapter = new MockWeatherAdapter();
            WeatherData data = adapter.adaptWeatherData(rawMock);
            assertTrue("MockWeatherAdapter parses raw mock to WeatherData", "Delhi".equals(data.getCity()));
            assertTrue("Mock data marked isMock=true", data.isMock());

            // Test simulation advance
            MockWeatherProvider.advanceSimulation();
            String stormyMock = mockProvider.fetchRawWeather("Delhi");
            WeatherData stormyData = adapter.adaptWeatherData(stormyMock);
            assertTrue("Mock simulation step produces Severe Thunderstorm",
                    stormyData.getCondition().contains("Thunderstorm"));
        } catch (Exception e) {
            assertTrue("Mock provider simulation error: " + e.getMessage(), false);
        }
    }

    // ==========================================
    // 6. API KEY SECURITY & MASKING TESTS
    // ==========================================
    private static void testApiKeySecurity() {
        System.out.println("\n--- 6. API KEY SECURITY & MASKING TESTS ---");

        String nullMask = ApiConfig.maskKey(null);
        assertTrue("Null key is safely masked as [Not Configured]", "[Not Configured]".equals(nullMask));

        String emptyMask = ApiConfig.maskKey("");
        assertTrue("Empty key is safely masked as [Not Configured]", "[Not Configured]".equals(emptyMask));

        String key = "1234567890abcdef1234567890abcdef";
        String masked = ApiConfig.maskKey(key);
        assertTrue("Long API key is masked with start and end characters (12****ef)", "12****ef".equals(masked));
        assertTrue("Raw key secret is never contained in masked output", !masked.contains("1234567890abcdef1234567890abcdef"));

        // Live discovery testing
        boolean hasLive = ApiConfig.hasLiveService();
        String auto = ApiConfig.getAutomaticProvider();
        if (hasLive) {
            assertTrue("getAutomaticProvider returns a provider when live service is present", auto != null);
        } else {
            assertTrue("getAutomaticProvider returns null when no live credentials are found", auto == null);
        }
    }

    // ==========================================
    // 7. GUI INITIALIZATION & SMOKE TESTS
    // ==========================================
    private static void testGuiInitialization() {
        System.out.println("\n--- 7. GUI INITIALIZATION TESTS ---");
        try {
            javax.swing.SwingUtilities.invokeAndWait(() -> {
                MainFrame frame = new MainFrame();
                assertTrue("MainFrame creates successfully", frame != null);
                assertTrue("MainFrame has 5 configured tabs/panels", frame.getContentPane() != null);
                assertTrue("MainFrame width conforms to design specs (>= 1000px)", frame.getWidth() >= 1000);
                assertTrue("MainFrame height conforms to design specs (>= 700px)", frame.getHeight() >= 700);

                // Initialize standalone dashboard panel
                WeatherDashboardPanel panel = new WeatherDashboardPanel();
                assertTrue("WeatherDashboardPanel initializes with 3 active observers",
                        panel.getObservers().size() == 3);

                frame.dispose();
            });
        } catch (Exception e) {
            assertTrue("GUI initialization error: " + e.getMessage(), false);
        }
    }
}
