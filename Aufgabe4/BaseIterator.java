import java.util.*;

public class BaseIterator<T extends Observation> implements Iterator<T> {
    private final List<T> items;
    private T nextElement;
    private int currentIdx = 0;

    /**
     * pre-condition: items != null
     */
    public BaseIterator(Collection<T> items) {
        this.items = new ArrayList<>(items);
    }

    /**
     * Determines whether there is another valid element in the iterator.
     * An element is considered available only if its valid() method returns true.
     *
     */
    @Override
    public boolean hasNext() {
        if (nextElement != null)
            return true;

        boolean foundElement = false;
        while (currentIdx < items.size() && !foundElement) {
            T item = items.get(currentIdx);
            if (item.valid()){
                foundElement = true;
                nextElement = item;
            }
            currentIdx++;
        }
        return foundElement;
    }

    /**
     * Returns the next valid element in the iteration.
     * @return next element
     * @throws NoSuchElementException if no more elements are available
     */
    @Override
    public T next() {
        if (!hasNext())
            throw new NoSuchElementException("No more elements");

        T result = nextElement;
        nextElement = null;
        return result;
    }
}
