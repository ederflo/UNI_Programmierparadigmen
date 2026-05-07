import java.util.Objects;

public class NumOrder implements Ordered<Num, Boolean> {

    @Override
    public Boolean before(Num x, Num y) {
        Objects.requireNonNull(x);
        Objects.requireNonNull(y);

        return x.getValue() < y.getValue() ? Boolean.TRUE : null;
    }

    @Override
    public void setBefore(Num x, Num y) {
        Objects.requireNonNull(x);
        Objects.requireNonNull(y);

        if (x == y) {
            throw new IllegalArgumentException("x and y must be different Num objects");
        }

        if (before(x, y) == null) {
            throw new IllegalArgumentException(
                    "Cannot enforce " + x.getValue() + " < " + y.getValue() +
                            " because of the NumOrder"
            );
        }
    }
}
