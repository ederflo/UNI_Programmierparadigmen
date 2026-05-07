import java.time.MonthDay;
import java.util.List;

/** Multi-bloom annual/perennial flower population.
 * fromBloom: multiple start dates; each lasts 'bloomingDays'.
 * dailyNectarPerFlower scaled by light factor and regenerationRate across season.
 */
public class Flower extends BasePlant {
    private final List<MonthDay> fromBloom;
    private final int bloomingDays;
    private final double dailyNectarPerFlower;
    private final double regenerationRate;

    /**
     * precondition: seasonStart < seasonEnd, initalPopulation >= 0, 0 <= initialFloweringProportion <= 1, bloomingDays > 0, all min <= all max
     * postcondition: fromBloom != null
     *
     * BAD: fromBloom ohne Duplikatenschutz
     */
    public Flower(String name,
                  MonthDay seasonStart,
                  MonthDay seasonEnd,
                  double initialPopulation,
                  double initialFloweringProportion,
                  double minBloomTemperature, double maxBloomTemperature,
                  double minMoistureLimit, double maxMoistureLimit,
                  double minSunHours, double optSunHours, double maxSunHours,
                  double pollinationSuccessPerVisit,
                  List<Class<? extends BaseBeeColony>> lovedBeeTypes,
                  List<MonthDay> fromBloom, int bloomingDays,
                  double dailyNectarPerBee,
                  double regenerationRate) {
        super(name, true, seasonStart, seasonEnd,
                initialPopulation, initialFloweringProportion,
                minBloomTemperature, maxBloomTemperature,
                minMoistureLimit, maxMoistureLimit,
                minSunHours, optSunHours, maxSunHours,
                pollinationSuccessPerVisit, lovedBeeTypes);
        this.fromBloom = fromBloom == null ? List.of() : List.copyOf(fromBloom);
        this.bloomingDays = bloomingDays;
        this.dailyNectarPerFlower = dailyNectarPerBee;
        this.regenerationRate = regenerationRate;
    }

    public Flower(Flower other) {
        super(other);
        this.fromBloom = other.fromBloom;
        this.bloomingDays = other.bloomingDays;
        this.dailyNectarPerFlower = other.dailyNectarPerFlower;
        this.regenerationRate = other.regenerationRate;
    }

    @Override
    protected boolean isBlooming(MonthDay currentDay) {
        for (MonthDay fromBloom : fromBloom) {
            MonthDay toBloom = MonthDay.from(fromBloom.atYear(2025).plusDays(bloomingDays));
            if (!(fromBloom.isBefore(currentDay) || toBloom.isAfter(currentDay)))
                return true;
        }
        return false;
    }

    @Override
    protected double calcFloweringProportion(SimulatedWeather weatherData) {
        double lightFactor = calcLightFactor(weatherData.getAverageSunHoursPerDay());
        return boundZeroOne(0.6 + 0.6 * lightFactor) * lightFactor;
    }

    @Override
    protected double getNectarPerPlant(SimulatedWeather weatherData) {
        return dailyNectarPerFlower * calcLightFactor(weatherData.getAverageSunHoursPerDay());
    }

    @Override
    public BasePlant copy() {
        return new Flower(this);
    }
}
