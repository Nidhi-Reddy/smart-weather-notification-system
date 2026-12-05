/**
 * Main is the entry point for the Smart Weather Notification System.
 *
 * This application demonstrates three core GoF Design Patterns:
 * 1. Factory Method Pattern (Creational) - WeatherProviderFactory creates concrete weather providers.
 * 2. Adapter Pattern (Structural) - WeatherAdapters convert heterogeneous provider JSON to unified WeatherData.
 * 3. Observer Pattern (Behavioral) - WeatherSubject broadcasts updates and smart alerts to registered observers.
 */
public class Main {

    public static void main(String[] args) {
        MainFrame.showWindow();
    }
}