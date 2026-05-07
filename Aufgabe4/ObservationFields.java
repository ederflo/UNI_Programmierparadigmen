import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Represents data of observation with a date, time, and description.
 * An observation can be marked as removed, after which it is considered invalid.
 */
public class ObservationFields {
    private final LocalDate date;
    private final LocalTime time;
    private final String description;
    private boolean removed;

    /**
     * pre-condition: date != null, time != null, description not empty
     */
    public ObservationFields(LocalDate date, LocalTime time, String description) {
        if (date == null || time == null || description == null || description.isEmpty())
            throw new IllegalArgumentException("date, time, or description must not be null");
        this.date = date;
        this.time = time;
        this.description = description;
        this.removed = false;
    }


    /**
     * Returns the date of an observation
     * @return date
     */
    public LocalDate getDate() {
        return date;
    }

    /**
     * Return the time of an observation
     * @return time
     */
    public LocalTime getTime() {
        return time;
    }

    /**
     * Returns the description of the observation
     * @return description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Returns whether the observation is still valid (not marked as removed).
     */
    public boolean valid() {
        return !removed;
    }

    /**
     * Marks this observation as removed, making it invalid in future checks.
     */
    public void remove() {
        removed = true;
    }
}
