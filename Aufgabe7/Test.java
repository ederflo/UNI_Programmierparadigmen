import java.time.Duration;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Arbeitseinteilung:
 * BeeAlgorithm: Eder Florian, Hofauer David
 * Test: Nigl Sophie
 */

public class Test {

    public static void main(String[] args) {
        RandomProvider.init(1234);

        double[][][] w = new double[][][]
        {
                {
                        {0.0, 5}, // x
                        {0, 15} // y
                },
                {
                        {5, 10}, // x
                        {15, 30}  // y
                },
        };

        // Sinus Maximum
        optimize((x) -> Math.sin(Math.toRadians(x[0])),
                new double[][] { {-1800.0, 1800.0} },
                (x1, x2) -> Double.compare(x2, x1),
                1000, 30, 12, 4, 8, 3, 0.15, 10, "Sinus Maximum");

        System.out.println("\n\n");

        // TODO
        //f(x) = 10^(-10)*((x/1.5)^4) - 2*10^(-9)*((x/1.5)^3) - 0.0015((x/1.5)^2) + 0.3*(x/1.5) + 1700
        //roots: [-5719.9, 0], [-1501.0, 0], [1859, 0], [5392.0, 0]
        optimize((x) -> ((1e-10/Math.pow(1.5, 4))*Math.pow(x[0],4) - (2e-9/Math.pow(1.5 ,3)) * Math.pow(x[0],3)
                        - 0.0015/Math.pow(1.5, 2) * Math.pow(x[0],2) + 0.3/1.5 * x[0] + 1700),
                new double[][] { {-6000.0, 6000.0} },
                Comparator.comparingDouble(Math::abs),
                1500, 30, 12, 4, 8, 3, 0.3, 12, "Polynom Roots");

        System.out.println("\n\n");

        // TODO
        //Minimum of: f(x) = (x/100 + 7)^2 * (x/100 - 7)^2 - 950
        //Minimums [700, -950], [-700, -950]
        optimize((x) -> ((Math.pow((x[0]/100) + 7, 2) * Math.pow((x[0]/100) - 7, 2)) - 950),
                new double[][] { {-1500.0, 1500.0} },
                Double::compare,
                1000, 50, 12, 4, 15, 5, 0.23, 8, "Minimum of Polynomial (Double Well)");

        optimize((x) -> Math.sin(x[0]) + Math.sin(x[1]),
                new double[][] { {-10.0, 10.0}, {-10.0, 10.0} }, // 2D!
                Comparator.naturalOrder(),
                1000, 40, 15, 5, 10, 4, 0.2, 10, "2D Sine Function");

        optimize((x) -> Math.pow(x[0]*x[0] + x[1] - 11, 2) +
                        Math.pow(x[0] + x[1]*x[1] - 7, 2),
                new double[][] { {-5.0, 5.0}, {-5.0, 5.0} },
                Comparator.naturalOrder(),
                1500, 40, 15, 5, 12, 4, 0.2, 10, "Himmelblau Function");
    }

    private static void optimize(Function<double[], Double> func,
                                 double[][] w, // w length is a
                                 Comparator<Double> c,
                                 int t,
                                 int n,
                                 int m,
                                 int e,
                                 int p,
                                 int q,
                                 double s, // Feldgröße
                                 int r, String name) {
        System.out.println("-------------- " + name + " --------------");

        LocalTime start = LocalTime.now();
        List<BeesAlgorithm.OptimizationResult> results = BeesAlgorithm.optimize(func, w, c, t, n, m, e, p, q, s, r);

        LocalTime end = LocalTime.now();
        System.out.println("Elapsed time: " + Duration.between(start, end).toSeconds() + " seconds (" + Duration.between(start, end).toMillis() + "ms)");
        System.out.printf("Top %d optimization results:%n", r);

        results.stream().limit(r).forEach(x -> {
            System.out.println("\t" + x);
        });
    }
}
