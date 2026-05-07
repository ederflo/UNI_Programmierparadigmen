import java.time.MonthDay;
import java.util.ArrayList;

/**
 * Represents a single bee colony.
 * Encapsulates population dynamics in relation to nearby plants and weather
 */

/**
 * [Object oriented]
 *
 * class invariant:
 * - 0 < productivity < 2
 * - dailyFoodList != null
 * - foodSummer != null
 * - minWorkingTemperature == 12.0
 * - speciesName == "Blattschneiderbiene"
 **/
public class LeafCutterBee extends BaseBeeColony {
    private static final double minWorkingTemperature = 12.0;
    private final ArrayList<Double> foodSummer;

    /**
     * Constructs a bee colony with an initial population.
     * precondition: initialPopulation > 0, 0 < productivity < 2
     * postcondition: population == initialPopulation, productivity == productivity,
     * dailyFoodlist == empty ArrayList, foodSummer == empty ArrayList, speciesName == "Blattschneiderbiene"
     * @param initialPopulation
     */
    public LeafCutterBee(double initialPopulation, double productivity) {
        super(initialPopulation, productivity, "Blattschneiderbiene");
        dailyFoodList = new ArrayList<>();
        foodSummer = new ArrayList<>();
        //NOTE: arbeiten von Mai-Okt, food zw Jun-Aug beeinflusst Anfangswert im nächsten Mai
        //NOTE: mögen keinen Niederschlag und keine Kälte
    }

    /**
     * precondition: other != null
     * postcondition: this is now deepCopy of the other colony
     * @param other
     */
    public LeafCutterBee(LeafCutterBee other) {
        super(other);
        this.foodSummer = other.foodSummer == null ? new ArrayList<>() : new ArrayList<>(other.foodSummer);
    }

    /**
     *  Simulates winter effects on the colony. winter affects every species differently.
     *  all remaining bees die, in May the larves will hatch.
     *  postcondition: population == 1, dailyFoodList == empty ArrayList
     */
    @Override
    public void calculateWinter() {
        super.setPopulation(1);
        dailyFoodList = new ArrayList<>();
    }

    /**
     * depending on the weather and the preferences of the bee species
     * a part of the colony is flying to gather nectar.
     * preconditions: weather != null
     * postconditions: 0 <= flyingbees <= population
     * @param weatherData
     * @return
     */
    public double calculateFlyingBees(SimulatedWeather weatherData) {
        if (!(weatherData.getTemperature() >= minWorkingTemperature && weatherData.getDate().isAfter(MonthDay.of(5, 1)))) {return 0;}
        double flyingBees = 0;
        int rainhours = weatherData.getRainHours();
        int sunhours = weatherData.getSunHours();
        WeatherController.RainIntensity rainIntensity = weatherData.getRainIntensity();
        switch (rainIntensity) {
            case NONE:
                if (sunhours > 6) {flyingBees = getWorkingPopulation();}
                else {flyingBees = getWorkingPopulation() * 0.6;}
                break;
            case LIGHT:
                if (rainhours < 4) {flyingBees = getWorkingPopulation() * 0.2;}
                else {flyingBees = 0;}
                break;
            case MIDDLE: flyingBees = 0;
                break;
        }
        return flyingBees;
    }

    /**
     * creates a copy of the colony
     * postcondition: returns a deep Copy of this colony
     * @return
     */
    @Override
    public BaseBeeColony copy() {
        return new LeafCutterBee(this);
    }

    /**
     * calculates how many larves there are and how many will hatch depending on the gathered food last summer.
     * precondition: foodSummer != null, dailyFoodList != null
     * postcondition: new population around 500
     */
    public void calculateStartPopulation() {
        double averageFoodSummer = 0;
        double averageFood = 0;
        int size = 0;
        for (double dailyFood : foodSummer) {
            averageFoodSummer += dailyFood;
        }
        for (double dailyFood : dailyFoodList) {
            averageFood += dailyFood;
            if(dailyFood != 0) {size++;}
        }
        averageFoodSummer /= foodSummer.size();
        averageFood /= size;
        double ratio = averageFoodSummer/averageFood;
        double newPopulation = 550 * ratio;
        if (foodSummer.isEmpty()) {newPopulation = 500;}
        setPopulation(newPopulation);
    }

    /**
     * updates the size of the population depending on season and food
     * precondition: weatherData != null, foodList != null
     * postcondition: population is updated
     * @param weatherData
     * @param foodList
     */
    public void updatePopulation(SimulatedWeather weatherData, ArrayList<Double> foodList) {
        if (weatherData.getDate().isAfter(MonthDay.of(5, 1))) {
            double sumFood = 0;
            int size = 0;
            dailyFoodList = foodList;
            for (double dailyFood : dailyFoodList) {
                sumFood += dailyFood;
                if (dailyFood != 0.0) {size++;}
            }
            if (sumFood/size * 0.8 < super.getFood()) {
                setPopulation(getPopulation() * 1.10);
            }
            else {
                setPopulation(getPopulation() * 0.90);
            }
        } else if (weatherData.getDate().equals(MonthDay.of(3, 1))) {
            calculateStartPopulation();
        }
    }

    /**
     * every species has its own characteristics that are in this method.
     * LeafCutterBee: the amount of food in summer affects how many of the larves will survive and hatch next may.
     * precondition: weatherData != null, foodList != null
     * postcondition: new entry in foodSummer ArrayList
     * @param weatherData
     * @param foodList
     */
    public void specialBeeActivity(SimulatedWeather weatherData, ArrayList<Double> foodList) {
        if (!weatherData.getDate().isBefore(MonthDay.of(6, 1)) && !weatherData.getDate().isAfter(MonthDay.of(8, 31))) {
            foodSummer.add(super.getFood());
        }
    }
}
