import java.util.Objects;

public class HoneyBeeOrder implements Ordered<HoneyBee, Boolean> {

    @Override
    public Boolean before(HoneyBee x, HoneyBee y) {
        Objects.requireNonNull(x);
        Objects.requireNonNull(y);

        boolean cmp = x.compareStrings(y.sort());
        return cmp ? false : null;
    }

    @Override
    public void setBefore(HoneyBee x, HoneyBee y) {
        Objects.requireNonNull(x);
        Objects.requireNonNull(y);

        if (x == y) {
            throw new IllegalArgumentException("x and y must be different HoneyBee objects");
        }

        if (before(x, y) == null) {
            throw new IllegalArgumentException(
                    "Cannot enforce " + x.getDescription() + " < " + y.getDescription() +
                            " because HoneyBee order is fixed alphabetically."
            );
        }
    }
}
