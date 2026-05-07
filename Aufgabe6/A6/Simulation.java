package A6;

import A6.Annotation.*;
import A6.Bees.Bee;
import A6.Bees.BeeU;
import A6.Bees.BeeV;
import A6.Bees.BeeW;
import A6.Plants.Plant;
import A6.Plants.PlantX;
import A6.Plants.PlantZ;
import A6.Plants.PlantY;

import java.util.Random;
import java.util.TooManyListenersException;

@getMemberName(name = "Sophie Nigl")
@Invariant(condition = "simulatedDays ist immer größer oder gleich 1; " +
        "bees und plants sind Mengen von Objekten")
@HistoryConstraint(constraint = "simulatedDays wird nur innerhalb von simulate() verändert und dort pro Schleifendurchlauf höchstens um 1 erhöht; " +
        "bees und plants werden nur in simulate(), addBee(), addPlant() und reduceDays() verändert")
public class Simulation {
    private Set bees;
    private Set plants;
    private int simulatedDays = 1;
    private Random random = new Random(1234);

    @PostCondition(condition = "Initialisiert die Mengen bees und plants, führt eine Simulation über mehrere Tage durch " +
            "und gibt danach eine Auswertung der Besuche und Sammlungen auf der Konsole aus")
    public void simulate() {
        this.bees = new Set();
        this.plants = new Set();

        while (simulatedDays <= 7 || (anyBeesLeft() && anyPlantsLeft())) {

            if (simulatedDays <= 7) {
                addBees();
                addPlants();
            }

            for (Object b : bees) {
                Bee bee = (Bee) b;
                int visits = random.nextInt(10);

                for (int i = 0; i <= visits; i++) {
                    Plant chosen = null;
                    int count = 1;

                    //reservoir sampling
                    for (Object c : plants) {
                        Plant p = (Plant) c;
                        if (random.nextInt(count) == 0 && (p.isBlooming() && bee.checkPreferred(p))) {
                            chosen = p;
                        }
                        count++;
                    }
                    if (chosen == null) {
                        count = 1;
                        for (Object c : plants) {
                            Plant p = (Plant) c;
                            if (random.nextInt(count) == 0 && (p.isBlooming() && bee.checkAlternative(p))) {
                                chosen = p;
                            }
                            count++;
                        }
                    }
                    if (chosen != null) {bee.visit(chosen);}
                }
            }
            simulatedDays++;
            reduceDays();
        }
        System.out.printf("simulation of %d days: \n\n", simulatedDays);
        System.out.println(output());
    }

    @PreCondition(condition = "Die Menge bees ist initialisiert (nicht null)")
    @PostCondition(condition = "Fügt der Menge bees neue Bienen vom Typ BeeU, BeeV oder BeeW hinzu")
    private void addBees() {
        int r = random.nextInt(3);
        char b1 = ' ';
        char b2 = ' ';
        switch (r) {
            case 0: b1 = 'u'; b2 = 'v'; break;
            case 1: b1 = 'u'; b2 = 'w'; break;
            case 2: b1 = 'w'; b2 = 'v'; break;
        }

        int num = random.nextInt(25) + 5; //between 5 and 30 bees are added every day
        for (int i = 0; i < num; i++) {
            if (b1 == 'u' || b2 == 'u') {
                bees.add(new BeeU());
            }
            if (b1 == 'v' || b2 == 'v') {
                bees.add(new BeeV());
            }
            if (b1 == 'w' || b2 == 'w') {
                bees.add(new BeeW());
            }
        }
    }

    @PreCondition(condition = "Die Menge plants ist initialisiert (nicht null)")
    @PostCondition(condition = "Fügt der Menge plants neue Pflanzen vom Typ PlantX, PlantY oder PlantZ hinzu")
    private void addPlants() {

        int r = random.nextInt(3);
        char p1 = ' ';
        char p2 = ' ';
        switch (r) {
            case 0: p1 = 'x'; p2 = 'y'; break;
            case 1: p1 = 'x'; p2 = 'z'; break;
            case 2: p1 = 'y'; p2 = 'z'; break;
        }

        int num = random.nextInt(25) + 5; //between 5 and 30 plants are added every day
        for (int i = 0; i < num; i++) {
            if (p1 == 'x' || p2 == 'x') {
                plants.add(new PlantX());
            }
            if (p1 == 'y' || p2 == 'y') {
                plants.add(new PlantY());
            }
            if (p1 == 'z' || p2 == 'z') {
                plants.add(new PlantZ());
            }
        }
    }

