import java.util.*;

public class ObservationCollection {
    // identityHashCode nicht optimal, aber wir brauchen eine Unterscheidung, damit Beobachtungen mit selbem Datum und Uhrzeit eingetragen werden können. Alternative: eindeutige ID
    public static final Comparator<Observation> COMPARATOR = Comparator.comparing(Observation::getDate).thenComparing(Observation::getTime).thenComparing(System::identityHashCode);

    private static final SortedSet<Observation> OBSERVATIONS = new TreeSet<>(COMPARATOR);

    /**
     * pre-condition: observation != null
     * post-condition: observation is in data set
     */
    public static void add(Observation observation) {
        OBSERVATIONS.add(observation);
    }

    /**
     * Returns a new TreeSet of the Observation
     */
    public static SortedSet<Observation> getObservations() {
        return new TreeSet<>(OBSERVATIONS);
    }

    /**
     * Returns an Iterator of observations, that took place before the given observation
     */
    public static Iterator<Observation> getEarlierIterator(Observation observation) {
        if (!OBSERVATIONS.contains(observation))
            return new BaseIterator<>(Collections.emptyList());

        return new BaseIterator<>(OBSERVATIONS.headSet(observation).reversed());
    }

    /**
     * Returns an Iterator of observations, that took place after the given observation
     */
    public static Iterator<Observation> getLaterIterator(Observation observation) {
        if (!OBSERVATIONS.contains(observation))
            return new BaseIterator<>(Collections.emptyList());

        Iterator<Observation> iter = OBSERVATIONS.tailSet(observation).iterator();
        iter.next();
        if (!iter.hasNext())
            return new BaseIterator<>(Collections.emptyList());
        return new BaseIterator<>(OBSERVATIONS.tailSet(iter.next()));
    }
}
