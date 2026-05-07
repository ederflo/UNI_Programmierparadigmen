package A6.Bees;
import A6.Annotation.PostCondition;
import A6.Annotation.PreCondition;
import A6.Annotation.getMemberName;
import A6.Plants.Plant;

@getMemberName(name = "Florian Eder")
public class BeeU extends Bee {
    private static final int ACTIVE_DAYS = 9;

    @PreCondition(condition = "Es werden immer genau ACTIVE_DAYS Tage Aktivzeit gesetzt")
    @PostCondition(condition = "Erzeugt eine Biene vom Typ BeeU, die für ACTIVE_DAYS Tage aktiv ist")
    public BeeU() {
        super(ACTIVE_DAYS);
    }

    @PreCondition(condition = "Der Parameter p ist nicht null")
    @PostCondition(condition = "Das Ergebnis entspricht dem Aufruf p.isPreferred(this)")
    @Override
    public boolean checkPreferred(Plant p) {
        return p.isPreferred(this);
    }

    @PreCondition(condition = "Der Parameter p ist nicht null")
    @PostCondition(condition = "Das Ergebnis entspricht dem Aufruf p.isAlternative(this)")
    @Override
    public boolean checkAlternative(Plant p) {
        return p.isAlternative(this);
    }

    @PreCondition(condition = "Der Parameter p ist nicht null")
    @PostCondition(condition = "Das Ergebnis entspricht dem Aufruf p.performVisit(this)")
    @Override
    public boolean visit(Plant p) {
        return p.performVisit(this);
    }

    @PostCondition(condition = "Gibt immer 0 zurück, da BeeU nie von Pflanzen des Typs Z sammelt")
    @Override
    public int collectedFromZ() {
        return 0;
    }
}
