import java.util.SplittableRandom;

public class RandomProviderBA {
    private static SplittableRandom rand;

    public static void init() {
        rand = new SplittableRandom();
    }

    public static void init(int seed) {
        rand = new SplittableRandom(seed);
    }

    public static SplittableRandom get() {
        if (rand == null)
            rand = new SplittableRandom();
        return rand;
    }

    public static double inRange(double min, double max) {
        return get().nextDouble(min, max);
    }
}