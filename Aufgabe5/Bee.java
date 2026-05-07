/**
 * Basisklasse für Bienenbeobachtungen
 *
 * Invariante: description bleibt unverändert
 */
public class Bee {
    private final String description;

    public Bee(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        return description + "; length: " + description.length();
    }
}