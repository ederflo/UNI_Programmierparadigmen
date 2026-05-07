import java.time.LocalDateTime;
import java.util.Iterator;

public interface Bee extends Wasp, Pollinator {

    /** Returns the marker associated with this observation, or null. */
    Integer getMarker();

    /** Returns the predecessor observation, if one exists. */
    Bee getBefore();

    /**
     * Iterator liefert alle Bienen eines gleichen Individums aufsteigend sortiert
     */
    Iterator<Bee> sameBee();

    /**
     * Iterator liefert alle Bienen eines gleichen Individums absteigend sortiert
     */
    Iterator<Bee> sameBee(boolean reverse);

    /**
     * Iterator liefert alle Bienen eines gleichen Individums zeitlich begrenzt aufsteigend sortiert
     */
    Iterator<Bee> sameBee(LocalDateTime from, LocalDateTime to);

    default boolean isWild() { return false; }

    default boolean isSocial() { return false; }

    default boolean isSolitary() { return false; }

    default boolean isCommunal() { return false; }

    @Override
    default String print() {
        return "Eintrag [" +
                "Datum: **" + getDate().toString() + "**, " +
                "Zeit: **" + getTime().toString() + "**, " +
                "Valid: **" + valid() + "**, " +
                "Markierung: " + getMarker() + "," +
                " BeforeBee:" + (getBefore() != null ? getBefore().print() : " null") + "," +
                " Beschreibung: \"" + getDescription() + "\"" +
                "]";
    }
}
