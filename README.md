# 🌦️ Smart Weather Notification System

A Java Swing desktop application that monitors live weather from multiple providers and raises **smart alerts** only when something meaningful changes. It is built as a hands-on demonstration of three classic **Gang of Four design patterns** working together: **Factory Method**, **Adapter** and **Observer**.

![Java](https://img.shields.io/badge/Java-11%2B-orange?logo=openjdk&logoColor=white)
![GUI](https://img.shields.io/badge/GUI-Swing-blue)
![Dependencies](https://img.shields.io/badge/dependencies-none-brightgreen)
![Tests](https://img.shields.io/badge/tests-72%20checks-success)
![License](https://img.shields.io/badge/license-MIT-lightgrey)

![Dashboard](screenshots/01-dashboard.png)

---

## ✨ Features

- **Multiple weather sources** – OpenWeather, WeatherAPI, or an offline Mock provider, selectable from the UI (or *Automatic*, which picks whichever live provider has a key configured).
- **Smart alerts, not noise** – notifies only on meaningful events, such as a condition-category shift (e.g. *Cloudy → Thunderstorm*), not on cosmetic wording changes (*Partly cloudy → Cloudy*).
- **Offline demo mode** – a built-in simulator triggers a condition shift without any network or API key.
- **Live dashboard** – temperature, feels-like, humidity, wind speed, source and status, with custom vector weather icons and optional auto-refresh.
- **Popular-city shortcuts** with automatic location disambiguation (`Delhi → Delhi,IN`).
- **Activity feed & alert history** fed by independent observers.
- **Zero external libraries** – only the JDK (Swing, `java.net.http`). Includes a small hand-written JSON parser.
- **Secrets-safe** – API keys come from environment variables or a git-ignored `.env`; they are never shown in the UI or logs (masked output).

## 🧩 Design Patterns

| Pattern | Type | Where | Question it answers |
|---|---|---|---|
| **Factory Method** | Creational | `WeatherProviderFactory` → `OpenWeatherProvider`, `WeatherAPIProvider`, `MockWeatherProvider` | *What provider object should be created?* |
| **Adapter** | Structural | `WeatherAdapter` → `OpenWeatherAdapter`, `WeatherAPIAdapter`, `MockWeatherAdapter` (resolved by `WeatherAdapterManager`) | *How do different JSON formats become one `WeatherData`?* |
| **Observer** | Behavioral | `WeatherSubject` → `LogObserver`, `NotificationObserver`, `StatusBarObserver` | *Who reacts when weather data or alerts change?* |

### How the pieces fit together

```
 UI (Dashboard)
      │  1. user picks provider + city
      ▼
 WeatherProviderFactory.createProvider("OpenWeather")     ← Factory Method
      │  2. returns a WeatherProvider (raw native JSON)
      ▼
 WeatherAdapterManager.getAdapter(...)                    ← Adapter
      │  3. converts provider-specific JSON → unified WeatherData
      ▼
 WeatherChangeDetector                                    ← smart analysis
      │  4. compares with previous reading, checks thresholds → WeatherAlert (or null)
      ▼
 WeatherSubject.notifyObservers(data, provider, alert)    ← Observer
      ├── LogObserver           (activity feed)
      ├── NotificationObserver  (alert banner & history)
      └── StatusBarObserver     (status pill)
```

The client only depends on the `WeatherProvider`, `WeatherAdapter` and `WeatherObserver` interfaces. Adding a new provider means adding a provider class, an adapter class and one factory branch, and nothing else changes.

## 🔔 Smart alert rules

| Alert | Trigger |
|---|---|
| Condition change | Category shift, e.g. Cloudy → Thunderstorm / Rain |
| Temperature spike | Change of **≥ 3.0 °C** between readings |
| Extreme heat | **≥ 38 °C** |
| Extreme cold | **≤ 5 °C** |
| High wind | **≥ 12 m/s** (~43 km/h) |
| High humidity | **≥ 85 %** |

Thresholds are constants in [`WeatherChangeDetector.java`](src/WeatherChangeDetector.java).

## 🖼️ Screenshots

| Smart alert | Design-pattern explorer | Activity feed |
|---|---|---|
| ![Alert](screenshots/02-smart-alert.png) | ![Patterns](screenshots/03-design-patterns.png) | ![Activity](screenshots/04-activity-feed.png) |

## 🚀 Getting started

### Prerequisites

- **JDK 11 or newer** (`java -version` to check)
- Optional: a free API key from [OpenWeather](https://home.openweathermap.org/api_keys) and/or [WeatherAPI](https://www.weatherapi.com/signup.aspx). Without a key the app still runs in **Mock** mode.

### 1. Clone

```bash
git clone https://github.com/<your-username>/smart-weather-notification-system.git
cd smart-weather-notification-system
```

### 2. (Optional) Configure API keys

```bash
cp .env.example .env        # Windows (PowerShell): Copy-Item .env.example .env
```

Then edit `.env`:

```properties
OPENWEATHER_API_KEY=your_openweather_key_here
WEATHERAPI_KEY=your_weatherapi_key_here
```

Keys are resolved in this order: environment variables → `.env` → `weather_config.properties` → JVM system properties (`-Dopenweather.api.key=…`, `-Dweatherapi.key=…`). The `.env` file is git-ignored.

### 3. Compile and run

Run these from the **project root** (the app reads `.env` and `data/` relative to it).

```bash
# macOS / Linux
mkdir -p out && javac -encoding UTF-8 -d out src/*.java
java -cp out Main
```

```powershell
# Windows (PowerShell)
New-Item -ItemType Directory -Force out | Out-Null
javac -encoding UTF-8 -d out src\*.java
java -cp out Main
```

### 4. Run the automated checks

```bash
java -cp out PatternVerificationTest
```

Runs 72 checks covering the factory, adapters, observers, change-detection rules, the mock provider, API-key masking and GUI start-up. (The GUI check needs a display; on a headless Linux server use `xvfb-run`.)

## 🗂️ Project structure

```
.
├── src/
│   ├── Main.java, MainFrame.java            # entry point & app shell
│   ├── WeatherProvider*.java, *Provider.java # Factory Method (creator + products)
│   ├── WeatherAdapter*.java, *Adapter.java   # Adapter pattern
│   ├── WeatherSubject/Observer, *Observer.java # Observer pattern
│   ├── WeatherChangeDetector.java, WeatherAlert.java # smart alert logic
│   ├── ApiConfig.java, LocationResolver.java, SimpleJsonParser.java
│   ├── *Panel.java, UITheme.java, AppVectorIcons.java, WeatherIconRenderer.java  # Swing UI
│   └── PatternVerificationTest.java         # automated verification
├── data/                # sample JSON used by the offline Mock provider
├── screenshots/
├── .env.example         # template for your API keys
└── LICENSE
```

## 🔒 Security notes

- Never commit `.env` or any real key. `.gitignore` already excludes them.
- If you ever push a key by accident, **revoke and regenerate it** in the provider dashboard; deleting the file from a later commit does not remove it from git history.

## 🛣️ Possible improvements

- Forecast view (hourly / 5-day) and unit toggle (°C / °F)
- Desktop/system-tray notifications
- Persist alert history to a file
- Migrate to Maven/Gradle with JUnit tests

## 📄 License

Released under the [MIT License](LICENSE).

## 🙌 Acknowledgements

Weather data from [OpenWeather](https://openweathermap.org/) and [WeatherAPI](https://www.weatherapi.com/). Design patterns after *Design Patterns: Elements of Reusable Object-Oriented Software* (Gamma, Helm, Johnson, Vlissides).
