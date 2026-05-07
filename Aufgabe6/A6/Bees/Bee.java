package A6.Bees;

import A6.Annotation.*;
import A6.Plants.*;

@Invariant(condition = "activeDays ist immer größer oder gleich 0; collectedX, collectedY und collectedZ sind immer größer oder gleich 0")
@HistoryConstraint(constraint = "activeDays wird nur durch decrementActiveDays() oder reduceDays() verändert und dabei höchstens um 1 pro Aufruf verringert; " +
        "collectedX, collectedY und collectedZ werden nur durch increaseX(), increaseY() bzw. increaseZ() erhöht und niemals verringert")
@getMemberName(name = "Florian Eder")
public abstract class Bee {
    private int activeDays = 0;
    private int collectedX;
    private int collectedY;
    private int collectedZ;


    @PreCondition(condition = "activeDays muss eine positive ganze Zahl sein")
    @PostCondition(condition = "Erzeugt eine Biene, die für activeDays Tage aktiv ist")
    public Bee(int activeDays) {
        this.activeDays = activeDays;
    }

    @PostCondition(condition = "Gibt true zurück, wenn activeDays größer als 0 ist")
    public boolean isActive() {
        return activeDays > 0;
    }

    @PostCondition(condition = "activeDays wird um 1 verringert, wenn isActive() true zurück gibt.")
    public void decrementActiveDays() {
        if (isActive())
            activeDays--;
    }

    @PreCondition(condition = "Der Parameter p ist nicht null")
    public abstract boolean checkPreferred(Plant p);
    @PreCondition(condition = "Der Parameter p ist nicht null")
    public abstract boolean checkAlternative(Plant p);
    @PreCondition(condition = "Der Parameter p ist nicht null")
    public abstract boolean visit(Plant p);

    @PostCondition(condition = "Erhöht collectedX um genau 1")
    public void increaseX()
    {
        collectedX++;
    }
    @PostCondition(condition = "Erhöht collectedY um genau 1")
    public void increaseY()
    {
        collectedY++;
    }
    @PostCondition(condition = "Erhöht collectedZ um genau 1")
    public void increaseZ()
    {
        collectedZ++;
    }


    @PostCondition(condition = "Das Ergebnis entspricht der Anzahl der bisherigen Besuche bei Pflanzen vom Typ X")
    public int collectedFromX() {
        return collectedX;
    }
    @PostCondition(condition = "Das Ergebnis entspricht der Anzahl der bisherigen Besuche bei Pflanzen vom Typ Y")
    public int collectedFromY()
    {
        return collectedY;
    }
    @PostCondition(condition = "Das Ergebnis entspricht der Anzahl der bisherigen Besuche bei Pflanzen vom Typ Z")
    public int collectedFromZ()
    {
        return collectedZ;
    }

    @PostCondition(condition = "Gibt true zurück, wenn die Biene noch aktiv ist.")
    public boolean check () {
        return isActive();
    }

    @PostCondition(condition = "Ruft decrementActiveDays() auf")
    public void reduceDays() {
        decrementActiveDays();
    }
}
