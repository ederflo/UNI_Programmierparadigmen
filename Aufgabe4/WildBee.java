import java.util.Iterator;

public interface WildBee {

    /** Indicates whether this bee was bred. */
    boolean isBred();

    /**
     * post-condition: returns iterator over all wild bees from same bee individual with given bred value
     */
    Iterator<WildBee> wild(boolean bred);

    @Override
    default boolean isWild() { return true; }
}
