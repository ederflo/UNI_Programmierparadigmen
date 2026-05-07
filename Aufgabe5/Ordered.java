/**
 * Generisches Interface für Ordnungsbeziehungen
 *
 * Invariante: Beziehungen sind azyklisch
 */
public interface Ordered<E, R> {

    /**
     * Prüft ob x in der Ordnung vor y kommt
     * Wenn x vor y kommt, wird ein Ergebnis != null zurückgegeben.
     * Anderenfalls wird null zurückgegeben.
     *
     * pre condition: x != null, y != null
     * post condition: this und x und y bleiben unverändert
     */
    R before(E x, E y);

    /**
     * Ändert this so ab, dass x vor y in der Ordnung steht
     * Wenn eine spezifische Ordnung vorliegt, muss diese erfüllt sein.
     * Ansonsten wird IllegalArgumentException geworfen.
     *
     * pre condition: x != null, y != null, x != y
     * post condition: x steht in der Ordnung vor y, x und y bleiben unverändert
     *
     * @throws IllegalArgumentException
     */
    void setBefore(E x, E y);
}
