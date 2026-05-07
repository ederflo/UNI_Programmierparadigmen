package A6.Plants;

import A6.Annotation.PostCondition;
import A6.Annotation.PreCondition;
import A6.Annotation.getMemberName;
import A6.Bees.*;

@getMemberName(name = "Florian Eder")
public class PlantY extends Plant {
    private static final int BLOOMING_DAYS = 8;

    @PreCondition(condition = "Die Blühdauer der Pflanzen wird auf BLOOMING_DAYS gesetzt")
    @PostCondition(condition = "Erzeugt eine Pflanze, vom Typ PlantY, die für BLOOMING_DAYS Tage blüht")
    public PlantY() {
        super(BLOOMING_DAYS);
    }

    @PostCondition(condition = "Ruft die Funktion increaseY der Bienen b auf, sodass collectedY der Biene erhöht wird ")
    @Override
    protected void increaseCollectedCount(Bee b) {
        b.increaseY();
    }

    @PreCondition(condition = "Der Parameter v ist nicht null")
    @PostCondition(condition = "Gibt immer true zurück; PlantY ist für Bienen vom Typ BeeV " +
            "immer eine bevorzugte Pflanze")
    @Override
    public boolean isPreferred(BeeV v) {
        return true;
    }

    @PreCondition(condition = "Der Parameter u ist nicht null")
    @PostCondition(condition = "Gibt immer true zurück; PlantY ist für Bienen vom Typ BeeU " +
            "immer eine alternative Pflanze")
    @Override
    public boolean isAlternative(BeeU u) {
        return true;
    }
}
