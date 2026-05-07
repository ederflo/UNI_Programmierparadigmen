import java.util.Iterator;
import java.util.NoSuchElementException;

public class SocialBeeIterator implements Iterator<SocialBee> {

    private final Iterator<Bee> sameIndividuals;
    private SocialBee nextElement;

    /**
     * Creates an iterator over social-life observations for the given SocialBee.
     * pre-condition: bee != null
     */
    public SocialBeeIterator(SocialBee bee) {
        sameIndividuals = BeeHelper.createSameBeeIterator(bee , false, null, null);
    }

    /**
     * Returns {@code true} if the iteration has another element that satisfies:
     * -the bee is an instance of {@link SocialBee}
     * -{@link SocialBee#livesSocial()} returns true
     *
     * The method advances the underlying iterator until a matching element
     * is found or no elements remain.
     */
    @Override
    public boolean hasNext() {
        while (sameIndividuals.hasNext() && nextElement == null) {
            Bee bee = sameIndividuals.next();
            if (bee.isSocial()) {
                SocialBee temp = (SocialBee) bee;
                if (temp.livesSocial())
                    nextElement = temp;
            }
        }
        return nextElement != null;
    }

    /**
     * Returns the next social observation of the same individual bee.
     *
     * @return the next SocialBee that meets the criteria
     * @throws NoSuchElementException if no more matching elements exist
     */
    @Override
    public SocialBee next() {
        if (!hasNext())
            throw new NoSuchElementException("No more elements");

        SocialBee result = nextElement;
        nextElement = null;
        return result;
    }
}
