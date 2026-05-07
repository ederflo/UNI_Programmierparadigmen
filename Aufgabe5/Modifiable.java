/** Generisches Interface für modifizierbare Objekte
 * Invariante: Alle Operationen sind nicht-destruktiv. Also this bleibt unverändert.
 */
public interface Modifiable<X, T> {

    /**
     * Gibt ein neues Objekt, welches this um x erweitert zurück
     * Wenn die Erweiterung möglich ist, gibt es ein neues Objekt zurück,
     * anderenfalls wird this zurückgegeben.
     *
     * post condition: this bleibt unverändert, x ist unverändert, result != null
     */
    T add(X x);

    /**
     * Gibt ein neues Objekt, welches this um x vermindert zurück
     * Wenn die Verminderung möglich ist, gibt es ein neues Objekt zurück,
     * anderenfalls wird this zurückgegeben.
     *
     * post condition: this bleibt unverändert, x ist unverändert, result != null
     */
    T subtract(X x);
}
