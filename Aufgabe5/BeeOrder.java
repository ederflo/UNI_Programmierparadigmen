import java.util.Objects;

public class BeeOrder implements Ordered<Bee, Boolean> {

    @Override
    public Boolean before(Bee x, Bee y) {
        if (x == null || y == null) return null;
        String sx = x.toString();
        String sy = y.toString();
        return sx.length() < sy.length() ? Boolean.TRUE : null;
    }

    @Override
    public void setBefore(Bee x, Bee y) {
        if (before(x, y) == null) {
            throw new IllegalArgumentException(
                    "Cannot enforce " + x.getDescription() + " < " + y.getDescription() +
                            " because HoneyBee order is fixed alphabetically."
            );
        }
    }
}