    @PostCondition(condition = "Gibt true zurück, falls in bees mindestens eine aktive Biene enthalten ist, " +
            "für die check() true liefert; andernfalls false")
    private boolean anyBeesLeft() {
        Set.SetIterator it = bees.iterator();
        while(it.hasNext()) {
            if (((Bee)it.next()).check()) {
                return true;
            }
        }
        return false;
    }

    @PostCondition(condition = "Gibt true zurück, falls in plants mindestens eine blühende Pflanze enthalten ist, " +
            "für die check() true liefert; andernfalls false")
    private boolean anyPlantsLeft() {
        Set.SetIterator it = plants.iterator();
        while(it.hasNext()) {
            if (((Plant) it.next()).check()) {
                return true;
            }
        }
        return false;
    }


    @PostCondition(condition = "Verringert für alle Bienen in bees und alle Pflanzen in plants die verbleibenden Tage " +
            "durch Aufruf von reduceDays()")
    private void reduceDays() {
        Set.SetIterator beeIt = bees.iterator();
        while (beeIt.hasNext()) {
            ((Bee)beeIt.next()).reduceDays();
        }
        Set.SetIterator pIt = plants.iterator();
        while (pIt.hasNext()) {
            ((Plant) pIt.next()).reduceDays();
        }
    }

    @PostCondition(condition = "Gibt die Anzahl der Bienen vom Typ BeeU zurück")
    private int countBeeU () {
        PlantX p = new PlantX();
        int count = 0;
        for (Object c : bees) {
            if (((Bee) c).checkPreferred(p)) {
                count++;
            }
        }
        return count;
    }

    @PostCondition(condition = "Gibt die Anzahl der Bienen vom Typ BeeV zurück")

    private int countBeeV () {
        PlantY p = new PlantY();
        int count = 0;
        for (Object c : bees) {
            if (((Bee) c).checkPreferred(p)) {
                count++;
            }
        }
        return count;
    }

    @PostCondition(condition = "Gibt die Anzahl der Bienen vom Typ BeeW zurück")

    private int countBeeW () {
        PlantZ p = new PlantZ();
        int count = 0;
        for (Object c : bees) {
            if (((Bee) c).checkPreferred(p)) {
                count++;
            }
        }
        return count;
    }

    @PostCondition(condition = "Gibt die Anzahl der Pflanzen vom Typ PlantX zurück")

    private int countPlantX () {
        BeeU b = new BeeU();
        int count = 0;
        for (Object c : plants) {
            if (((Plant) c).isPreferred(b)) {
                count++;
            }
        }
        return count;
    }

    @PostCondition(condition = "Gibt die Anzahl der Pflanzen vom Typ PlantY zurück")
    private int countPlantY () {
        BeeV b = new BeeV();
        int count = 0;
        for (Object c : plants) {
            if (((Plant) c).isPreferred(b)) {
                count++;
            }
        }
        return count;
    }

    @PostCondition(condition = "Gibt die Anzahl der Pflanzen vom Typ PlantZ zurück")
    private int countPlantZ () {
        BeeW b = new BeeW();
        int count = 0;
        for (Object c : plants) {
            if (((Plant) c).isPreferred(b)) {
                count++;
            }
        }
        return count;
    }

