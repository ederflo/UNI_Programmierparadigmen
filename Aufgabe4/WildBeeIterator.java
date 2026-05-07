import java.util.Iterator;
import java.util.NoSuchElementException;

public class WildBeeIterator implements Iterator<WildBee> {

    private final Iterator<Bee> sameIndividuals;
    private WildBee nextElement;
    private final boolean onlyBred;

    /**
     * Creates an iterator over all the observations of the Wildbee.
     * pre-condition: bee != null
     * @param bee   a WildBee whose observation chain should be iterated
     * @param bred  if {@code true}, this iterator returns only bred WildBees;
     *              if {@code false}, it returns only non-bred (wild) WildBees
     */
    public WildBeeIterator(WildBee bee, boolean bred) {
        sameIndividuals = BeeHelper.createSameBeeIterator(bee , false, null, null);
        this.onlyBred = bred;
    }

    /**
     * Returns {@code true} if the iteration has another element that satisfies:
     * -the bee is an instance of {@link WildBee}
     * -{@link WildBee#isBred()} returns true
     *
     * The method advances the underlying iterator until a matching element
     * is found or no elements remain.
     */
    @Override
    public boolean hasNext() {
        while (sameIndividuals.hasNext() && nextElement == null) {
            Bee bee = sameIndividuals.next();
            if (bee.isWild()) {
                WildBee temp = (WildBee) bee;
                if ((onlyBred && temp.isBred()) || (!onlyBred && !temp.isBred())) {
                    nextElement = temp;
                }
            }
        }
        return nextElement != null;
    }

    /**
     * Returns the next social observation of the same individual bee.
     *
     * @return the next WildBeeIterator that meets the criteria
     * @throws NoSuchElementException if no more matching elements exist
     */
    @Override
    public WildBee next() {
        if (!hasNext())
            throw new NoSuchElementException("No more elements");

        WildBee result = nextElement;
        nextElement = null;
        return result;
    }
}
