import java.time.MonthDay;
import java.util.ArrayList;

/**
 * Represents a single bee colony.
 * Encapsulates population dynamics in relation to nearby plants and weather
 *
 * STYLE: OO — Subtyping in action.
 * Concrete bee species as a subtype of BaseBeeColony; the simulator talks to the base type (polymorphism).
 * Loose coupling: new species can be added without modifying the simulator.
 */

/**
 * [Object oriented]
 *
 * class invariant:
 * - 0 < productivity < 2
 * - dailyFoodList != null
 * - minWorkingTemperature == 8.0
 * - speciesName == "Hummel"
 **/
public class BumbleBee extends BaseBeeColony {
    private static final double minWorkingTemperature = 8.0;

    /**
     * Constructs a bee colony with an initial population.
     * precondition: initialPopulation > 0, 0 < productivity < 2
     * postcondition: population == initialPopulation, productivity == productivity,
     * dailyFoodlist == empty ArrayList, speciesName == "Hummel"
     * @param initialPopulation
     */
    public BumbleBee(double initialPopulation, double productivity) {
        super(initialPopulation, productivity, "Hummel");
        dailyFoodList = new ArrayList<>();
    }

    public BumbleBee(BumbleBee other) {
        super(other);
    }

    /**
     *  Simulates winter effects on the colony. winter affects every species differently.
     *  only the queen survives the winter and will start a new population.
     *  postcondition: food is resetted and population updated.
     */
    @Override
    public void calculateWinter() {
        //NOTE: ab Oktober sterben alle Hummeln außer die Königin, diese überwintert ohne Nahrung
        super.setPopulation(1);
        dailyFoodList = new ArrayList<>();
        setFood(5);
    }

    /**
     * depending on the weather and the preferences of the bee species
     * a part of the colony is flying to gather nectar.
     * precondition: weatherData != null
     * postcondition: 0 <= flyingBees <= population
     * @param weatherData
     * @return
     */
    public double calculateFlyingBees(SimulatedWeather weatherData) {
        if (!(weatherData.getTemperature() >= minWorkingTemperature)) {return 0;}
        double flyingBees = 0;
        WeatherController.RainIntensity rainIntensity = weatherData.getRainIntensity();
        switch (rainIntensity) {
            case NONE: flyingBees = getWorkingPopulation();
                break;
            case LIGHT: flyingBees = getWorkingPopulation() * 0.4;
                break;
            case MIDDLE: flyingBees = 0;
                break;
        }
        return flyingBees;
    }

    /**
     * creates a copy of the colony
     * @return new beeColony
     */
    @Override
    public BaseBeeColony copy() {
        return new BumbleBee(this);
    }

    /**
     * updates the size of the population depending on season and food
     * precondition: weatherData != null, foodList != null
     * postcondition: population is updated and greater than or equals 0
     * @param weatherData
     * @param foodList
     */
    public void updatePopulation(SimulatedWeather weatherData, ArrayList<Double> foodList) {
        double sumFood = 0;
        this.dailyFoodList = foodList;
        for (double dailyFood : dailyFoodList) {
            sumFood += dailyFood;
        }
        if (weatherData.getDate().isBefore(MonthDay.of(6, 1))) {
            double maxPop = 85000;
            double r = 0.05;
            double currentPop = getPopulation();
            double newPop = currentPop + r * currentPop * (1 - currentPop / maxPop);
            setPopulation(newPop);
        }
        else if (weatherData.getDate().isBefore(MonthDay.of(9, 1))) {
            if (super.getFood() > sumFood/dailyFoodList.size() * 0.8) {
                setPopulation(getPopulation() * 1.05);
            } else {
                setPopulation(Math.min(getPopulation() * 0.85, 850000));
            }
        }
    }

    /**
     * every species has its own characteristics that are in this method.
     * BumbleBee: have no special Activity, but a food limit. their special ability is their weather resistence.
     * precondition: weatherData != null, foodList != null (because of abstract BaseBeeColony)
     * postcondition: food is less than or equals 500 000
     * @param weatherData
     * @param foodList
     */
    public void specialBeeActivity(SimulatedWeather weatherData, ArrayList<Double> foodList) {
        //does nothing special, sorry bumbleBee
        setFood(Math.min(getFood(), 500000));
    }
}
