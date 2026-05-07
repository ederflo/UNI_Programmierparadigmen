import java.util.Objects;

public class WildBeeOrder implements Ordered<WildBee, Boolean> {
    @Override
    public Boolean before(WildBee x, WildBee y) {
        Objects.requireNonNull(x);
        Objects.requireNonNull(y);

        return x.getLength() < y.getLength() ? Boolean.TRUE : null;
    }

    @Override
    public void setBefore(WildBee x, WildBee y) {
        Objects.requireNonNull(x);
        Objects.requireNonNull(y);

        if (x == y) {
            throw new IllegalArgumentException("x and y must be different HoneyBee objects");
        }

        if (before(x, y) == null) {
            throw new IllegalArgumentException(
                    "Cannot enforce " + x.getLength() + " < " + y.getLength() +
                            " because of the WildBeeOrder"
            );
        }
    }
}
