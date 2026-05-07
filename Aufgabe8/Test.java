import java.io.IOException;

/*
   Aufgabenverteilung:
 * Sophie Nigl: ExecuteBA, Prozess-Management
 * David Hofauer: Thread-Synchronisation, Block-Management, Integration von BA
 * Florian Eder: Test-Szenarien, Logging
 */
public class Test {

    public static void main(String[] args) {
        Logger.clear();
        Logger.log("main", "starting BA");

        long start = System.currentTimeMillis();
        try {
            System.out.println("Starting Test 1 with 4 processes and k=1");
            firstTest();

            System.out.println("Starting Test 2 with 1 processes and k=6");
            secondTest();

            System.out.println("Starting Test 3 with 2 processes and k=3");
            thirdTest();

            long total = System.currentTimeMillis() - start;
            System.out.println("Total time: " + total / 1000 + " seconds");
        } catch (Exception e) {
            Logger.error("main", "BA failed", e);
            e.printStackTrace();
        }
    }

    private static void firstTest() throws IOException {
        Logger.log("main", "starting first test");

        FitnessFunction f = p -> {
            double x = p[0];
            double y = p[1];
            return Math.sin(x) * Math.cos(y) + Math.sin(3 * x) * Math.cos(3 * y);
        };

        double[][][] w = new double[][][] {
                { {-5, -2.5}, {-5, 5} },
                { {-2.5, 0},  {-5, 5} },
                { {0, 2.5},   {-5, 5} },
                { {2.5, 5},   {-5, 5} }
        };

        long start = System.currentTimeMillis();
        ExecuteBA.startProcesses(f, w, Double::compare, 10, 40, 20, 8, 8, 4, 0.1, 5, 4, 1);
        long total = System.currentTimeMillis() - start;

        String log = "first test done in " + total + " ms";
        System.out.println(log);
        Logger.log("main", log);
    }

    private static void secondTest() throws IOException {
        Logger.log("main", "starting second test");

        FitnessFunction f = p -> {
            double x = p[0];
            double y = p[1];
            double d1 = Math.sqrt((x - 1) * (x - 1)) + (y - 1) * (y - 1);
            double d2 = Math.sqrt((x + 1) * (x + 1)) + (y + 1) * (y + 1);
            return Math.exp(-d1*d1) + Math.exp(-d2*d2);
        };

        double[][][] w = new double[][][] {
                { {-3, 3}, {-3, 3} }
        };

        long start = System.currentTimeMillis();
        ExecuteBA.startProcesses(f, w, Double::compare, 15, 48, 24, 12, 12, 6, 0.15, 5, 6, 6);
        long total = System.currentTimeMillis() - start;

        String log = "second test done in " + total + " ms";
        System.out.println(log);
        Logger.log("main", log);
    }

    private static void thirdTest() throws IOException {
        Logger.log("main", "starting third test");

        FitnessFunction f = p -> {
            double x = p[0];
            double y = p[1];
            double a = 1 - x;
            double b = y - x*x;
            return -(a*a + 100*b*b);
        };

        double[][][] w = new double[][][] {
                { {-2, 0}, {-1, 3} },
                { {0, 2},  {-1, 3} }
        };

        long start = System.currentTimeMillis();
        ExecuteBA.startProcesses(f, w, Double::compare, 12, 36, 18, 9, 9, 6, 0.2, 5, 3, 3);
        long total = System.currentTimeMillis() - start;

        String log = "third test done in " + total + " ms";
        System.out.println(log);
        Logger.log("main", log);
    }
}
