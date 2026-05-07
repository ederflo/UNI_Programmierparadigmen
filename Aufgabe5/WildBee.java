/**
 * Wildbiene mit Längenangabe.
 *
 * Invariante: length bleibt unverändert
 */
public class WildBee extends Bee implements Modifiable<Integer, WildBee> {

    private final Integer length;

    public WildBee(String description, Integer length) {
        super(description);
        this.length = length;
    }

    public WildBee(WildBee other) {
        super(other.getDescription());
        length = other.getLength();
    }

    public Integer getLength() {
        return length;
    }

    @Override
    public String toString() {
        return getDescription() + "; length: " + length + "mm";
    }

    @Override
    public WildBee add(Integer value) {
        if (value != null && value > 0)
            return new WildBee(toString(), length + value);
        return this;
    }

    @Override
    public WildBee subtract(Integer value) {
        if(value != null && value > 0 && value < length)
            return new WildBee(toString(), length - value);
        return this;
    }

    public WildBee copy() {
        return new WildBee(this);
    }
}
