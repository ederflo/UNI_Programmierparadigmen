/**
 * Klasse für unveränderbare Zahlen mit Modifiable Operationen
 *
 * Invariante: Value bleibt unverändert
 */
public class Num implements Modifiable<Num , Num> {

    private final Integer value;

    public Num(Integer value) {
        this.value = value;
    }

    public Num(Num other) {
        this.value = other.value;
    }

    @Override
    public Num add(Num number) {
        return new Num(value + number.value);
    }

    @Override
    public Num subtract(Num number) {
        return new Num(value - number.value);
    }

    public Num copy() {
        return new Num(this);
    }

    @Override
    public String toString() {
        return value.toString();
    }

    public Integer getValue() {
        return value;
    }
}
