import java.time.MonthDay;

// --- [OBJECT-ORIENTED] ---
/**
 * CLASS INVARIANT:
 *  - 0.0 <= rainProbabilityPerDay <= 1.0
 *  - sunHoursPerDay >= 0
 *  - minTemp <= maxTemp
 *  - Represents weather data for exactly one calendar day.
 */

public final class WeatherData {
    // The date (month and day) this weather data refers to
    private final MonthDay day;

    // Minimum temperature (in Celsius)
    private final double minTemp;

    // Maximum temperature (in Celsius)
    private final double maxTemp;

    // Probability of rain during the day (0.0 = 0%, 1.0 = 100%)
    private final double rainProbabilityPerDay;

    // Average number of sunshine hours per day
    private final double sunHoursPerDay;

    /**
     * PRECONDITIONS:
     *  - day != null
     *  - minTemp <= maxTemp
     *  - 0.0 <= rainProbabilityPerDay <= 1.0
     *  - sunHoursPerDay >= 0
     *
     * POSTCONDITIONS:
     *  - All given values are stored in immutable fields.
     *  - Object satisfies the class invariant.
     */
    public WeatherData(MonthDay day, double minTemp, double maxTemp,
                       double rainProbabilityPerDay, double sunHoursPerDay) {
        this.day = day;
        this.minTemp = minTemp;
        this.maxTemp = maxTemp;
        this.rainProbabilityPerDay = rainProbabilityPerDay;
        this.sunHoursPerDay = sunHoursPerDay;
    }

    // Returns the date (month and day)
    public MonthDay getDay() { return day; }

    // Returns the minimum temperature
    public double getMinTemp() { return minTemp; }

    // Returns the maximum temperature
    public double getMaxTemp() { return maxTemp; }

    // Returns the probability of rain
    public double getRainProbabilityPerDay() { return rainProbabilityPerDay; }

    // Returns the average sunshine hours per day
    public double getSunHoursPerDay() { return sunHoursPerDay; }
}
