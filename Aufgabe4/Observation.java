import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Iterator;

public interface Observation {

    /**
     * returns the date this observation was observed.
     */
    LocalDate getDate();

    /**
     * returns the time this observation was observed.
     */
    LocalTime getTime();

    /**
     * returns the description of this observation.
     */
    String getDescription();

    /**
     * post condition: Beobachtung wird als geöscht markiert. Kein Iterator gibt diese Observation zurück.
     */
    void remove();

    /**
     * checks if this bee should be ignored by the iterators or not.
     * is always true until remove() was executed.
     */
    boolean valid();

    /**
     * Iterator liefert alle früheren Beobachtungen absteigend sortiert vor this
     */
    Iterator<Observation> earlier();

    /**
     * Iterator liefert alle späteren Beobachtungen aufsteigend sortiert nach this
     */
    Iterator<Observation> later();

    default String print() {
        return "Eintrag [" +
                "Datum: **" + getDate().toString() + "**, " +
                "Zeit: **" + getTime().toString() + "**, " +
                "Valid: **" + valid() + "**, " +
                " Beschreibung: \"" + getDescription() + "\"" +
                "]";
    }
}
