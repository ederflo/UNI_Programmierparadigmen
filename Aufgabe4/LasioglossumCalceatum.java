import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Iterator;

/**
 * Represents an observation of the wild social solitary bee species *Lasioglossum Calceatum*.
 *
 * An instance stores the date, time, and description of the observation,
 * optional metadata (marker, predecessor), and indicates whether the
 * bee lives solitary and/or is bred.
 *
 * Each created observation automatically registers itself in the
 * {@link ObservationCollection}.
 */
public class LasioglossumCalceatum implements WildBee, SolitaryBee, SocialBee {

    private final BeeFields beeFields;
    private final boolean livesSocial;
    private final boolean isBred;

    /**
     * pre-condition: date != null, time != null, description not empty
     */
    public LasioglossumCalceatum(LocalDate date, LocalTime time, String description, boolean isBred, boolean livesSocial, Bee before, Integer marker) {
        ObservationFields observationFields = new ObservationFields(date, time, description);
        beeFields = new BeeFields(observationFields, before, marker);
        this.livesSocial = livesSocial;
        this.isBred = isBred;
        ObservationCollection.add(this);
    }

    @Override
    public Iterator<SocialBee> social() {
        return new SocialBeeIterator(this);
    }

    @Override
    public boolean livesSocial() {
        return livesSocial;
    }

    @Override
    public Iterator<SolitaryBee> solitary() {
        return new SolitaryBeeIterator(this);
    }

    @Override
    public boolean livesSolitary() {
        return !livesSocial;
    }

    @Override
    public boolean isBred() {
        return isBred;
    }

    @Override
    public Iterator<WildBee> wild(boolean bred) {
        return new WildBeeIterator(this, bred);
    }

    @Override
    public Integer getMarker() {
        return beeFields.getMarker();
    }

    @Override
    public Bee getBefore() {
        return beeFields.getBefore();
    }

    @Override
    public Iterator<Bee> sameBee() {
        return BeeHelper.createSameBeeIterator(this, false, null, null);
    }

    @Override
    public Iterator<Bee> sameBee(boolean reverse) {
        return BeeHelper.createSameBeeIterator(this, reverse, null, null);
    }

    @Override
    public Iterator<Bee> sameBee(LocalDateTime from, LocalDateTime to) {
        return BeeHelper.createSameBeeIterator(this, false, from, to);
    }

    @Override
    public LocalDate getDate() {
        return beeFields.getDate();
    }

    @Override
    public LocalTime getTime() {
        return beeFields.getTime();
    }

    @Override
    public String getDescription() {
        return beeFields.getDescription();
    }

    @Override
    public void remove() {
        beeFields.remove();
    }

    @Override
    public boolean valid() {
        return beeFields.valid();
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
