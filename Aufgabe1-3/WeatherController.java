import java.time.MonthDay;
import java.util.HashMap;
import java.util.Map;

/** STYLE: OO — Encapsulation of a domain service.
 * Weather computation as a dedicated type with a clear "API" (e.g., getWeather()).
 * Separation of concerns: simulator depends on the abstraction, details stay hidden.
 *
 */

/** --- [OBJECT-ORIENTED] ---
 * CLASS INVARIANT:
 *  - history, repo, simByDay are non-null after construction.
 *  - HOURS_PER_DAY > 0, 0 < ALPHA_PREV_TEMP <= 1, 0 <= MIN_SOIL_MOISTURE <= 1.
 *  - Keys of simByDay are non-null MonthDay; values are non-null SimulatedWeather.
 *  - dayCount >= 0 and counts how many getWeather() computations have been performed.
 *
 *  GOOD: (OO) Wetter ist ein seperates Objekt und wird nicht von Bienen/Pflanzen beeinflusst. Erzeugte Wetterdaten (SimulatedWeather) können
 *  im Nachhinein nicht mehr verändert werden.
 */
public class WeatherController {

    private int dayCount = 0;

    // Holds historical/climatological data (min/max temp, rain prob, sun hours)
    private final WeatherHistory history = new WeatherHistory();

    // Loads the historical data from a CSV via WeatherRepository
    private final WeatherRepository repo = new WeatherRepository();

    // Cache of already simulated days -> their simulated weather
    private final Map<MonthDay, SimulatedWeather> simByDay = new HashMap<>();

    // "active" daylight hours used by the model
    private static final int HOURS_PER_DAY = 12;
    // weight for yesterday's temperature vs. climatology
    private static final double ALPHA_PREV_TEMP = 0.6;
    // °C gained per hour of sun above half-day baseline
    private static final double SUN_TEMP_GAIN = 0.30;
    // °C lost per hour of rain
    private static final double RAIN_TEMP_PENALTY = 0.20;
    // how strongly rain hours raise soil moisture
    private static final double RAIN_TO_MOISTURE = 0.75;
    // baseline evaporation
    private static final double EVAP_BASE = 0.035;
    // extra evaporation per °C above 10°C
    private static final double EVAP_TEMP_FACTOR = 0.015;
    // floor to avoid unrealistically dry soil
    private static final double MIN_SOIL_MOISTURE = 0.4;

    /**
     * POSTCONDITIONS:
     *  - Loads a full-year climatology into history (history is non-empty if repo provides data).
     *  - Class invariant holds.
     */    public WeatherController() {
        history.putAll(repo.loadYear());
    }

    /**
     * PRECONDITIONS:
     *  - nextDay != null
     *  - history.get(nextDay) != null (climatology for this day must exist)
     * POSTCONDITIONS:
     *  - Returns a non-null SimulatedWeather for nextDay.
     *  - Uses previous simulated day if available; otherwise falls back to previous day's climatology.
     *  - Caches result in simByDay with key nextDay.
     *  - Class invariant holds.
     */
    public SimulatedWeather computeNextDay(MonthDay nextDay) {
        MonthDay prevDay = previous(nextDay);

        WeatherData climoNext = history.get(nextDay);

        Double prevTemp = null;
        Double prevMoist = null;

        SimulatedWeather prevSim = simByDay.get(prevDay);
        if (prevSim != null) {
            prevTemp = prevSim.getTemperature();
            prevMoist = prevSim.getSoilMoisture();
        } else {
            WeatherData climoPrev = history.get(prevDay);
            if (climoPrev != null) {
                prevTemp = avg(climoPrev.getMinTemp(), climoPrev.getMaxTemp());
            }
        }
        if (prevMoist == null) prevMoist = 0.40;

        double rainProb = climoNext.getRainProbabilityPerDay();
        double random = RandomProvider.get().nextDouble();
        boolean rainsToday = random < rainProb;

        int rainHours = 0;
        RainIntensity intensity = RainIntensity.NONE;

        if (rainsToday) {
            double r = RandomProvider.get().nextDouble();
            if (r < 0.5) {
                intensity = RainIntensity.LIGHT;
                rainHours = 1 + (int) (RandomProvider.get().nextDouble() * 3);
            } else {
                intensity = RainIntensity.MIDDLE;
                rainHours = 4 + (int) (RandomProvider.get().nextDouble() * 4);
            }
        }

        double avgSun = climoNext.getSunHoursPerDay();

        double sunHours = avgSun * (0.8 + RandomProvider.get().nextDouble() * 0.4);

        if (rainsToday) {
            sunHours -= rainHours * (0.5 + RandomProvider.get().nextDouble() * 0.3);
        }

        sunHours = clamp(sunHours, 0.0, 12.0);

        double climoAvgNext = avg(climoNext.getMinTemp(), climoNext.getMaxTemp());
        double baseTemp = (prevTemp != null)
                ? ALPHA_PREV_TEMP * prevTemp + (1.0 - ALPHA_PREV_TEMP) * climoAvgNext
                : climoAvgNext;

        double temp = baseTemp
                + SUN_TEMP_GAIN * (sunHours - (HOURS_PER_DAY / 2.0))
                - RAIN_TEMP_PENALTY * rainHours;

        double evap = (EVAP_BASE + Math.max(0, temp - 10) * EVAP_TEMP_FACTOR) * (sunHours / (double) HOURS_PER_DAY);
        double moist = prevMoist + RAIN_TO_MOISTURE * (rainHours / (double) HOURS_PER_DAY) - evap;
        moist = clamp(moist, MIN_SOIL_MOISTURE, 1.0);

        SimulatedWeather result = new SimulatedWeather(nextDay, (int) sunHours, rainHours, temp, moist, intensity);
        simByDay.put(nextDay, result);
        return result;
    }

