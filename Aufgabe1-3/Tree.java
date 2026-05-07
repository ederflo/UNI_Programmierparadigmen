import java.time.MonthDay;
import java.util.List;

/** Single-bloom tree population.
 * Fixed bloom window [fromBloom..toBloom], with a nectar peak curve (ramp-up to peak).
 */
public class Tree extends BasePlant {
    private final MonthDay fromBloom;
    private final MonthDay toBloom;
    private final double peakNectarPerTree;

    /**
     * precondition: seasonStart < seasonEnd, fromBloom < toBloom initalPopulation >= 0, 0 <= initialFloweringProportion <= 1, all min <= all max
     */
    public Tree(String name,
                  MonthDay seasonStart,
                  MonthDay seasonEnd,
                  double initialPopulation,
                  double initialFloweringProportion,
                  double minBloomTemperature, double maxBloomTemperature,
                  double minMoistureLimit, double maxMoistureLimit,
                  double minSunHours, double optSunHours, double maxSunHours,
                  double pollinationSuccessPerVisit,
                  List<Class<? extends BaseBeeColony>> lovedBeeTypes,
                  MonthDay fromBloom, MonthDay toBloom,
                  double peakNectarPerTree) {
        super(name, true, seasonStart, seasonEnd,
                initialPopulation, initialFloweringProportion,
                minBloomTemperature, maxBloomTemperature,
                minMoistureLimit, maxMoistureLimit,
                minSunHours, optSunHours, maxSunHours,
                pollinationSuccessPerVisit, lovedBeeTypes);
        this.fromBloom = fromBloom;
        this.toBloom = toBloom;
        this.peakNectarPerTree = peakNectarPerTree;
    }

    public Tree(Tree other) {
        super(other);
        this.fromBloom = other.fromBloom;
        this.toBloom = other.toBloom;
        this.peakNectarPerTree = other.peakNectarPerTree;
    }

    @Override
    protected boolean isBlooming(MonthDay currentDay) {
        return !(fromBloom.isBefore(currentDay) || toBloom.isAfter(currentDay));
    }

    @Override
    protected double calcFloweringProportion(SimulatedWeather weatherData) {
        return 1;
    }

    @Override
    protected double getNectarPerPlant(SimulatedWeather weatherData) {
        int totalBloomingDays = daysBetween(fromBloom, toBloom);
        int daysBetween = daysBetween(fromBloom, weatherData.getDate());
        return 0.70 + (0.30 * ((double) daysBetween / totalBloomingDays));
    }

    private int daysBetween(MonthDay from, MonthDay to) {
        return (int) (from.atYear(2025).toEpochDay() - to.atYear(2025).toEpochDay());
    }

    @Override
    public BasePlant copy() {
        return new Tree(this);
    }
}
