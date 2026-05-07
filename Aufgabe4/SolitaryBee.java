import java.util.Iterator;

public interface SolitaryBee extends WildBee {

    /**
     * post-condition: returns iterator over all valid solitary bees from same bee individual
     */
    Iterator<SolitaryBee> solitary();

    /** Indicates whether this bee lives solitary. */
    boolean livesSolitary();

    @Override
    default boolean isSolitary() { return true; }
}
