import java.io.Serializable;

/**
 * Funktionales Interface zur Definition der zu optimierenden Funktion (Fitnessfunktion).
 * <p>
 * Dieses Interface erbt von {@link Serializable}, damit die Funktion (oder ein Lambda-Ausdruck)
 * über einen Datenstrom (z. B. von einem Master-Prozess an den Worker) gesendet werden kann.
 * </p>
 */
@FunctionalInterface
public interface FitnessFunction extends Serializable {

    /**
     * Berechnet den Fitnesswert
     * @param x Ein Array von double-Werten, das die Position der Biene im n-dimensionalen Raum darstellt.
     *      * Die Länge des Arrays entspricht der Dimension des Suchraums (DIM).
     * @return Der berechnete Fitnesswert
     */
    double apply(double[] x);
}