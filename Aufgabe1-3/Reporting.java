import java.time.MonthDay;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * STYLE: neuer funktionaler Teil
 * Dieser funktionale Teil stellt verschieden Methoden zur Verfügung,
 * um ReportiungDay Objekte zu summieren, sortieren usw...
 *
 * Verwendet Higher-Order-Functions, Lambdas, Streams
 */
public class Reporting {

    private Reporting() {}

    private static Map<String, Double> sumByKey(List<ReportingDay> days, Function<ReportingDay, Map<String, Double>> function) {
        return days
                .stream()
                .flatMap(d -> function.apply(d).entrySet().stream())
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        Double::sum));
    }

    private static Map<String, Double> avgByKey(List<ReportingDay> days, Function<ReportingDay, Map<String, Double>> function) {
        Map<String, double[]> result = new LinkedHashMap<>();
        days.forEach(d -> function.apply(d).forEach((k,v) -> result.computeIfAbsent(k, __ -> new double[2])[0] += v));
        days.forEach(d -> function.apply(d).forEach((k,v) -> result.get(k)[1] += 1));
        return result
                .entrySet()
                .stream()
                .collect(Collectors.toMap(Map.Entry::getKey, e -> e.getValue()[0] / Math.max(1, e.getValue()[1])));
    }

    /**
     * preconditon: days != null
     * postcondition: days bleibt unverändert
     */
    public static Map<String, Double> avgPopulationPerPlant(List<ReportingDay> days) {
        return avgByKey(days, d -> d.populationByPlant);
    }

    /**
     * preconditon: days != null
     * postcondition: days bleibt unverändert
     */
    public static Map<String, Double> avgWorkingPercentagePerColony(List<ReportingDay> days) {
        Map<String, Double> populationSum = totalPopulationPerColony(days);
        Map<String, Double> workingSum = totalWorkingPercentagePerColony(days);

        return populationSum.keySet().stream().collect(Collectors.toMap(
                k -> k,
                k -> workingSum.getOrDefault(k, 0.0) / populationSum.getOrDefault(k, 0.0)
        ));
    }

    /**
     * preconditon: days != null
     * postcondition: days bleibt unverändert
     */
    public static Map<String, Double> totalWorkingPercentagePerColony(List<ReportingDay> days) {
        return sumByKey(days,d -> d.workingPopulationByColony);
    }

    /**
     * preconditon: days != null
     * postcondition: days bleibt unverändert
     */
    public static Map<String, Double> avgWorkingPopulationPerColony(List<ReportingDay> days) {
        return avgByKey(days, d -> d.workingPopulationByColony);
    }

    /**
     * preconditon: days != null
     * postcondition: days bleibt unverändert
     */
    public static Map<String, Double> avgPopulationPerColony(List<ReportingDay> days) {
        return avgByKey(days, d -> d.populationByColony);
    }

    /**
     * preconditon: days != null
     * postcondition: days bleibt unverändert
     */
    public static Map<String, Double> totalFoodPerColony(List<ReportingDay> days) {
        return sumByKey(days, d -> d.foodByColony);
    }

    /**
     * preconditon: days != null
     * postcondition: days bleibt unverändert
     */
    public static Map<String, Double> totalPopulationPerColony(List<ReportingDay> days) {
        return sumByKey(days, d -> d.populationByColony);
    }

    /**
     * preconditon: days != null
     * postcondition: days bleibt unverändert
     */
    public static Map<String, Double> percentageTotalFoodPerColony(List<ReportingDay> days) {
        Map<String, Double> totalFoodPerColony = totalFoodPerColony(days);
        double sumFood = totalFoodPerColony.values().stream().mapToDouble(Double::doubleValue).sum();
        return totalFoodPerColony.entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, e -> e.getValue() / sumFood));
    }

    /**
     * preconditon: days != null
     * postcondition: days bleibt unverändert
     */
    public static Map<String, Double> avgFoodPerColony(List<ReportingDay> days) {
        return avgByKey(days, d -> d.foodByColony);
    }

    /**
     * preconditon: days != null
     * postcondition: days bleibt unverändert
     */
    public static Map<String, List<Map.Entry<MonthDay, Double>>> topFivePopulationsPerPlant(List<ReportingDay> days) {
        Map<String, List<Map.Entry<MonthDay, Double>>> result = new LinkedHashMap<>();
        days.forEach(d -> d.populationByPlant.forEach((k,v) -> result.computeIfAbsent(k, __ -> new ArrayList<>()).add(Map.entry(d.date, v))));
        result.replaceAll((k,v) -> v.stream()
                .sorted((x, y) -> Double.compare(y.getValue(), x.getValue()))
                .limit(5).collect(Collectors.toList()));
        return result;
    }

    /**
     * preconditon: days != null
     * postcondition: days bleibt unverändert
     */
    public static void printWorkingPercentagePerColony(List<ReportingDay> days) {
        Map<String, Double> percentageWorking = avgWorkingPercentagePerColony(days);
        percentageWorking.entrySet().stream()
                .sorted((x, y) -> Double.compare(y.getValue(), x.getValue()))
                .forEach(e ->
                        System.out.println(e.getKey() + ": " +  String.format("%2.2f", e.getValue() * 100) + "%"));
    }
}

