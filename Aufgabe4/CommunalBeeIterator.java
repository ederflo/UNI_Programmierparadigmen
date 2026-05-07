import java.util.Iterator;
import java.util.NoSuchElementException;

public class CommunalBeeIterator implements Iterator<CommunalBee> {

    private final Iterator<Bee> sameIndividuals;
    private CommunalBee nextElement;

    /**
     * pre-condition: bee != null
     */
    public CommunalBeeIterator(CommunalBee bee) {
        sameIndividuals = BeeHelper.createSameBeeIterator(bee , false, null, null);
    }

    /**
     * checks if there is a CommunalBee left.
     */
    @Override
    public boolean hasNext() {
        while (sameIndividuals.hasNext() && nextElement == null) {
            Bee bee = sameIndividuals.next();
            if (bee.isCommunal()) {
                CommunalBee temp = (CommunalBee) bee;
                if (temp.livesCommunal())
                    nextElement = temp;
            }
        }
        return nextElement != null;
    }

    /**
     * Returns the next valid element in the iteration.
     * @return next element
     * @throws NoSuchElementException if no more elements are available
     */
    @Override
    public CommunalBee next() {
        if (!hasNext())
            throw new NoSuchElementException("No more elements");

        CommunalBee result = nextElement;
        nextElement = null;
        return result;
    }
}
