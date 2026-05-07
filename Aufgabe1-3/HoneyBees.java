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
 * - winterFood >= 0
 * - minWorkingTemperature == 10.0
 * - speciesName == "Honigbiene"
 **/
public class HoneyBees extends BaseBeeColony {
    // population (x) >= 0
    private static final double minWorkingTemperature = 10.0; // BAD: (OO) minWorkingTemperature hätte in die BaseBeeColony gehört, da dies jede Bienenart hat.
    private double winterFood;

    /**
     * Constructs a bee colony with an initial population.
     * precondition: initialPopulation > 0, 0 < productivity < 2
     * postcondition: population == initialPopulation, productivity == productivity,
     * dailyFoodlist == empty ArrayList, winterFood == 0, speciesName == "Honigbiene"
     * @param initialPopulation
     */
    public HoneyBees(double initialPopulation, double productivity) {
        super(initialPopulation, productivity, "Honigbiene");
        dailyFoodList = new ArrayList<>();
        winterFood = 0;
        setFood(5);
    }

    public HoneyBees(HoneyBees other) {
        super(other);
        this.winterFood = other.winterFood;
    }

    /**
     * Simulates winter effects on the colony.
     * Population is decreasing to a sixth of their size.
     * if the stored winterFood and the remaining food are enough, the colony survives.
     * postcondition: winterFood, Food, dailyFoodList are reseted, Population is updated
     */
    @Override
    public void calculateWinter() {
        super.setPopulation(getPopulation() / 6);
        winterFood += getFood();
        if (winterFood < 0.1 * super.getPopulation()) { //daily consumption for "one"
            setPopulation(0); //they die
        }
        dailyFoodList = new ArrayList<>();
        winterFood = 0;
        super.setFood(5);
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
        int rainhours = weatherData.getRainHours();
        int sunhours = weatherData.getSunHours();
        WeatherController.RainIntensity rainIntensity = weatherData.getRainIntensity();
        switch (rainIntensity) {
            case NONE:
                if (sunhours > 6) {flyingBees = getWorkingPopulation();}
                else {flyingBees = getWorkingPopulation() * 0.7;}
                break;
            case LIGHT:
                if (rainhours < 4) {flyingBees = getWorkingPopulation() * 0.3;}
                else {flyingBees = 0;}
                break;
            case MIDDLE: flyingBees = 0;
                break;
        }
        return flyingBees;
    }


    /**
     * creates a copy of the colony
     * @return
     */
    @Override
    public BaseBeeColony copy() {
        return new HoneyBees(this);
    }

    /**
     * creates a String that represents the colony
     * @return
     */
    @Override
    public String toString() {
        return String.format("\t %6.2f Bienen mit \tn: %6.2f Nahrung", getPopulation(), getFood());
    }

    /**
     * updates the size of the population depending on season and food
     * precondition: weatherData != null, foodList != null
     * postcondition: population is updated
     * @param weatherData
     * @param foodList
     */
    public void updatePopulation(SimulatedWeather weatherData, ArrayList<Double> foodList) {
        double sumFood = 0;
        this.dailyFoodList = foodList;
        for (double dailyFood : dailyFoodList) {
            sumFood += dailyFood;
        }
        if (sumFood / dailyFoodList.size() * 0.8 <= super.getFood()) {
            if (weatherData.getDate().isBefore(MonthDay.of(4, 30))) {
                setPopulation(getPopulation() * 1.5); //NOTE: wächst zw Apr-Mai schneller
            } else {setPopulation(getPopulation() * 1.1);}
        } else {setPopulation(getPopulation() * 0.95);}
    }

    /**
     * every species has its own characteristics that are in this method.
     * HoneyBees: between Aug-Oct they are storing a part of the gathered food for the winter.
     * precondition: weatherData != null, foodList != null
     * postcondition: winterFood and Food are updated if its Aug, Sep or Oct
     * @param weatherData
     * @param foodList
     */
    public void specialBeeActivity(SimulatedWeather weatherData, ArrayList<Double> foodList) {
        //NOTE: Aug-Okt, von täglicher "Ernte" prozentsatz zu winterFood abzweigen
        double tempFood;
        if (!foodList.isEmpty()) {
            tempFood = foodList.getLast();
        } else {tempFood = 0;}
        double foodDifference;
        if (!weatherData.getDate().isBefore(MonthDay.of(8, 1)) && !weatherData.getDate().isAfter(MonthDay.of(10, 31))) {
            foodDifference = super.getFood() - tempFood;
            winterFood += 0.5 * foodDifference;
            setFood(getFood() - 0.5 * foodDifference);
        }
    }
}
