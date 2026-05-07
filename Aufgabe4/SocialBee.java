import java.util.Iterator;

public interface SocialBee {

    /**
     * post-condition: returns iterator over all valid social bees from same bee individual
     */
    Iterator<SocialBee> social();

    /** Indicates whether this bee lives social. */
    boolean livesSocial();

    @Override
    default boolean isSocial() { return true; }
}
