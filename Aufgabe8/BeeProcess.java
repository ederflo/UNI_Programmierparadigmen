import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.Serializable;
import java.util.*;

/**
 * Implementierung des Bienen-Algorithmus (Bees Algorithm) zur Optimierung
 * mit paralleler Verarbeitung über mehrere Worker-Threads.
 */
public class BeeProcess {
    private static final Object lock = new Object();
    private static List<Bee> population = new ArrayList<>();
    private static LinkedList<List<Bee>> taskQueue = new LinkedList<>();
    private static int finishedThreads = 0;
    private static int currentIteration = 0;
    private static volatile boolean finished = false;

    private static int NUM_THREADS_K;
    private static int T_ITERATIONS;
    private static int BLOCK_SIZE_B;
    private static int R_RESULTS;

    private static int N, M, E, P, Q;
    private static double S;
    private static int DIM;
    private static double[][]ranges;

    private static FitnessFunction fitnessFunc;

    public static void main(String[] args) {

        int idx = 0;

        DIM = Integer.parseInt(args[idx++]);

       ranges = new double[DIM][2];
        for (int d = 0; d < DIM; d++) {
            ranges[d][0] = Double.parseDouble(args[idx++]);
            ranges[d][1] = Double.parseDouble(args[idx++]);
        }

        NUM_THREADS_K = Integer.parseInt(args[idx++]);
        T_ITERATIONS  = Integer.parseInt(args[idx++]);
        N = Integer.parseInt(args[idx++]);
        M = Integer.parseInt(args[idx++]);
        E = Integer.parseInt(args[idx++]);
        P = Integer.parseInt(args[idx++]);
        Q = Integer.parseInt(args[idx++]);
        S = Double.parseDouble(args[idx++]);
        BLOCK_SIZE_B = Integer.parseInt(args[idx++]);
        R_RESULTS = Integer.parseInt(args[idx++]);

        for (int d = 0; d < DIM; d++) {
            if (ranges[d][0] >= ranges[d][1]) {
                System.err.println("INVALID RANGE dim " + d + ": " + ranges[d][0] + " .. " + ranges[d][1]);
                return;
            }
        }

        try {
            ObjectInputStream ois = new ObjectInputStream(System.in);
            fitnessFunc = (FitnessFunction) ois.readObject();
        } catch (IOException | ClassNotFoundException er) {
            Logger.error("main", "Critical error: function cant be send" , er);
            er.printStackTrace();
        }

        createRandomPopulation(N);

        createBlocks(population, BLOCK_SIZE_B);

        Thread[] workers = new Thread[NUM_THREADS_K];
        for (int i = 0; i < NUM_THREADS_K; i++) {
            workers[i] = new Worker("Worker-" + i);
            workers[i].start();
        }
        for (Thread th : workers) {
            try { th.join(); } catch (InterruptedException ignored) {}
        }
    }

