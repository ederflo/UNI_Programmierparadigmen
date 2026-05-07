import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Iterator;

/**
 * Represents an observation of the species *Flowerfly*.
 *
 * An instance stores the date, time, and description of the observation.
 *
 * Each created observation automatically registers itself in the
 * {@link ObservationCollection}.
 */
public class FlowerFly implements Pollinator {

    private final ObservationFields fields;

    /**
     * pre-condition: date != null, time != null, description not empty
     */
    public FlowerFly(LocalDate date, LocalTime time, String description) {
        fields = new ObservationFields(date, time, description);
        ObservationCollection.add(this);
    }

    @Override
    public LocalDate getDate() {
        return fields.getDate();
    }

    @Override
    public LocalTime getTime() {
        return fields.getTime();
    }

    @Override
    public String getDescription() {
        return fields.getDescription();
    }

    @Override
    public void remove() {
        fields.remove();
    }

    @Override
    public boolean valid() {
        return fields.valid();
    }

    @Override
    public Iterator<Observation> earlier() {
        return ObservationCollection.getEarlierIterator(this);
    }

    @Override
    public Iterator<Observation> later() {
        return ObservationCollection.getLaterIterator(this);
    }
}
