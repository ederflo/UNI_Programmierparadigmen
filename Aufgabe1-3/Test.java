import java.time.MonthDay;
import java.util.ArrayList;
import java.util.List;

/**
 * Aufteilung Aufgabe 2:
 * Zuerst besprachen wir, was wir alles in der Aufgabe 2 umsetzen wollen. Anschließend erstellten wir eine grobe Struktur und jeder
 * begann für sich die Implementierung. Abschließend verbindeten wir da alles und erstellten einen Test. Leider hatten wir zu wenig
 * Zeit, um die Simulation zu balancieren.
 *
 * Unsere geplanten Anpassungen zu Aufgabe 1:
 * •	Wetter mit vergangenen Durchschnittsdaten. Darunter fallen Temperatur, Niederschlagswahrscheinlichkeit, maximale Sonnenstunden. Wetterberechnung wird auch durch das Wetter der Tage zuvor beeinflusst.
 * •	Verschiedene Bienenarten mit verschiedenen Eigenschaften. Zum Beispiel Arbeitstemperatur, Produktivität oder Überwinterungseigenschaften.
 * •	Verschiedene Pflanzenarten
 *     	    Blumen: können mehrfach blühen und die Berechnung funktioniert nun auch anders
 *     	    Bäume: können einmal blühen und unterscheiden sich in einigen Punkten von den Blumen
 * •	Einige Berechnungen sind nun anders geplant. Zum Beispiel besitzen Pflanzen jetzt eine Population und einen genauen Blühzeitpunkt.
 * •	Die Vegetationsperiode wird in Monaten (März - Oktober) eingeteilt
 *
 *
 * Hofauer David: Weather stuff
 * Nigl Sophie: Bee stuff
 * Eder Florian: Plant stuff, BeePopulationSimulator.java
 *
 * ################################################################################################################
 *
 * Aufteilung Aufgabe 3
 * Wir haben die Aufgabe gemeinsam besprochen und sind dann zu folgender Aufteilung gekommen
 *
 * Hofauer David: Parallelität der Simulation-Runs, kommentieren der Wetter Klassen
 * Nigl Sophie: Parallelität der Simulation-Runs, kommentieren der Bienen Klassen
 * Eder Florian: neue funktionale Implementierung (Reporting), kommentieren der Pflanzen Klassen, Good/Bad Kommentare
 */


public class Test {