    /**
     * Erstellt eine initiale Population mit n zufälligen Bienen.
     * @param n Größe der Population (Anzahl der Bienen)
     */
    private static void createRandomPopulation(int n) {
        population = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            population.add(createRandomBee());
        }
    }

    /**
     * Unterteilt die Population in Blöcke und fügt sie der taskQueue hinzu,
     * damit die Worker-Threads sie parallel abarbeiten können.
     * @param pop Die aktuelle Population
     * @param blockSize Die Größe eines einzelnen Arbeitsblocks
     */
    private static void createBlocks(List<Bee> pop, int blockSize) {
        taskQueue.clear();
        for (int i = 0; i < pop.size(); i += blockSize) {
            int end = Math.min(pop.size(), i + blockSize);
            taskQueue.add(new ArrayList<>(pop.subList(i, end)));
        }
    }

    /**
     * Erstellt eine zufällig generierte Biene in den dafür vorgegebenen Grenzen.
     * Die Fitness ist initial NaN und wird später berechnet.
     * @return Eine neue Biene mit zufälliger Position
     */
    private static Bee createRandomBee() {
        double[] params = new double[DIM];
        for (int d = 0; d < DIM; d++) {
            params[d] = RandomProviderBA.inRange(ranges[d][0], ranges[d][1]);
        }
        return new Bee(Double.NaN, params);
    }

    /**
     * Erstellt eine Nachbarbiene in der Nähe einer existierenden Biene (Lokale Suche).
     * Die neue Position basiert auf dem Radius S und wird auf die Grenzen (ranges) beschränkt.
     * @param center Die zentrale Biene, um die herum gesucht wird.
     * @return Eine neue Biene, die sich im Umkreis der Center-Biene befindet.
     */
    private static Bee createNeighborBee(Bee center) {
        double[] params = new double[DIM];

        for (int d = 0; d < DIM; d++) {
            double span = ranges[d][1] - ranges[d][0];
            double radius = S * span;

            double x = center.position[d] + RandomProviderBA.inRange(-radius, radius);

            if (x < ranges[d][0]) x = ranges[d][0];
            if (x > ranges[d][1]) x = ranges[d][1];

            params[d] = x;
        }
        return new Bee(Double.NaN, params);
    }

    /**
     * Worker-Thread Klasse, die die eigentliche Fitness-Berechnung durchführt
     * und an der Barriere synchronisiert.
     */
    static class Worker extends Thread {
        public Worker(String name) { super(name); }

        @Override
        public void run() {
            while (!finished) {
                synchronized (lock) {
                    if (currentIteration >= T_ITERATIONS) {
                        finished = true;
                        lock.notifyAll();
                        return;
                    }
                }

                List<Bee> myBlock = null;
                synchronized (lock) {
                    if (!taskQueue.isEmpty()) {
                        myBlock = taskQueue.poll();
                    }
                }

                if (myBlock != null) {
                    for (Bee bee : myBlock) {
                        bee.fitness = fitnessFunc.apply(bee.position);
                    }

                } else {
                    waitAtBarrier();
                }
            }
        }
        /**
         * Synchronisationspunkt. Der letzte Thread, der ankommt,
         * führt die Evolution (Rekrutierung) durch und startet die nächste Iteration.
         */
        private void waitAtBarrier() {
            synchronized (lock) {
                finishedThreads++;
                if (finishedThreads == NUM_THREADS_K) {
                    population.sort((a, b) -> Double.compare(b.fitness, a.fitness));

                    if (currentIteration + 1 >= T_ITERATIONS) {
                        sendResultAndFinish();
                        return;
                    }
                    performRecruitment();

                    createBlocks(population, BLOCK_SIZE_B);

                    finishedThreads = 0;
                    currentIteration++;
                    lock.notifyAll();
                } else {
                    try {
                        lock.wait();
                    } catch (InterruptedException e) {
                        finished = true;
                        lock.notifyAll();
                    }
                }
            }
        }

        /**
         * Führt die Hauptlogik des Bienen-Algorithmus aus:
         * 1. Elite-Sites behalten (beste E)
         * 2. Nachbarschaftssuche um Elite-Sites (P Bienen)
         * 3. Nachbarschaftssuche um weitere gute Sites (M-E Sites, Q Bienen)
         * 4. Rest der Population mit zufälligen Scouts auffüllen (Globale Suche)
         */
        private void performRecruitment() {
            int realM = Math.min(M, population.size());
            int realE = Math.min(E, realM);

            List<Bee> newPop = new ArrayList<>(N);

            for (int i = 0; i < realE; i++) {
                Bee center = population.get(i);
                for (int j = 0; j < P; j++) {
                    newPop.add(createNeighborBee(center));
                }
            }

            for (int i = realE; i < realM; i++) {
                Bee center = population.get(i);
                for (int j = 0; j < Q; j++) {
                    newPop.add(createNeighborBee(center));
                }
            }

            while (newPop.size() < N) {
                newPop.add(createRandomBee());
            }

            if (newPop.size() > N) {
                newPop = newPop.subList(0, N);
            }

            population = newPop;
        }

        /**
         * Gibt die besten R Ergebnisse auf der Standardausgabe aus und setzt das Finished-Flag.
         */
        private void sendResultAndFinish() {
            finished = true;
            lock.notifyAll();

            int numResults = Math.min(R_RESULTS, population.size());
            for (int i = 0; i < numResults; i++) {
                Bee bee = population.get(i);
                System.out.print(bee.fitness);
                for (int j = 0; j < DIM; j++) {
                    System.out.print(" " + bee.position[j]);
                }
                System.out.println();
            }
            System.out.flush();
        }
    }

    /**
     * Datenklasse für eine Biene.
     * Speichert die Fitness und die Position (Parametervektor) im Suchraum.
     */
    static class Bee implements Serializable {
        double fitness;
        double[] position;

        public Bee(double fitness, double[] position) {
            this.fitness = fitness;
            this.position = position;
        }
    }
}

