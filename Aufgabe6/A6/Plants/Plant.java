package A6.Plants;

import A6.Annotation.*;
import A6.Bees.*;

@getMemberName(name = "Florian Eder")
@Invariant(condition = "bloomingDays ist immer größer oder gleich 0; visitedU, visitedV und visitedW sind immer größer oder gleich 0")
@HistoryConstraint(constraint = "bloomingDays wird nur durch decrementBloomingDays() oder reduceDays() verändert und dabei höchstens um " +
        "1 pro Aufruf verringert; visitedU, visitedV und visitedW werden nur in performVisit(...) erhöht und niemals verringert")

public abstract class Plant {
    private int bloomingDays = 0;
    private int visitedU = 0;
    private int visitedV = 0;
    private int visitedW = 0;

    @PreCondition(condition = "bloomingDays muss eine positive ganze Zahl sein")
    public Plant(int bloomingDays) {
        this.bloomingDays = bloomingDays;
    }

    @PostCondition(condition = "Gibt true zurück, wenn bloomingDays größer als 0 ist")
    public boolean isBlooming() {
        return bloomingDays > 0;
    }

    @PostCondition(condition = "bloomingDays wird um 1 verringert, wenn die Pflanze vorher geblüht ist, ansonsten wird bloomingDays nicht verändert")
    public void decrementBloomingDays() {
        if (isBlooming())
            bloomingDays--;
    }

    @PreCondition(condition = "Der Parameter u ist nicht null")
    @PostCondition(condition = "Gibt false zurück, da diese Pflanze standardmäßig nicht bevorzugt für BeeU ist")
    public boolean isPreferred(BeeU u)
    {
        return false;
    }
    @PreCondition(condition = "Der Parameter v ist nicht null")
    @PostCondition(condition = "Gibt false zurück, da diese Pflanze standardmäßig nicht bevorzugt für BeeV ist")
    public boolean isPreferred(BeeV v)
    {
        return false;
    }
    @PreCondition(condition = "Der Parameter w ist nicht null")
    @PostCondition(condition = "Gibt false zurück, da diese Pflanze standardmäßig nicht bevorzugt für BeeW ist")
    public boolean isPreferred(BeeW w)
    {
        return false;
    }

    @PreCondition(condition = "Der Parameter u ist nicht null")
    @PostCondition(condition = "Gibt false zurück, da diese Pflanze standardmäßig keine alternative für BeeU ist")
    public boolean isAlternative(BeeU u) {
        return false;
    }
    @PreCondition(condition = "Der Parameter v ist nicht null")
    @PostCondition(condition = "Gibt false zurück, da diese Pflanze standardmäßig keine alternative für BeeV ist")
    public boolean isAlternative(BeeV v)
    {
        return false;
    }
    @PreCondition(condition = "Der Parameter w ist nicht null")
    @PostCondition(condition = "Gibt false zurück, da diese Pflanze standardmäßig keine alternative für BeeW ist")
    public boolean isAlternative(BeeW w)
    {
        return false;
    }

    @PreCondition(condition = "Der Parameter u ist nicht null")
    @PostCondition(condition = "Wenn die Pflanze blüht und entweder die bevorzugte Pflanze oder die alternative Pflanze " +
            "für u ist, wird visitedU erhöht, increaseCollectedCount ausgeführt und result auf true gesetzt. Falls dies nicht " +
            "der Fall ist, bleibt alles unverändert und result bleibt false")
    public boolean performVisit(BeeU u) {
        boolean result = false;
        if (isBlooming() && (isPreferred(u) || isAlternative(u)))
        {
            visitedU++;
            increaseCollectedCount(u);
            result = true;
        }
        return result;
    }

    @PreCondition(condition = "Der Parameter v ist nicht null")
    @PostCondition(condition = "Wenn die Pflanze blüht und entweder die bevorzugte Pflanze oder die alternative Pflanze " +
            "für v ist, wird visitedV erhöht, increaseCollectedCount ausgeführt und result auf true gesetzt. Falls dies nicht " +
            "der Fall ist, bleibt alles unverändert und result bleibt false")
    public boolean performVisit(BeeV v) {
        boolean result = false;
        if (isBlooming() && (isPreferred(v) || isAlternative(v)))
        {
            visitedV++;
            increaseCollectedCount(v);
            result = true;
        }
        return result;
    }

    @PreCondition(condition = "Der Parameter w ist nicht null")
    @PostCondition(condition = "Wenn die Pflanze blüht und entweder die bevorzugte Pflanze oder die alternative Pflanze " +
            "für w ist, wird visitedW erhöht, increaseCollectedCount ausgeführt und result auf true gesetzt. Falls dies nicht " +
            "der Fall ist, bleibt alles unverändert und result bleibt false")
    public boolean performVisit(BeeW w) {
        boolean result = false;
        if (isBlooming() && (isPreferred(w) || isAlternative(w)))
        {
            visitedW++;
            increaseCollectedCount(w);
            result = true;
        }
        return result;
    }

    @PreCondition(condition = "Der Parameter b ist nicht null")
    @PostCondition(condition = "Der Sammelzähler der übergebenen Biene für diesen Pflanzentyp wurde um genau 1 erhöht")
    protected abstract void increaseCollectedCount(Bee b);

    @PostCondition(condition = "Entspricht der Anzahl an Besuchen durch Bienen vom Typ BeeU")
    public int visitedByU()
    {
        return visitedU;
    }
    @PostCondition(condition = "Entspricht der Anzahl an Besuchen durch Bienen vom Typ BeeV")
    public int visitedByV()
    {
        return visitedV;
    }
    @PostCondition(condition = "Entspricht der Anzahl an Besuchen durch Bienen vom Typ BeeW")
    public int visitedByW()
    {
        return visitedW;
    }

    @PostCondition(condition = "Gibt true zurück, wenn die Pflanze noch am blühen ist")
    public boolean check() {
        return isBlooming();
    }

    @PostCondition(condition = "Ruft decrementBloomingDays() auf")
    public void reduceDays() {
        decrementBloomingDays();
    }
}
