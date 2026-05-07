import java.util.Iterator;

public interface CommunalBee extends SolitaryBee {

    /**
     * post-condition: returns iterator over all valid communal bees from same bee individual
     */
    Iterator<CommunalBee> communal();

    /** Indicates whether this bee lives communal. */
    boolean livesCommunal();

    @Override
    default boolean isCommunal() { return true; }
}