    /**
     * STYLE: prozedural
     * Hier werden die Testobjekte angelegt und die Simulation gestartet. Danach wird noch die Ausgabe verwaltet.
     * */
    public static void main(String[] args) {
        RandomProvider.init(412312);

        ArrayList<BaseBeeColony> bees = new ArrayList<>();
        bees.add(new LeafCutterBee(500, 1.2)); // Blattschneider – warm/trocken, effizient bei Leguminosen
        bees.add(new HoneyBees(2000, 1.0));    // Honigbiene – wärmeliebend, sehr produktiv
        bees.add(new BumbleBee(1, 0.8));      // Hummel – kälteresistent, moderat produktiv

        ArrayList<BasePlant> plants = new ArrayList<>();

        // 1) Löwenzahn
        plants.add(new Flower("Löwenzahn", md(3,1), md(10,31),
                3000, 0.5,
                8, 28,
                0.25, 0.85,
                3, 6.5, 10,
                0.45,
                loved(HoneyBees.class, BumbleBee.class),
                List.of(md(4,5), md(6,15), md(8,25)), 10,
                8.0, 0.5));

        // 2) Rotklee
        plants.add(new Flower("Rotklee", md(3,1), md(10,31),
                2500, 0.5,
                12, 30,
                0.30, 0.80,
                4, 7, 10,
                0.55,
                loved(HoneyBees.class, LeafCutterBee.class, BumbleBee.class),
                List.of(md(5,25), md(7,10), md(8,20)), 12,
                10.0, 0.5));

        // 3) Weißklee
        plants.add(new Flower("Weißklee", md(3,1), md(10,31),
                2200, 0.45,
                12, 30,
                0.35, 0.85,
                4, 7, 10,
                0.55,
                loved(HoneyBees.class, LeafCutterBee.class),
                List.of(md(5,20), md(7,15)), 14,
                9.0, 0.45));

        // 4) Phacelia (Bienenfreund)
        plants.add(new Flower("Phacelia", md(3,1), md(10,31),
                1800, 0.6,
                14, 32,
                0.25, 0.75,
                4, 7, 10,
                0.65,
                loved(HoneyBees.class, LeafCutterBee.class),
                List.of(md(6,1), md(8,1)), 16,
                12.0, 0.55));

        // 5) Lavendel
        plants.add(new Flower("Lavendel", md(3,1), md(10,31),
                800, 0.5,
                16, 34,
                0.20, 0.60,
                5, 8, 11,
                0.50,
                loved(HoneyBees.class, LeafCutterBee.class),
                List.of(md(6,20), md(8,10)), 12,
                7.0, 0.4));

        // 6) Sonnenblume
        plants.add(new Flower("Sonnenblume", md(3,1), md(10,31),
                1200, 0.6,
                18, 35,
                0.30, 0.80,
                5, 8, 11,
                0.60,
                loved(HoneyBees.class),
                List.of(md(7,20)), 20,
                15.0, 0.4));

        // 7) Kornblume
        plants.add(new Flower("Kornblume", md(3,1), md(10,31),
                1500, 0.5,
                12, 30,
                0.25, 0.75,
                4, 7, 10,
                0.50,
                loved(HoneyBees.class, BumbleBee.class),
                List.of(md(6,10), md(8,5)), 12,
                8.5, 0.45));

        // 8) Salbei
        plants.add(new Flower("Salbei", md(3,1), md(10,31),
                600, 0.45,
                14, 32,
                0.20, 0.65,
                4, 7, 10,
                0.45,
                loved(HoneyBees.class, LeafCutterBee.class),
                List.of(md(5,25), md(8,15)), 10,
                6.5, 0.4));

        // 9) Thymian
        plants.add(new Flower("Thymian", md(3,1), md(10,31),
                700, 0.4,
                14, 32,
                0.20, 0.65,
                4, 7, 10,
                0.45,
                loved(HoneyBees.class, LeafCutterBee.class),
                List.of(md(5,20), md(8,1)), 10,
                6.0, 0.4));

        // 10) Ringelblume
        plants.add(new Flower("Ringelblume", md(3,1), md(10,31),
                1600, 0.5,
                14, 30,
                0.25, 0.80,
                4, 7, 10,
                0.50,
                loved(HoneyBees.class),
                List.of(md(6,1), md(9,1)), 14,
                7.5, 0.45));

        // 11) Natternkopf
        plants.add(new Flower("Natternkopf", md(3,1), md(10,31),
                900, 0.5,
                14, 32,
                0.25, 0.70,
                4, 7, 10,
                0.60,
                loved(HoneyBees.class, BumbleBee.class),
                List.of(md(6,10)), 18,
                11.0, 0.5));

        // 12) Wilde Möhre
        plants.add(new Flower("Wilde Möhre", md(3,1), md(10,31),
                1100, 0.4,
                14, 30,
                0.30, 0.80,
                4, 7, 10,
                0.40,
                loved(HoneyBees.class),
                List.of(md(6,20)), 14,
                6.0, 0.35));

        // 13) Wilde Malve
        plants.add(new Flower("Wilde Malve", md(3,1), md(10,31),
                1300, 0.5,
                14, 32,
                0.25, 0.75,
                4, 7, 10,
                0.50,
                loved(HoneyBees.class, BumbleBee.class),
                List.of(md(6,1), md(8,1)), 12,
                8.0, 0.45));

        // 14) Heidekraut (Calluna)
        plants.add(new Flower("Heidekraut", md(3,1), md(10,31),
                900, 0.4,
                12, 28,
                0.25, 0.70,
                3, 6.5, 9,
                0.45,
                loved(HoneyBees.class),
                List.of(md(8,10), md(9,10)), 12,
                7.0, 0.4));

        // 15) Borretsch
        plants.add(new Flower("Borretsch", md(3,1), md(10,31),
                1000, 0.55,
                14, 32,
                0.25, 0.75,
                4, 7, 10,
                0.55,
                loved(HoneyBees.class, LeafCutterBee.class),
                List.of(md(6,1), md(7,15)), 14,
                9.5, 0.5));

        // 1) Apfelbaum
        plants.add(new Tree("Apfelbaum",
                md(3,1), md(10,31),
                80, 0.9,
                10, 26,
                0.25, 0.80,
                3, 6.5, 10,
                0.65,
                loved(HoneyBees.class, BumbleBee.class),
                md(4,15), md(5,15),
                40.0));

        // 2) Kirsche
        plants.add(new Tree("Kirsche",
                md(3,1), md(10,31),
                60, 0.95,
                10, 26,
                0.25, 0.75,
                3, 6.5, 10,
                0.70,
                loved(HoneyBees.class),
                md(4,1), md(4,25),
                38.0));

        // 3) Linde
        plants.add(new Tree("Linde",
                md(3,1), md(10,31),
                40, 0.9,
                14, 28,
                0.30, 0.85,
                4, 7, 11,
                0.60,
                loved(HoneyBees.class, BumbleBee.class),
                md(6,25), md(7,15),
                45.0));

        // 4) Weide
        plants.add(new Tree("Weide",
                md(3,1), md(10,31),
                50, 0.85,
                6, 20,
                0.30, 0.90,
                2, 5, 9,
                0.60,
                loved(HoneyBees.class, BumbleBee.class),
                md(3,10), md(4,5),
                25.0));

        // 5) Ahorn
        plants.add(new Tree("Ahorn",
                md(3,1), md(10,31),
                70, 0.9,
                8, 24,
                0.25, 0.80,
                3, 6.5, 10,
                0.55,
                loved(HoneyBees.class),
                md(4,5), md(4,25),
                30.0));

        BeePopulationSimulator simulator = new BeePopulationSimulator();
        SimulationResult result = simulator.simulate(25, bees, plants);
        System.out.println(result.detailsString);

        // STYLE: functional reporting call
        System.out.println("Functional report call");
        System.out.println("total food per colony: " + Reporting.totalFoodPerColony(result.dayReportings));
        System.out.println("AVG food per colony: " + Reporting.avgFoodPerColony(result.dayReportings));
        System.out.println("AVG population per colony: " + Reporting.avgPopulationPerColony(result.dayReportings));
        System.out.println("AVG working population per colony: " + Reporting.avgWorkingPopulationPerColony(result.dayReportings));
        System.out.println("PERCENTAGE working population per colony: ");
        Reporting.printWorkingPercentagePerColony(result.dayReportings);
        System.out.println("AVG population per plant: " + Reporting.avgPopulationPerPlant(result.dayReportings));
        System.out.println("Top five population days per plant: " + Reporting.topFivePopulationsPerPlant(result.dayReportings));
    }

    private static MonthDay md(int m, int d) {
        return MonthDay.of(m, d);
    }

    @SafeVarargs
    private static ArrayList<Class<? extends BaseBeeColony>> loved(Class<? extends BaseBeeColony>... cs) {
        return new ArrayList<>(List.of(cs));
    }
}
