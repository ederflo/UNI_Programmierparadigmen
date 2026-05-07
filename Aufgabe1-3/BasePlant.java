import java.time.MonthDay;
import java.util.Collections;
import java.util.List;

/** STYLE: OO — Template method pattern & reuse.
 * Shared state + helper logic (thresholds, season handling); specialization via overriding in subclasses.
 * Increases cohesion and enables interchangeable implementations.
 *
 * Shared plant base: season window, environmental thresholds, daily/winter logic.
 * Subclasses specialize blooming window, flowering proportion, and nectar per plant.
 *
 * precondition: seasonStart < seasonEnd, initalPopulation >= 0, 0 <= initialFloweringProportion <= 1, bloomingDays > 0, all min <= all max
 * invariant: nectarAvailable >= 0, population >= 0
 *
 * GOOD: (OO) Keine public Setter sorgen für gute Datenkapselung
 * GOOD: (OO) Bedingungen für das Blühen einer Pflanze werden an einer Stelle berechnet
 * GOOD: (OO) Konstruktor verlangt vollständige Daten
 * BAD: (OO) konnten 'protected' nicht wirklich verwenden, weil alle Klassen im selben Package sind. (default package)
 * BAD: (OO) Zu viele Parameter im Konstruktor. Dadurch Fehleranfällig. ein Builder wäre besser geeignet gewesen.
 */
public abstract class BasePlant implements PlantBehavior {

    private final String name;
    private final boolean isAnnual;
    private final MonthDay seasonStart;
    private final MonthDay seasonEnd;

    private final double minBloomTemperature;
    private final double maxBloomTemperature;
    private final double minMoistureLimit;
    private final double maxMoistureLimit;
    private final double minSunHours;
    private final double maxSunHours;
    private final double pollinationSuccessPerVisit;

    private final List<Class<? extends BaseBeeColony>> lovedBeeTypes;  // list of species (Class objects) that are allowed to visit effectively.

    private double population;
    private double floweringProportion;
    private double nectarAvailableToday;
    private int visitsToday;

    public BasePlant(String name,
                     boolean isAnnual,
                     MonthDay seasonStart,
                     MonthDay seasonEnd,
                     double initialPopulation,
                     double initialFloweringProportion,
                     double minBloomTemperature, double maxBloomTemperature,
                     double minMoistureLimit, double maxMoistureLimit,
                     double minSunHours, double optSunHours, double maxSunHours,
                     double pollinationSuccessPerVisit,
                     List<Class<? extends BaseBeeColony>> lovedBeeTypes) {
        this.name = name;
        this.isAnnual = isAnnual;
        this.seasonStart = seasonStart;
        this.seasonEnd = seasonEnd;
        this.population = initialPopulation;
        this.floweringProportion = initialFloweringProportion;
        this.minBloomTemperature = minBloomTemperature;
        this.maxBloomTemperature = maxBloomTemperature;
        this.minMoistureLimit = minMoistureLimit;
        this.maxMoistureLimit = maxMoistureLimit;
        this.minSunHours = minSunHours;
        this.maxSunHours = maxSunHours;
        this.pollinationSuccessPerVisit = pollinationSuccessPerVisit;
        this.lovedBeeTypes = lovedBeeTypes == null ? Collections.emptyList() : List.copyOf(lovedBeeTypes);
    }

    public BasePlant(BasePlant other) {
        this.name = other.name;
        this.isAnnual = other.isAnnual;
        this.seasonStart = other.seasonStart;
        this.seasonEnd = other.seasonEnd;
        this.minBloomTemperature = other.minBloomTemperature;
        this.maxBloomTemperature = other.maxBloomTemperature;
        this.minMoistureLimit = other.minMoistureLimit;
        this.maxMoistureLimit = other.maxMoistureLimit;
        this.minSunHours = other.minSunHours;
        this.maxSunHours = other.maxSunHours;
        this.pollinationSuccessPerVisit = other.pollinationSuccessPerVisit;
        this.lovedBeeTypes = other.lovedBeeTypes;
        this.population = other.population;
        this.floweringProportion = other.floweringProportion;
        this.nectarAvailableToday = other.nectarAvailableToday;
        this.visitsToday = other.visitsToday;
    }

