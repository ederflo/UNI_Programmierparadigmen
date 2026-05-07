import java.util.*;
import java.util.function.Function;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * Implementiert den Bees Algorithmus als funktionale Optimierungsmethode.
 * Die Optimierungsrichtung (Minimum / Maximum) wird ausschließlich
 * über den übergebenen Comparator bestimmt.
 */
public class BeesAlgorithm {

    /**
     * Repräsentiert ein bewertetes Ergebnis der Optimierung:
     * einen Punkt im Suchraum (params) und den zugehörigen Funktionswert (value).
     */
    public static class OptimizationResult {
        public double value;
        public double[] params;

        public OptimizationResult(double value, double[] params) {
            this.value = value;
            this.params = params;
        }

        @Override
        public String toString() {
            return "value=" + value + ", position=" + Arrays.toString(params);
        }

        public static Comparator<OptimizationResult> comparator(Comparator<Double> comparator) {
            return (x1, x2) -> comparator.compare(x1.value, x2.value);
        }
    }

    /**
     * Führt den Bees Algorithmus aus und gibt die besten gefundenen Stellen zurück.
     *
     * Die Methode arbeitet populationsbasiert:
     * - Elite- und gute Felder werden lokal weiter untersucht
     * - übrige Felder werden durch zufällige Kundschafterinnen ersetzt
     *
     * Die Bewertung der Ergebnisse erfolgt ausschließlich über den Comparator c.
     */
    public static List<OptimizationResult> optimize(Function<double[], Double> func,
                                             double[][] w, // w length is a
                                             Comparator<Double> c, // Vergleichsfunktion, die die bessere von zwei Zahlen ermittelt
                                             int t, //Anzahl der Suchschritte nach denen abgebrochen wird
                                             int n, //Anzahl der Kundschafterinnen
                                             int m, //Anzahl der Felder, die (weiter) untersucht werden (m < n)
                                             int e, //Anzahl exzellenter Felder, die sehr genau untersucht werden(e < m)
                                             int p, //Anzahl der für ein exzellentes Feld rekrutierten Bienen
                                             int q, //Anzahl der fü ein anderes Feld rekrutierten Bienen (q < p)
                                             double s, // Größe der Felder relativ zum untersuchten Bereich
                                             int r) //Anzahl der am Ende zurückzugebenden besten gefundenen Stellen
    {
        //erzeugt eine zufällige Population von Scouts und sortiert sie
        List<OptimizationResult> scouts = IntStream.range(0, n)
                .mapToObj(x -> getRandomResult(func, w))
                .sorted(OptimizationResult.comparator(c))
                .collect(Collectors.toCollection(ArrayList::new));

        // transformiert eine Population in die nächste Generation
        // gemäß den Regeln des Bees Algorithmus
        UnaryOperator<List<OptimizationResult>> BA = currentPopulation -> {
            List<OptimizationResult> excellentResult = currentPopulation.stream().limit(e).toList();
            List<OptimizationResult> goodResult = currentPopulation.stream().skip(e).limit(m - e).toList();

            List<OptimizationResult> excellentImproved = excellentResult.stream()
                    .map(x -> localSearch(x, s, w, p, c, func))
                    .toList();

            List<OptimizationResult> goodImproved = goodResult.stream()
                    .map(x -> localSearch(x, s, w, q, c, func))
                    .toList();

            int newScoutCount = n - excellentImproved.size() - goodImproved.size();

            List<OptimizationResult> newScouts = IntStream.range(0, Math.max(0, newScoutCount))
                    .mapToObj(i -> getRandomResult(func, w))
                    .toList();

            return Stream.of(excellentImproved, goodImproved, newScouts)
                    .flatMap(List::stream)
                    .sorted(OptimizationResult.comparator(c))
                    .collect(Collectors.toCollection(ArrayList::new));
        };

        // iteriert den Bees Algorithmus t-mal und behält die letzte Population
        List<OptimizationResult> result = Stream.iterate(scouts, BA)
                .limit((long) t + 1)
                .reduce((prev, next) -> next)
                .orElse(scouts);

        // gibt die r besten gefundenen Ergebnisse zurück
        return result.stream()
                .limit(Math.min(r, result.size()))
                .toList();
    }

    /**
     * Führt eine lokale Suche um ein einzelnes Feld durch.
     *
     * Die Kandidatenmenge besteht aus:
     * - der ursprünglichen Kundschafterin
     * - sowie allen rekrutierten Bienen in ihrer Nachbarschaft
     *
     * Zurückgegeben wird ausschließlich das beste Ergebnis
     * gemäß dem übergebenen Comparator.
     */
    private static OptimizationResult localSearch(OptimizationResult current, double s, double[][] w, int countScouts, Comparator<Double> comparator, Function<double[], Double> func) {
        return Stream.concat(
                        Stream.of(current),
                        IntStream.range(0, countScouts)
                                .mapToObj(i -> {
                                    double[] params = neighbourParams(current, s, w);
                                    double value = func.apply(params);
                                    return new OptimizationResult(value, params);
                                })
                )
                .min(OptimizationResult.comparator(comparator))
                .orElse(current);
    }

    /**
     * erzeugt einen zufälligen Punkt im Suchraum
     */
    private static OptimizationResult getRandomResult(Function<double[], Double> func, double[][] w) {
        double[] params = Arrays.stream(w).mapToDouble(x -> RandomProvider.inRange(x[0], x[1])).toArray();
        return new OptimizationResult(func.apply(params), params);
    }

    /**
     * begrenzt einen Wert auf den erlaubten Suchbereich
     */
    private static double clamp(double x, double min, double max) {
        if(x < min) return min;
        else if(x > max) return max;
        return x;
    }

    /**
     * erzeugt einen zufälligen Nachbarn innerhalb eines lokalen Feldes
     */
    private static double neighbourValue(double current, double min, double max, double s) {
        double range = max - min;
        double delta = RandomProvider.inRange(-(s * range), s * range);
        double candidate = current + delta;
        return clamp(candidate, min, max);
    }

    /**
     * erzeugt einen vollständigen Nachbarschaftsvektor für ein Feld
     */
    private static double[] neighbourParams(OptimizationResult current, double s, double[][] w) {
        int dim = w.length;
        return IntStream.range(0, dim).mapToDouble(x -> neighbourValue(current.params[x], w[x][0], w[x][1], s)).toArray();
    }
}
