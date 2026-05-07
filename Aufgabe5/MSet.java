import java.util.Objects;

/**
 * Container mit partieller Ordnung und modifizierbaren Einträgen
 * Erweitert OSet um plus() und minus() Operationen
 * before() gibt Result-Objekt mit Sub-Container zurück.
 *
 * Invariante: Ordnungsbeziehungen sind azyklisch, Einträge sind eindeutig, size >= 0, wenn c!= null: Alle Beziehungen erfüllen c.before(x,<) != null
 */
public class MSet<E extends Modifiable<X, E>, X> extends OSet<E>{

    public MSet(Ordered<? super E, ?> orderRelation) {
        super(orderRelation);
    }

    /**
     * Erweitert alle Elemente in this um x und stellt Ordnungsbeziheung her.
     * Für jedes Element e: this.setBefore(e.add(x), e)
     *
     * pre condition: x != null
     * post condition: neues element erweitert um x für jedes Element in this, alten Beziehunge bleiben erhalten, Beziehung e' < e wurde hergestellt, size >= alte Size
     */
    public void plus(X x) {
        Objects.requireNonNull(x);
        for (E e : this) {
            this.setBefore(e.add(x), e);
        }
    }

    /**
     * Verkleinert alle Elemente in this um x und stellt Ordnungsbeziheung her.
     * Für jedes Element e: this.setBefore(e.add(x), e)
     *
     * pre condition: x != null
     * post condition: neues element verkleinert um x für jedes Element in this, alten Beziehunge bleiben erhalten, Beziehung e' < e wurde hergestellt, size >= alte Size
     */
    public void minus(X x) {
        Objects.requireNonNull(x);
        for (E e : this) {
            this.setBefore(e.subtract(x), e);
        }
    }
}