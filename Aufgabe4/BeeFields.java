import java.time.LocalDate;
import java.time.LocalTime;

public class BeeFields {
    private final ObservationFields observationFields;
    private final Integer marker;
    private final Bee before;

    /**
     * pre-condition: observationFields != null
     */
    public BeeFields(ObservationFields observationFields, Bee before, Integer marker) {
        this.observationFields = observationFields;
        if (before != null && before.getMarker() != null && !before.getMarker().equals(marker)) {
            this.marker = before.getMarker();
        } else {this.marker = marker;}
        this.before = before;
    }

    /**
     * returns the marker of this bee.
     */
    public Integer getMarker() {
        return marker;
    }

    /**
     * returns which prior observation of this bee this observation is connected to.
     */
    public Bee getBefore() {
        return before;
    }

    /**
     * returns the date this observation was observed.
     */
    public LocalDate getDate() {
        return observationFields.getDate();
    }

    /**
     * returns the time this observation was observed.
     */
    public LocalTime getTime() {
        return observationFields.getTime();
    }

    /**
     * returns the description of this bee.
     */
    public String getDescription() {
        return observationFields.getDescription();
    }

    /**
     * checks if this bee should be ignored by the iterators or not.
     * is always true until remove() was executed.
     */
    public boolean valid() {
        return observationFields.valid();
    }

    /**
     * afterward this bee is ignored by the iterators.
     */
    public void remove() {
        observationFields.remove();
    }
}
