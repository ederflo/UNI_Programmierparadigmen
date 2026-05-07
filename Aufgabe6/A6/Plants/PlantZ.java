package A6.Plants;

import A6.Annotation.PostCondition;
import A6.Annotation.PreCondition;
import A6.Annotation.getMemberName;
import A6.Bees.*;

@getMemberName(name = "Florian Eder")
public class PlantZ extends Plant {
    private static final int BLOOMING_DAYS = 10;

    @PreCondition(condition = "Die Blühdauer der Pflanzen wird auf BLOOMING_DAYS gesetzt")
    @PostCondition(condition = "Erzeugt eine Pflanze, vom Typ PlantZ, die für BLOOMING_DAYS Tage blüht")
    public PlantZ() {
        super(BLOOMING_DAYS);
    }

    @PostCondition(condition = "Ruft die Funktion increaseY der Bienen b auf, sodass collectedY der Biene erhöht wird ")
    @Override
    protected void increaseCollectedCount(Bee b) {
        b.increaseZ();
    }

    @PreCondition(condition = "Der Parameter w ist nicht null")
    @PostCondition(condition = "Gibt immer true zurück; PlantZ ist für Bienen vom Typ BeeW " +
            "immer eine bevorzugte Pflanze")
    @Override
    public boolean isPreferred(BeeW w) {
        return true;
    }

    @PreCondition(condition = "Der Parameter v ist nicht null")
    @PostCondition(condition = "Gibt immer true zurück; PlantZ ist für Bienen vom Typ BeeV " +
            "immer eine alternative Pflanze")
    @Override
    public boolean isAlternative(BeeV v) {
        return true;
    }
}
