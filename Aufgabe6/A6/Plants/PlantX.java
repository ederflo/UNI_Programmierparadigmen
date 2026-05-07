package A6.Plants;

import A6.Annotation.PostCondition;
import A6.Annotation.PreCondition;
import A6.Annotation.getMemberName;
import A6.Bees.*;

@getMemberName(name = "Florian Eder")
public class PlantX extends Plant {
    private static final int BLOOMING_DAYS = 9;

    @PreCondition(condition = "Die Blühdauer der Pflanzen wird auf BLOOMING_DAYS gesetzt")
    @PostCondition(condition = "Erzeugt eine Pflanze, vom Typ PlantX, die für BLOOMING_DAYS Tage blüht")
    public PlantX() {
        super(BLOOMING_DAYS);
    }

    @PostCondition(condition = "Ruft die Funktion increaseX der Bienen b auf, sodass collectedX der Biene erhöht wird ")
    @Override
    protected void increaseCollectedCount(Bee b) {
        b.increaseX();
    }

    @PreCondition(condition = "Der Parameter u ist nicht null")
    @PostCondition(condition = "Gibt immer true zurück; PlantX ist für Bienen vom Typ BeeU " +
            "immer eine bevorzugte Pflanze")
    @Override
    public boolean isPreferred(BeeU u) {
        return true;
    }

    @PreCondition(condition = "Der Parameter w ist nicht null")
    @PostCondition(condition = "Gibt immer true zurück; PlantX ist für Bienen vom Typ BeeW " +
            "immer eine alternative Pflanze")
    @Override
    public boolean isAlternative(BeeW w) {
        return true;
    }
}
