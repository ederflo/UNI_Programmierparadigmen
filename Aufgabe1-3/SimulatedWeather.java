import java.time.MonthDay;

// --- [OBJECT-ORIENTED] ---
/**
 * CLASS INVARIANT:
 *  - 0 <= sunHours, 0 <= rainHours.
 *  - soilMoisture is within a valid physical range (e.g., 0.0–1.0).
 *  - temperature represents degrees Celsius.
 *  - The object represents simulated weather for exactly one calendar day.
 */
public final class SimulatedWeather {
    // The date (month and day) this simulated weather data refers to
    private final MonthDay day;

    // Number of hours of sunshine for this simulated day
    private final int sunHours;

    // Number of hours of rainfall for this simulated day
    private final int rainHours;

    // The simulated average temperature for the day (in °C)
    private final double temperature;

    // The simulated soil moisture level (e.g. as a percentage or fraction)
    private final double soilMoisture;

    // The simulated intensity of rain (defined in WeatherController.RainIntensity enum)
    private final WeatherController.RainIntensity rainIntensity;

    // Constructor that initializes all simulated weather data values
    public SimulatedWeather(MonthDay day, int sunHours, int rainHours,
                            double temperature, double soilMoisture,
                            WeatherController.RainIntensity rainIntensity) {
        this.day = day;
        this.sunHours = sunHours;
        this.rainHours = rainHours;
        this.temperature = temperature;
        this.soilMoisture = soilMoisture;
        this.rainIntensity = rainIntensity;
    }

    // Returns the date (month and day)
    public MonthDay getDate() { return day; }

    // Returns the number of sunshine hours
    public int getSunHours() { return sunHours; }

    // Returns the average sunshine hours per day (same as sunHours)
    public int getAverageSunHoursPerDay() { return sunHours; }

    // Returns the number of rain hours
    public int getRainHours() { return rainHours; }

    // Returns the temperature for this simulated day
    public double getTemperature() { return temperature; }

    // Returns the average temperature (same as temperature)
    public double getAverageTemp() { return temperature; }

    // Returns the soil moisture value
    public double getSoilMoisture() { return soilMoisture; }

    // Returns the average soil moisture (same as soilMoisture)
    public double getAverageSoilMoisture() { return soilMoisture; }

    // Returns the rain intensity (e.g., NONE, LIGHT, MIDDL)
    public WeatherController.RainIntensity getRainIntensity() { return rainIntensity; }

    // Converts the simulated weather data to a readable text format
    @Override
    public String toString() {
        return String.format("%s  sun=%dh, rain=%dh, temp=%.1f°C, soil=%.2f",
                day, sunHours, rainHours, temperature, soilMoisture);
    }
}