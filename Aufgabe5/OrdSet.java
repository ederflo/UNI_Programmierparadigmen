import java.util.Iterator;

/**
 * Generisches Interface für Container mit partieller Ordnung
 *
 * Invariante: Ordnungsbeziehungen sind azyklisch, Einträge sind eindeutig, size >= 0, wenn c!= null: Alle Beziehungen erfüllen c.before(x,<) != null
 */
public interface OrdSet<E, R> extends Iterable<E>, Ordered<E, R> {

    /**
     * Prüft ob alle Ordnungsbeziehungen mit gegebenen c kompatibel siond
     *
     * post conditions: this.orderRelation = c, this bleibt unverändert
     *
     * @throws IllegalArgumentException wenn mindestens eine Beziehung nicht mit c kompatibel ist
     */
    void check(Ordered<? super E, ?> c);

    /**
     * Setzt c als neue orderRelation und entfernt alle nicht kompatiblen Beziehungen
     *
     * post condition: this.orderRelation = c, alle Beziehungen erfüllen c.before(x,<) != null, size bleibt unverändert
     */
    void checkForced(Ordered<? super E, ?> c);

    /**
     * Gibt Iterator über alle Einträge in beliebiger Reihenfolge
     */
    Iterator<E> iterator();

    /**
     * Gibt die Anzahl der Aktuell gespeicherten Einträge zurück
     *
     * post condition: result >= 0, this bleibt unverändert
     */
    int size();
}