    protected abstract boolean isBlooming(MonthDay monthDay);
    protected abstract double calcFloweringProportion(SimulatedWeather weatherData);
    protected abstract double getNectarPerPlant(SimulatedWeather weatherData);

    public String getName() {
        return name;
    }

    public double getPopulation() {
        return population;
    }

    public double getFloweringProportion() {
        return floweringProportion;
    }

    /** Daily step: reset → check environment → update flowering & nectar.
     * Nectar is: getNectarPerPlant(weather) * population * floweringProportion.
     * If in season but conditions fail, a small decay is applied to population.
     */
    @Override
    public void calculateDay(SimulatedWeather weatherData) {
        resetDailyVars();

        boolean conditionsOk = checkPlantConditions(weatherData);
        if (conditionsOk) {
            floweringProportion = boundZeroOne(calcFloweringProportion(weatherData));
            if (floweringProportion > 0) {
                double nectarPerPlant = getNectarPerPlant(weatherData);
                nectarAvailableToday = nectarPerPlant * population * floweringProportion;
            }
        }
        else if (inSeason(weatherData.getDate())) {
            population *= 0.95;
        }
    }

    /** Grant discrete visits (integer nectar units). Guards:
     * - desiredVisits > 0, enough nectar today, currently flowering, and bee species is loved.
     * Invariant: nectarAvailableToday never goes below 0.
     */
    @Override
    public double consumeAndVisit(int desiredVisits, Class<? extends BaseBeeColony> beeType) {
        if (desiredVisits <= 0 || nectarAvailableToday <= 0 || floweringProportion <= 0 || !isLoved(beeType))
            return 0;

        int takenNectar = (int) Math.min(desiredVisits, Math.floor(nectarAvailableToday));
        nectarAvailableToday -= takenNectar;
        visitsToday += takenNectar;

        return takenNectar;
    }

    /** Interaction-driven growth.
     * Adds population proportional to visits and pollinationSuccessPerVisit (simple linear model).
     * No effect if not flowering or no visits.
     */
    @Override
    public void pollinate(SimulatedWeather weatherData) {
        if (visitsToday <= 0 || floweringProportion <= 0)
            return;
        population += 0.007 * visitsToday * pollinationSuccessPerVisit;
    }

    /** Winter transition:
     * Annuals: keep ~15% (seed bank / regrowth proxy).
     * Perennials: keep ~97%.
     * Always clears daily flowering/nectar.
     */
    @Override
    public void calculateWinter () {
        floweringProportion = 0;
        nectarAvailableToday = 0;
        if (isAnnual)
            population = population * 0.15;
        else
            population = population * 0.97;
    }

    // Maps sun hours to [0..1] linearly between minSunHours and maxSunHours.
    protected double calcLightFactor(double averageSunHoursPerDay) {
        if (averageSunHoursPerDay < minSunHours) return 0;
        if (averageSunHoursPerDay >= maxSunHours) return 1;
        return (averageSunHoursPerDay - minSunHours) / (maxSunHours - minSunHours);
    }

    protected double boundZeroOne(double value) {
        if (value <= 0) return 0;
        if (value >= 1) return 1;
        return value;
    }

    public boolean isLoved(Class<? extends BaseBeeColony> beeType) {
        if (lovedBeeTypes == null) return false;
        return lovedBeeTypes.contains(beeType);
    }

    private boolean checkPlantConditions(SimulatedWeather weatherData) {
        boolean result;
        double averageTemp = weatherData.getAverageTemp();
        boolean tempOK = averageTemp >= minBloomTemperature && averageTemp <= maxBloomTemperature;
        boolean sunOK = calcLightFactor(weatherData.getAverageSunHoursPerDay()) > 0;
        result = tempOK && sunOK;
        boolean seasonAndBloomOK = inSeason(weatherData.getDate());
        return result && seasonAndBloomOK;
    }

    private boolean inSeason(MonthDay currentDay) {
        return seasonStart.isBefore(currentDay) && seasonEnd.isAfter(currentDay);
    }

    private void resetDailyVars() {
        visitsToday = 0;
        nectarAvailableToday = 0;
        floweringProportion = 0;
    }
}