    /*
     * PRECONDITION:
     *  - d != null
     * POSTCONDITION:
     *  - Returns the MonthDay that chronologically precedes d (year-agnostic).
     *  - No state changes.
     */
    private static MonthDay previous(MonthDay d) {
        return MonthDay.from(d.atYear(2000).minusDays(1));
    }

    /**
     * PRECONDITION:
     *  - date != null
     * POSTCONDITIONS:
     *  - If a simulation for 'date' exists, it is returned (no recomputation).
     *  - Otherwise, computeNextDay(date) is called, result cached, and dayCount is incremented by 1.
     *  - Returns non-null.
     */    public SimulatedWeather getWeather(MonthDay date) {
        if (simByDay.containsKey(date)) {
            return simByDay.get(date);
        }

        SimulatedWeather sim = computeNextDay(date);
        simByDay.put(date, sim);
        dayCount++;
        return sim;
    }

    /**
     * POSTCONDITION:
     *  - Returns the average sun hours over the most recent 5 simulated days (0 if fewer exist).
     *  - Does not modify cached simulations.
     */
    public double getAverageSunHours() {
        return getAverageOfLastDays(5, "sun");
    }

    /**
     * POSTCONDITION:
     *  - Returns the average soil moisture over the most recent 5 simulated days (0 if fewer exist).
     *  - Does not modify cached simulations.
     */
    public double getAverageSoilMoisture() {
        return getAverageOfLastDays(5, "soil");
    }

    /**
     * POSTCONDITION:
     *  - Returns the average temperature over the most recent 5 simulated days (0 if fewer exist).
     *  - Does not modify cached simulations.
     */
    public double getAverageTemperature() {
        return getAverageOfLastDays(5, "temp");
    }

    /**
     * PRECONDITIONS:
     *  - days > 0
     *  - type ∈ {"sun","soil","temp"}
     * POSTCONDITIONS:
     *  - Returns the mean of the requested metric over the most recent 'days' entries.
     *  - If fewer than 'days' simulations exist, averages over the available count.
     *  - Returns 0.0 when no simulations exist.
     *  - No modification of simByDay.
     */
    private double getAverageOfLastDays(int days, String type) {
        if (dayCount == 0) return 0;
        if (dayCount < days) {days = dayCount;}
        if (simByDay.isEmpty()) return 0.0;

        var sorted = simByDay.entrySet().stream()
                .sorted((a, b) -> Integer.compare(
                        b.getKey().atYear(2000).getDayOfYear(),
                        a.getKey().atYear(2000).getDayOfYear()))
                .limit(days)
                .map(Map.Entry::getValue)
                .toList();

        double sum = 0.0;
        for (SimulatedWeather sim : sorted) {
            switch (type) {
                case "sun" -> sum += sim.getSunHours();
                case "soil" -> sum += sim.getSoilMoisture();
                case "temp" -> sum += sim.getTemperature();
            }
        }
        return sorted.isEmpty() ? 0.0 : sum / sorted.size();
    }

    // --- [PROCEDURAL] --- helpers without object state changes
    /**
     * PRECONDITION: none (inputs are finite doubles).
     * POSTCONDITION: returns arithmetic mean.
     */
    private static double avg(double a, double b) { return (a + b) / 2.0; }

    /**
     * PRECONDITION: lo <= hi
     * POSTCONDITION: returns v limited to [lo, hi].
     */
    private static double clamp(double v, double lo, double hi) { return Math.max(lo, Math.min(hi, v)); }

    // Possible rain intensities used by the simulation
    public enum RainIntensity {
        NONE, LIGHT, MIDDLE
    }
}

