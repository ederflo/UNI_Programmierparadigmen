import java.lang.reflect.Array;
import java.time.LocalDate;
import java.time.Month;
import java.time.MonthDay;
import java.util.*;
import java.util.stream.Collectors;
import static java.util.Comparator.comparing;

public class BeePopulationSimulator {

    public static final MonthDay VEGETATIONPERIODSTART = MonthDay.of(Month.MARCH, 1);
    public static final MonthDay VEGETATIONPERIODEND   = MonthDay.of(Month.OCTOBER, 31);

    private ArrayList<BasePlant> plants = new ArrayList<>();
    private ArrayList<BaseBeeColony> beeColonies = new ArrayList<>();
    private WeatherController weatherController;


    /**
     * STYLE: paralleler Teil
     * Die Simulation wird jetzt 10 mal parallel ausgeführt
     *
     * GOOD: Die Simulationslogik ist streng von der Bienen-, Wetter- und Pflanzenlogik getrennt.
     * GOOD: (Prozedural) Keine Privaten globalen Variablen. So gut wie alle Daten werden als Testparameter übergeben.
     * GOOD: (Prozedural) Klarer, linearer Ablauf. Runs -> Jahre -> Tage
     * BAD: (Prozedural) Große Methode mit vielen verschiedenen Verantwortlichkeiten. z.B. Initialisierung, Parallelität, Reporting, Simulationslogik, ...
     * BAD: (Prozedural) Es werden keine Null-Checks oder sonstige Überprüfungen durchgeführt
     * BAD: (Prozedural) I/O ist zu kompliziert implementiert. Sollte alles über eine Reporting Klasse geregelt werden, damit man dann etnscheiden kann, wie man die Daten darstellt.
     *
     */
    public SimulationResult simulate(int years,
                           ArrayList<BaseBeeColony> initialBees,
                           ArrayList<BasePlant> initialFlowerPopulations) {

        record Outcome(int runNo, String summary, String days, String yearsStr, List<ReportingDay> reportingDays) {}

        int runs = 10;
        Thread[] threads = new Thread[runs];
        Outcome[] results = new Outcome[runs];

        long wallStart = System.nanoTime();

        for (int runNo = 1; runNo <= runs; runNo++) {
            final int rn = runNo;
            threads[rn - 1] = new Thread(() -> {
                System.out.printf("[%-12s] START Run %2d at %tT%n",
                        Thread.currentThread().getName(), rn, java.time.LocalTime.now());
                long runStart = System.nanoTime();

                ArrayList<BasePlant> plants = initialFlowerPopulations.stream()
                        .map(BasePlant::copy).collect(java.util.stream.Collectors.toCollection(ArrayList::new));
                ArrayList<BaseBeeColony> beeColonies = initialBees.stream()
                        .map(BaseBeeColony::copy).collect(java.util.stream.Collectors.toCollection(ArrayList::new));

                List<ReportingDay> reportingDays = new ArrayList<>();
                StringBuilder detailsDays  = new StringBuilder("Dayscalculation:\n");
                StringBuilder detailsYears = new StringBuilder("Yearcalculation:\n");
                StringBuilder summary      = new StringBuilder();

                for (int y = 0; y < years; y++) {
                    WeatherController wc = new WeatherController(); // lokal pro Jahr
                    MonthDay day = MonthDay.of(VEGETATIONPERIODSTART.getMonth(), VEGETATIONPERIODSTART.getDayOfMonth());
                    while (!day.isAfter(VEGETATIONPERIODEND)) {

                        if ((rn <= 2) && y == 0) {
                            int dayOfWindow = day.atYear(2025).getDayOfYear() - VEGETATIONPERIODSTART.atYear(2025).getDayOfYear() + 1;
                            if (dayOfWindow <= 3) {
                                System.out.printf("[%-12s] Run %2d → Year %d, Day %s%n",
                                        Thread.currentThread().getName(), rn, (y + 1), day);
                            }
                        }

                        calculateNextDay(day, beeColonies, plants, wc);

                        if (rn == 2 && y == 0) {
                            detailsDays.append("\n").append(day).append(": ");
                            createDetailsString(detailsDays, beeColonies);
                        }
                        if (rn == 2) {
                            Map<String, Double> populationByPlant = plants.stream().collect(Collectors.toMap(BasePlant::getName, BasePlant::getPopulation));
                            Map<String, Double> foodByColony = beeColonies.stream().collect(Collectors.toMap(BaseBeeColony::getName, BaseBeeColony::getFood));
                            Map<String, Double> populationByColony = beeColonies.stream().collect(Collectors.toMap(BaseBeeColony::getName, BaseBeeColony::getPopulation));
                            Map<String, Double> workingPopulationByColony = beeColonies.stream().collect(Collectors.toMap(BaseBeeColony::getName, BaseBeeColony::getWorkingPopulation));
                            reportingDays.add(new ReportingDay(day, populationByPlant, populationByColony, workingPopulationByColony, foodByColony));
                        }
                        LocalDate next = day.atYear(2025).plusDays(1);
                        day = MonthDay.of(next.getMonth(), next.getDayOfMonth());
                    }

                    if (rn == 2) {
                        detailsYears.append(String.format("\n%2d. Year: ", y + 1));
                        createDetailsString(detailsYears, beeColonies);
                    }

                    for (BasePlant p : plants) p.calculateWinter();
                }

                summary.append(String.format("%2d. Run: Simulating %d years:\n", rn, years));
                beeColonies.stream()
                        .sorted(java.util.Comparator.comparing(BaseBeeColony::getName).reversed())
                        .forEach(c -> summary.append(String.format(
                                "\t\t %s: %6.0f Bienen mit %.2f Produktivität mit %6.0f Nahrung\n",
                                c.getName(), c.getPopulation(), c.getProductivity(), c.getFood())));

                results[rn - 1] = new Outcome(rn, summary.toString(),
                        rn == 2 ? detailsDays.toString() : "",
                        rn == 2 ? detailsYears.toString() : "",
                        rn == 2 ? reportingDays : null);

                double runSec = (System.nanoTime() - runStart) / 1_000_000_000.0;
                System.out.printf("[%-12s] END   Run %2d at %tT (%.2f s)%n",
                        Thread.currentThread().getName(), rn, java.time.LocalTime.now(), runSec);

            }, "sim-run-" + runNo);

            threads[rn - 1].start();

            System.out.printf("[MAIN] launched %s at %tT%n",
                    threads[rn - 1].getName(), java.time.LocalTime.now());
        }

        for (Thread t : threads) {
            try { t.join(); } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException(e);
            }
        }

