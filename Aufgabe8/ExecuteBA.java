import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;

public class ExecuteBA {

    public static List<Double> startProcesses(FitnessFunction func,
                                              double[][][] w, // w length is a
                                              Comparator<Double> c, // Vergleichsfunktion, die die bessere von zwei Zahlen ermittelt
                                              int t, //Anzahl der Suchschritte nach denen abgebrochen wird
                                              int n, //Anzahl der Kundschafterinnen
                                              int m, //Anzahl der Felder, die (weiter) untersucht werden (m < n)
                                              int e, //Anzahl exzellenter Felder, die sehr genau untersucht werden(e < m)
                                              int p, //Anzahl der für ein exzellentes Feld rekrutierten Bienen
                                              int q, //Anzahl der fü ein anderes Feld rekrutierten Bienen (q < p)
                                              double s, // Größe der Felder relativ zum untersuchten Bereich
                                              int r, //Anzahl der am Ende zurückzugebenden besten gefundenen Stellen
                                              int b, //Anzahl Bienen pro Block
                                              int k) throws IOException //Anzahl Threads pro Prozess
    {
        if (m % b != 0 || n % b != 0 || e % b != 0 || p % b != 0 || q % b != 0) {
            System.out.println("m, n, e, p, q need to be a multiple of b");
            return null;
        }


        int nrOfPro = w.length;
        int dim = w[0].length;
        String currentPath = System.getProperty("java.class.path");
        ArrayList<Process> activePros = new ArrayList<>();
        ArrayList<String> resultStrings = new ArrayList<>();
        ArrayList<Thread> threadList = new ArrayList<>();
        List<BAResult> allResults = Collections.synchronizedList(new ArrayList<>());

        for (int i = 0; i < nrOfPro; i++) {
            List<String> cmd = new ArrayList<>();
            cmd.add("java");
            cmd.add("-cp");
            cmd.add(currentPath);
            cmd.add("BeeProcess");

            cmd.add(String.valueOf(dim));

            for (int d = 0; d < dim; d++) {
                cmd.add(String.valueOf(w[i][d][0]));
                cmd.add(String.valueOf(w[i][d][1]));
            }

            cmd.add(String.valueOf(k));
            cmd.add(String.valueOf(t));
            cmd.add(String.valueOf(n));
            cmd.add(String.valueOf(m));
            cmd.add(String.valueOf(e));
            cmd.add(String.valueOf(p));
            cmd.add(String.valueOf(q));
            cmd.add(String.valueOf(s));
            cmd.add(String.valueOf(b));
            cmd.add(String.valueOf(r));

            ProcessBuilder pb = new ProcessBuilder(cmd);

            pb.redirectError(ProcessBuilder.Redirect.INHERIT);

            try {
                Process proc = pb.start();
                activePros.add(proc);

                ObjectOutputStream os = new ObjectOutputStream(proc.getOutputStream());
                os.writeObject(func);
                os.flush();
                os.close();
            } catch (Exception ex) {
                Logger.error("main", "Failed to start process " + i, ex);
                ex.printStackTrace();
            }
        }

        for (int i = 0; i < activePros.size(); i++) {
            Process process = activePros.get(i);
            int finalI = i;
            Thread th = new Thread(() -> {
                try {
                    BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
                    String line;
                    while ((line = reader.readLine()) != null) {
                        String[] parts = line.trim().split("\\s+");
                        if (parts.length >= 3) {
                            double fitness = Double.parseDouble(parts[0]);
                            double[] position = new double[parts.length - 1];
                            for (int j = 0; j < position.length; j++)
                                position[j] = Double.parseDouble(parts[j + 1]);

                            allResults.add(new BAResult(fitness, position));
//                            synchronized (System.out) {
//                                System.out.printf("Process result: fitness=%f at (%.4f, %.4f)%n", fitness, x, y);
//                            }
                        }
                    }

                    int exitCode = process.waitFor();
                    if (exitCode != 0)
                        Logger.error("main", "Process " + finalI + " exited with code " + exitCode, null);

                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            });

            th.start();
            threadList.add(th);
        }

        joinThreads(threadList);
        allResults.sort((x, y) -> c.compare(y.fitness, x.fitness));
        System.out.println("\n=== Top " + r + " results across all processes ===");
        int printCount = Math.min(r, allResults.size());
        for (int i = 0; i < printCount; i++) {
            BAResult res = allResults.get(i);
            System.out.printf("Rank %d: fitness=%.6f at ", i+1, res.fitness);
            System.out.print("(");
            for (int d = 0; d < res.position.length; d++) {
                System.out.printf("%.4f", res.position[d]);
                if (d < res.position.length - 1) System.out.print(", ");
            }
            System.out.println(")");
        }

        List<Double> fitnessValues = new ArrayList<>();
        for (int i = 0; i < printCount; i++) {
            fitnessValues.add(allResults.get(i).fitness);
        }

        return fitnessValues;
    }


    private static ArrayList<Double> toDoubles (ArrayList<String> list) {
        ArrayList<Double> result = new ArrayList<>();
        for (String s : list) {
            result.add(Double.parseDouble(s));
        }
        return result;
    }

    private static void joinThreads(ArrayList<Thread> threads) {
        for (Thread th : threads) {
            try {
                th.join();
            } catch (InterruptedException ex) {
                throw  new RuntimeException(ex);
            }
        }
    }
}
