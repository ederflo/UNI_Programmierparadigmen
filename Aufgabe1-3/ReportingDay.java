import java.time.MonthDay;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

// Just a simple DTO
public final class ReportingDay {
    public final MonthDay date;
    public final Map<String, Double> populationByPlant; // plant -> nectar
    public final Map<String, Double> populationByColony;  // colony -> population  >= 0// >= 0
    public final Map<String, Double> workingPopulationByColony;  // colony -> workingPopulation  >= 0// >= 0
    public final Map<String, Double> foodByColony;  // colony -> food  >= 0

    public ReportingDay(MonthDay date, Map<String, Double> populationByPlant, Map<String, Double> populationByColony, Map<String, Double> workingPopulationByColony, Map<String, Double> foodByColony) {
        this.date = date;
        this.populationByPlant = Collections.unmodifiableMap(new LinkedHashMap<>(populationByPlant));
        this.populationByColony = Collections.unmodifiableMap(new LinkedHashMap<>(populationByColony));
        this.workingPopulationByColony = Collections.unmodifiableMap(new LinkedHashMap<>(workingPopulationByColony));
        this.foodByColony  = Collections.unmodifiableMap(new LinkedHashMap<>(foodByColony));
    }
}