        double totalSec = (System.nanoTime() - wallStart) / 1_000_000_000.0;
        System.out.printf("[MAIN] all runs finished in %.2f s%n", totalSec);

        StringBuilder all = new StringBuilder();
        for (Outcome o : results)
            all.append(o.summary);
        System.out.println(all);

        Outcome run2 = results[1]; // Run #2
        return new SimulationResult(run2 != null ? run2.yearsStr : "\n\n\n", run2 != null ? run2.reportingDays : null);
    }

    private void createDetailsString(StringBuilder details, ArrayList<BaseBeeColony> initialBees) {
        for (BaseBeeColony colony : initialBees) {
            details.append(String.format("\n%s: %6.0f Bienen mit %.2f Produktivität mit %6.0f Nahrung",
                    colony.getName(), colony.getPopulation(), colony.getProductivity(), colony.getFood()));
        }
        details.append("\n");
    }

    // GOOD: (Prozedural) Klarer Tagesablauf
    private void calculateNextDay(MonthDay currentDay, ArrayList<BaseBeeColony> beeColonies, ArrayList<BasePlant> plants, WeatherController wc) {
        SimulatedWeather weatherData = wc.getWeather(currentDay);

        for (BasePlant plant : plants) {
            plant.calculateDay(weatherData);
        }

        Collections.shuffle(beeColonies); // BAD: Es kommt immer drauf an, welches Bienenvolk als erstes zu einer Pflanze kommt. In der Realität könnten mehrere Bienen von verschiedenen Völkern gleichzeitig sammeln gehen.
        for (BaseBeeColony beeColony : beeColonies) {
            beeColony.forageNectar(plants, weatherData);
        }

        for (BasePlant plant : plants) {
            plant.pollinate(weatherData);
        }
    }
}
