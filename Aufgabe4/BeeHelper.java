import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

public class BeeHelper {

    // etwas ineffizient, aber dafür leicht verständlich
    /**
     * finds all observations of the bee among all observations and stores it in a SortedSet
     * pre-condition: bee != null
     */
    public static SortedSet<Bee> findSameIndividuals(Bee bee) {
        SortedSet<Observation> observations = ObservationCollection.getObservations();
        SortedSet<Bee> sameIndividuals = new TreeSet<>(ObservationCollection.COMPARATOR);
        Queue<Bee> queue = new LinkedList<>();
        queue.add(bee);

        while(!queue.isEmpty()) {
            Bee current = queue.poll();

            if (sameIndividuals.contains(current))
                continue;
            sameIndividuals.add(current);

            for (Observation observation : observations) {
                if (observation instanceof Bee other) {
                    if (((other.getBefore() != null && other.getBefore().equals(current)) ||
                            (current.getBefore() != null && current.getBefore().equals(other)) ||
                            (current.getMarker() != null && other.getMarker() != null && current.getMarker().equals(other.getMarker())))
                            && !sameIndividuals.contains(other)) {
                        queue.add(other);
                    }
                }
            }
        }

        return sameIndividuals;
    }

    /**
     * returns an Iterator that contains all valid Observations of the bee in order (reverse is false) or reversed, in a specific time range if it is stated.
     * pre-condition: bee != null
     * @return Iterator<Observation>
     */
    public static Iterator<Bee> createSameBeeIterator(Bee bee, boolean reverse, LocalDateTime from, LocalDateTime to) {
        SortedSet<Bee> sameIndividuals = findSameIndividuals(bee);

        if (from != null && to != null) {
            sameIndividuals.removeIf(b -> {
                LocalDate date = b.getDate();
                LocalTime time = b.getTime();
                LocalDateTime dateTime = LocalDateTime.of(date, time);
                return (dateTime.isBefore(from) || dateTime.isAfter(to));
            });
        }

        if (reverse)
            sameIndividuals = sameIndividuals.reversed();

        return new BaseIterator<>(sameIndividuals);
    }
}
