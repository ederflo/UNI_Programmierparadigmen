/** STYLE: OO — Nominal abstraction & polymorphism.
 * Defines the contract for all plant populations.
 * Benefits: high cohesion of plant logic, loose coupling to the simulator, clear subtyping (Flower/Tree).
 */
public interface PlantBehavior {

    /**
     * precondition: weatherData != null
     * postcondition: daily vars are set correctly
     */
    void calculateDay(SimulatedWeather weatherData);

    /**
     * precondition: weatherData != null
     * postcondition: daily vars are set correctly
     */
    void pollinate(SimulatedWeather weatherData);

    /**
     * postcondition: the period is reset
     */
    void calculateWinter();

    /**
     * precondition: desired >= 0
     * postcondition: result >= 0, visitsToday increases <= desired
     */
    double consumeAndVisit(int desired, Class<? extends BaseBeeColony> beeType);

    double getPopulation();

    double getFloweringProportion();

    BasePlant copy();
}
