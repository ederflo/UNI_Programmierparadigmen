import java.util.ArrayList;

public interface BeeBehavior {
    void forageNectar(ArrayList<BasePlant> plants, SimulatedWeather weatherData);

    /**
     *  Simulates winter effects on the colony. winter affects every species differently.
     */
    void calculateWinter();

    String getName();

    double getPopulation();

    double getProductivity();

    double getFood();

    BaseBeeColony copy();
}
