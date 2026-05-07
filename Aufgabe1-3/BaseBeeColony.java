import java.time.MonthDay;
import java.util.ArrayList;


/**
 * STYLE: Objektorientierter Teil
 *
 * BAD: konnten 'protected' nicht wirklich verwenden, weil alle Klassen im selben Package sind.
 * BAD: (OO) konnten 'protected' nicht wirklich verwenden, weil alle Klassen im selben Package sind.
 * GOOD: (OO) Hoher Zusammenhalt. Die Klasse verwaltet genau die Daten, die sie auch verändert.
 *
 *
 * class invariant:
 * - 0 < productivity <= 2
 * - food >= 0
 * - name != null && !name.isEmpty()
 * - dailyFoodList != null
 */
public abstract class BaseBeeColony implements BeeBehavior {
    private String name;
    private double population;
    private double productivity;   // 0 < x <= 2
    private double food; // n
    protected ArrayList<Double> dailyFoodList;

    /**
     * Constructs a beecolony with an initial population.
     * precondition: initialPopulation > 0, 0 < productivity < 2, name != null oder empty
     * postcondition: population == initialPopulation, productivity == productivity, name == name
     *  food = 0; dailyFoodList == empty ArrayList
     * @param initialPopulation
     * @param productivity
     * @param name
     */
    public BaseBeeColony(double initialPopulation, double productivity, String name) {
        this.population = initialPopulation;
        this.productivity = productivity;
        this.name = name;
        this.dailyFoodList = new ArrayList<>();
    }

    /**
     * precondition: other != null
     * @param other
     */
    public BaseBeeColony(BaseBeeColony other)
    {
        this.population = other.population;
        this.productivity = other.productivity;
        this.food = other.food;
        this.name = other.name;
        this.dailyFoodList = other.dailyFoodList == null ? new ArrayList<>() : new ArrayList<>(other.dailyFoodList);
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public double getPopulation() {
        return population;
    }

    @Override
    public double getProductivity() {
        return productivity;
    }

    public void setPopulation(double population) {
        this.population = population;
    }

    /**
     * not all bees are gathering nectar, only 80% of them, except when the population is less than 10.
     * @return
     */
    public double getWorkingPopulation() {return population > 10 ? population * 0.8 : population;}

    @Override
    public double getFood() {return food;}

    public void setFood(double food) {this.food = food;}

    /**
     * calculates how much food the popultation eats & calculates remaining amount of food
     * precondition: weather != null
     * postcondition: food is updated and greater or equal as 0
     * @param weather
     */
    public void dailyFoodConsumption(SimulatedWeather weather) {
        if (weather.getDate().isAfter(MonthDay.of(5, 1))) {
            food -= (population * 0.1);
        }
        food = Math.max(food, 0);
    }

    /**
     * calculates how many plants a bee visits.
     * precondition: plant != null
     * postcondition: returns a positive double
     * @param plant
     * @return
     */
    public double visitedPlants(BasePlant plant) {
        return plant.getPopulation() * plant.getFloweringProportion() * productivity;
    }

    /**
     * checks if the population is still alive.
     * postcondition: true if population > 0, otherwise false
     * @return
     */
    public boolean isAlive() {
        return population > 0;
    }

    /**
     * depending on the weather and the preferences of the bee species
     * a part of the colony is flying to gather nectar.
     * precondition: weather != null
     * postcondition: returns a double value between 0 and population (inclusive)
     * @param weatherData
     * @return
     */
    public abstract double calculateFlyingBees(SimulatedWeather weatherData);   // GOOD: jede Bienenart entscheidet selbst, zu welchen Bedingungen wie viele Bienen ausfliegen

    /**
     * every species has its own characteristics that are in this method.
     * HoneyBees: between Aug-Oct they are storing a part of the gathered food for the winter.
     * LeafCutterBee: the amount of food in summer affects how many of the larves will survive and hatch next may.
     * BumbleBee: have no special Activity, but a food limit. their special ability is their weather resistence.
     * precondition: weatherData != null, dailyFoodList != 0
     * postcondition: depending on beeType
     * @param weatherData
     * @param dailyFoodList
     */
    public abstract void specialBeeActivity(SimulatedWeather weatherData, ArrayList<Double> dailyFoodList);

    /**
     * updates the size of the population depending on season and food
     * precondition: weatherData != null, dailyFoodList != null
     * postcondition: population is updated according to the rules of the beeType
     * @param weatherData
     * @param dailyFoodList
     */
    public abstract void updatePopulation(SimulatedWeather weatherData, ArrayList<Double> dailyFoodList);

    /**
     * Evolves the bee colony state for the next day.
     * Food is collected from each flower population based on flowering and growth.
     * Population growth depends on food availability relative to population.
     * precondition: plants != null, weatherData != null, dailyFoodList != null
     * postcondition: postconditions of specialBeeActivity, dailyFoodConsumption and updatePopulation
     * @param plants, weatherData
     */
    public void forageNectar(ArrayList<BasePlant> plants, SimulatedWeather weatherData) {
        double flyingBees = calculateFlyingBees(weatherData);
        double nectarPerPlant;
        double visitedPlants;
        if (flyingBees != 0) {
            for (BasePlant plant : plants) {
                if (plant.isLoved(this.getClass())) {
                    nectarPerPlant = plant.consumeAndVisit((int) flyingBees + 1, this.getClass());
                    visitedPlants = visitedPlants(plant);
                    setFood(getFood() + (nectarPerPlant * visitedPlants));
                }
            }
        }
        specialBeeActivity(weatherData, dailyFoodList);  // GOOD: Klare Trennung zwischen der allgemeinen Futtersuche und der speziellen Suche pro Art.
        dailyFoodConsumption(weatherData);
        dailyFoodList.add(getFood());
        updatePopulation(weatherData, dailyFoodList);

    }

}