    @PostCondition(condition = "Erzeugt eine textuelle Auswertung der Simulation mit Gesamt- und Durchschnittswerten " +
            "für alle Bienenkolonien und Pflanzentypen")
    private String output() {
        StringBuilder sb = new StringBuilder();
        BeeU beeU = new BeeU();
        int totalX = 0;
        int totalY = 0;
        int totalZ = 0;

        for (Object p : plants) {
            if (((Plant) p).isPreferred(beeU)) { //is plant instance of plantX
                totalX += ((Plant) p).visitedByU();
            } else if (((Plant) p).isAlternative(beeU)) { //is plant instance of plantY
                totalY += ((Plant) p).visitedByU();
            } else {totalZ += ((Plant) p).visitedByU();} //is plant instrance of plantZ
        }


        sb.append("Beecolony BeeU: \n");
        sb.append(String.format("total: \n  PlantX: %d%n  PlantY: %d%n  PlantZ: %d%n \n", totalX, totalY, totalZ));
        sb.append(String.format("per bee: \n  PlantX: %.2f \n  PlantY: %.2f \n  PlantZ: %.2f \n\n", (float) totalX/countBeeU(), (float) totalY/countBeeU(), (float) totalZ/countBeeU()));

        totalX = 0;
        totalY = 0;
        totalZ = 0;
        for (Object p : plants) {
            if (((Plant) p).isPreferred(beeU)) { //is plant instance of plantX
                totalX += ((Plant) p).visitedByV();
            } else if (((Plant) p).isAlternative(beeU)) { //is plant instance of plantY
                totalY += ((Plant) p).visitedByV();
            } else {totalZ += ((Plant) p).visitedByV();} //is plant instance of plantZ
        }
        sb.append("Beecolony BeeV: \n");
        sb.append(String.format("total: \n  PlantX: %d%n  PlantY: %d%n  PlantZ: %d%n \n", totalX, totalY, totalZ));
        sb.append(String.format("per bee: \n  PlantX: %.2f \n  PlantY: %.2f \n  PlantZ: %.2f \n\n", (float) totalX/countBeeV(), (float) totalY/countBeeV(), (float) totalZ/countBeeV()));

        totalX = 0;
        totalY = 0;
        totalZ = 0;
        for (Object p : plants) {
            if (((Plant) p).isPreferred(beeU)) { //is plant instance of plantX
                totalX += ((Plant) p).visitedByW();
            } else if (((Plant) p).isAlternative(beeU)) { //is plant instance of plantY
                totalY += ((Plant) p).visitedByW();
            } else {totalZ += ((Plant) p).visitedByW();} //is plant instance of plantZ
        }
        sb.append("Beecolony BeeU: \n");
        sb.append(String.format("total: \n  PlantX: %d%n  PlantY: %d%n  PlantZ: %d%n \n", totalX, totalY, totalZ));
        sb.append(String.format("per bee: \n  PlantX: %.2f \n  PlantY: %.2f \n  PlantZ: %.2f \n\n", (float) totalX/countBeeW(), (float) totalY/countBeeW(), (float) totalZ/countBeeW()));

        sb.append("---------------------------------------------------------------------------------------------------\n\n");

        PlantX plantX = new PlantX();
        int totalU = 0;
        int totalV = 0;
        int totalW = 0;

        for (Object b : bees) {
            if (((Bee) b).checkPreferred(plantX)) { //is bee instance of BeeU
                totalU += (((Bee) b).collectedFromX());
            } else if (((Bee) b).checkAlternative(plantX)) { //is bee instance of BeeW
                totalW += (((Bee) b).collectedFromX());
            } else {totalV += (((Bee) b).collectedFromX());} //is bee instance of BeeV
        }
        sb.append("PlantX: \n");
        sb.append(String.format("total: \n  Beecolony U: %d%n  Beecolony W: %d%n  Beecolony V: %d%n \n", totalU, totalW, totalV));
        sb.append(String.format("per bee: \n  Beecolony U: %.2f \n  Beecolony W: %.2f \n  Beecolony V: %.2f \n\n", (float) totalU/countPlantX(), (float) totalW/countPlantX(), (float) totalV/countPlantX()));

        totalU = 0;
        totalV = 0;
        totalW = 0;

        for (Object b : bees) {
            if (((Bee) b).checkPreferred(plantX)) { //is bee instance of BeeU
                totalU += (((Bee) b).collectedFromY());
            } else if (((Bee) b).checkAlternative(plantX)) { //is bee instance of BeeW
                totalW += (((Bee) b).collectedFromY());
            } else {totalV += (((Bee) b).collectedFromY());} //is bee instance of BeeV
        }
        sb.append("PlantY: \n");
        sb.append(String.format("total: \n  Beecolony U: %d%n  Beecolony W: %d%n  Beecolony V: %d%n \n", totalU, totalW, totalV));
        sb.append(String.format("per bee: \n  Beecolony U: %.2f \n  Beecolony W: %.2f \n  Beecolony V: %.2f \n\n", (float) totalU/countPlantY(), (float) totalW/countPlantY(), (float) totalV/countPlantY()));

        totalU = 0;
        totalV = 0;
        totalW = 0;

        for (Object b : bees) {
            if (((Bee) b).checkPreferred(plantX)) { //is bee instance of BeeU
                totalU += (((Bee) b).collectedFromZ());
            } else if (((Bee) b).checkAlternative(plantX)) { //is bee instance of BeeW
                totalW += (((Bee) b).collectedFromZ());
            } else {totalV += (((Bee) b).collectedFromZ());} //is bee instance of BeeV
        }
        sb.append("PlantZ: \n");
        sb.append(String.format("total: \n  Beecolony U: %d%n  Beecolony W: %d%n  Beecolony V: %d%n \n", totalU, totalW, totalV));
        sb.append(String.format("per bee: \n  Beecolony U: %.2f \n  Beecolony W: %.2f \n  Beecolony V: %.2f \n\n", (float) totalU/countPlantZ(), (float) totalW/countPlantZ(), (float) totalV/countPlantZ()));

        return sb.toString();
    }
}
