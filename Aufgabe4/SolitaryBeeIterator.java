import java.util.Iterator;
import java.util.NoSuchElementException;

public class SolitaryBeeIterator implements Iterator<SolitaryBee> {

    private final Iterator<Bee> sameIndividuals;
    private SolitaryBee nextElement;

    /**
     * Creates an iterator over social-life observations for the given SolitaryBee.
     * pre-condition: bee != null
     */
    public SolitaryBeeIterator(SolitaryBee bee) {
        sameIndividuals = BeeHelper.createSameBeeIterator(bee , false, null, null);
    }

    /**
     * Returns {@code true} if the iteration has another element that satisfies:
     * -the bee is an instance of {@link SolitaryBee}
     * -{@link SolitaryBee#livesSolitary()} returns true
     *
     * The method advances the underlying iterator until a matching element
     * is found or no elements remain.
     */
    @Override
    public boolean hasNext() {
        while (sameIndividuals.hasNext() && nextElement == null) {
            Bee bee = sameIndividuals.next();
            if (bee.isSolitary()) {
                SolitaryBee temp = (SolitaryBee) bee;
                if (temp.livesSolitary())
                    nextElement = temp;
            }
        }
        return nextElement != null;
    }

    /**
     * Returns the next social observation of the same individual bee.
     *
     * @return the next SolitaryBee that meets the criteria
     * @throws NoSuchElementException if no more matching elements exist
     */
    @Override
    public SolitaryBee next() {
        if (!hasNext())
            throw new NoSuchElementException("No more elements");

        SolitaryBee result = nextElement;
        nextElement = null;
        return result;
    }
}
