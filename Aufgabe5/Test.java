import java.sql.SQLOutput;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class Test {

    /**
     * Begründung Beziehungen von ISet, OSet, MSet
     * 1. ISet und OSet:
     * KEINE UNTERTYPSBEZIEHUNG! Begründung:
     * Beide Klassen implementieren zwar OrdSet<E, R>, allerdings mit unterschiedlichen
     * nicht kompatiblen Typen für den Typparameter R. Dadurch werden die Methodensignaturen
     * unterschiedlich festgelegt => nicht kompatible.
     *
     * 2. MSet und OSet:
     * MSet UNTERTYP VON OSet! Begründung:
     * MSet erfüllt den "Vertrag" von OSet und extendet es daher. MSet erbt die
     * gesamte Funktionalität von OSet. Überall OSet<E> erwartet wird, kann MSet<E, X> verwendet werden.
     *
     *
     * 3. ISet und MSet:
     * KEINE UNTERTYPSBEZIEHUNG! Begründung:
     * Weil MSet ein Untertyp von OSet ist und OSet inkompatible mot ISet, ist MSet auch inkompatibel zu ISet.
     * Siehe 1. ISet und ISet
     *
     *
     * Aufgabenaufteilung:
     * Alle gemeinsam: Ausarbeitung der Struktur
     * Sophie Nigl: Implementierung OSet und Klassen
     * David Hofauer: Implementierung ISet und Ordnungsbeziehungen
     * Florian Eder: Codeüberarbeitung, Implementierung von MSet und Test.java, Kommentare
     */

    public static void main(String[] args) {
        Ordered<Num, Boolean> numOrder = new NumOrder();
        Ordered<WildBee, Boolean> wildBeeOrder = new WildBeeOrder();
        Ordered<HoneyBee, Boolean> honeyBeeOrder = new HoneyBeeOrder();

        Num n1 = new Num(1);
        Num n2 = new Num(2);
        Num n3 = new Num(3);
        Num n4 = new Num(4);
        Num n5 = new Num(5);

        WildBee wb1 = new WildBee("Wildebiene Klein", 5);
        WildBee wb2 = new WildBee("Wildebiene Mittel", 8);
        WildBee wb3 = new WildBee("Wildebiene Gross", 12);
        WildBee wb4 = new WildBee("Wildebiene Sehr gross", 15);

        HoneyBee hb1 = new HoneyBee("Alpha", "Waldhonigbiene"); // A
        HoneyBee hb2 = new HoneyBee("Bravo HB", "Waldbiene"); // B
        HoneyBee hb3 = new HoneyBee("Charlie HB", "Wiesenbiene"); // C
        HoneyBee hb4 = new HoneyBee("Delta HB", "Waldhonigbiene"); // D

        System.out.println("1. Create objects for tests");

        ISet<Num> iSetNum = new ISet<>(numOrder);
        OSet<Num> oSetNum = new OSet<>(numOrder);
        MSet<Num, Num> mSetNum = new MSet<>(null);
        ISet<Bee> iSetBee = new ISet<>(null);
        OSet<Bee> oSetBee = new OSet<>(null);
        ISet<HoneyBee> iSetHoney = new ISet<>(null);
        OSet<WildBee> oSetWild = new OSet<>(wildBeeOrder);
        OSet<HoneyBee> oSetHoney = new OSet<>(honeyBeeOrder);
        MSet<WildBee, Integer> mSetWild = new MSet<>(null);
        MSet<HoneyBee, String> mSetHoney = new MSet<>(null);
        ISet<WildBee> iSetWild = new ISet<>(wildBeeOrder);

        fillSets(iSetNum, n1.copy(), n2.copy(), n3.copy(), n4.copy(), n5.copy());
        fillSets(oSetNum, n1.copy(), n3.copy(), n4.copy(), n5.copy());
        fillSets(mSetNum, n1.copy(), n3.copy(), n4.copy(), n5.copy());
        fillSets(iSetBee, hb1.copy(), wb2.copy(), hb2.copy(), hb3.copy());
        fillSets(oSetBee, wb1.copy(), wb3.copy(), wb4.copy());
        fillSets(iSetWild, wb1.copy(), wb2.copy(), wb3.copy(), wb4.copy());
        fillSets(oSetWild, wb1.copy(), wb2.copy(), wb3.copy(), wb4.copy());
        fillSets(mSetWild, wb1.copy(), wb2.copy(), wb4.copy());
        fillSets(iSetHoney, hb2.copy());
        fillSets(oSetHoney, hb1.copy(), hb2.copy(), hb4.copy());
        fillSets(mSetHoney, hb1.copy());

        ISet<Bee> a1 = iSetBee;
        OSet<Bee> a2 = oSetBee;
        MSet<WildBee, Integer> b1 = mSetWild;
        MSet<HoneyBee, String> b2 = mSetHoney;
        OSet<WildBee> c1 = oSetWild;
        ISet<HoneyBee> c2 = iSetHoney;

        System.out.println("\n#########################################\n");
        System.out.println("2. Iterator und setBefore");

        for (WildBee x : c1) {
            System.out.println("c1: Length: " + x.getLength());
            for (WildBee y : c1) {
                if (x == y) continue;
                if (c1.before(x, y) != null) {
                        a1.setBefore(x, y);
                        b1.setBefore(x, y);
                }
            }
        }

        for (HoneyBee x : c2) {
            System.out.println("c1: Sort: " + x.sort());
            for (HoneyBee y : c2) {
                if (x == y) continue;
                if (c2.before(x, y) != null) {
                        a2.setBefore(x, y);
                        b2.setBefore(x, y);
                }
            }
        }

        System.out.println("Ausgabe a1:");
        System.out.println(a1);

        System.out.println("\n#########################################\n");
        System.out.println("3. Check and checkforced");
        try  {
            oSetNum.check(iSetNum);
            oSetNum.checkForced(mSetNum);
            mSetNum.check(oSetNum);
            mSetNum.checkForced(iSetNum);
            iSetNum.check(oSetNum);
            iSetNum.check(mSetNum);
            // oSetNum.checkForced(oSetBee); not possible

            iSetBee.check(oSetBee);
            oSetBee.check(iSetBee);
            iSetWild.checkForced(oSetBee);
            iSetWild.check(iSetBee);
            oSetWild.check(oSetBee);
            oSetWild.check(iSetBee);
            mSetWild.check(oSetBee);
            mSetWild.check(iSetBee);
            iSetHoney.checkForced(oSetBee);
            iSetHoney.check(iSetBee);
            oSetHoney.check(oSetBee);
            oSetHoney.check(iSetBee);
            mSetHoney.check(oSetBee);
            mSetHoney.checkForced(iSetBee);
            // mSetHoney.checkForced(oSetWild); not possible
        } catch (IllegalArgumentException ignored) { }

        System.out.println("\n#########################################\n");
        System.out.println("4. Untertypbeziehungen");

        Num n11 = new Num(10);
        Num n12 = new Num(15);
        Num n13 = new Num(20);

        MSet<Num, Num> mset = new MSet<>(new NumOrder());
        mset.setBefore(n1, n2);
        mset.setBefore(n2, n3);
        System.out.println("MSet: \n" + mset);

        OSet<Num> oset = mset;
        System.out.println("MSet als OSet: \n" + oset);

        System.out.println("Begründung Beziehungen von ISet, OSet, MSet\n" +
                "1. ISet und OSet:\n" +
                "KEINE UNTERTYPSBEZIEHUNG! Begründung:\n" +
                "Beide Klassen implementieren zwar OrdSet<E, R>, allerdings mit unterschiedlichen\n" +
                "nicht kompatiblen Typen für den Typparameter R. Dadurch werden die Methodensignaturen\n" +
                "unterschiedlich festgelegt => nicht kompatible.\n" +
                "\n" +
                "2. MSet und OSet:\n" +
                "MSet UNTERTYP VON OSet! Begründung:\n" +
                "MSet erfüllt den \"Vertrag\" von OSet und extendet es daher. MSet erbt die\n" +
                "gesamte Funktionalität von OSet. Überall OSet<E> erwartet wird, kann MSet<E, X> verwendet werden.\n" +
                "\n" +
                "\n" +
                "3. ISet und MSet:\n" +
                "KEINE UNTERTYPSBEZIEHUNG! Begründung:\n" +
                "Weil MSet ein Untertyp von OSet ist und OSet inkompatible mot ISet, ist MSet auch inkompatibel zu ISet.\n" +
                "Siehe 1. ISet und ISet");

        System.out.println("\n#########################################\n");
        System.out.println("5. Funktionalität & MSet Methoden");

        mSetNum = new MSet<>(null);
        fillSets(mSetNum, n1.copy(), n2.copy(), n3.copy());

        System.out.println("MSet vor 'plus(10)':");
        System.out.println(mSetNum);

        System.out.println("Führe mSetNum.plus(10) aus");
        mSetNum.plus(new Num(10));

        System.out.println("MSet nach 'plus(10)':");
        System.out.println(mSetNum);

        if (mSetNum.size() == 6) {
            System.out.println("[OK] Größe hat sich verdoppelt (3 -> 6).");
        } else {
            System.out.println("[FAIL] Größe unerwartet: " + mSetNum.size());
        }

        System.out.println("Führe mSetNum.minus(10) aus");
        mSetNum.minus(new Num(10));

        System.out.println("MSet nach 'minus(10)':");
        System.out.println(mSetNum);

        System.out.println("\nTeste OSet.Result Modifiable:");

        oSetWild = new OSet<>(wildBeeOrder);
        fillSets(oSetWild, wb1, wb2, wb3, wb4);
        OSet.Result<WildBee> res = oSetWild.before(wb1, wb3);

        if (res != null) {
            System.out.println("before(wb1, wb3) result: \n" + res);

            // Test Modifiable: add
            WildBee temp = new WildBee("Temp", 99);
            OSet.Result<WildBee> modRes = res.add(temp);
            System.out.println("Modified result with temp(99): \n" + modRes);

            System.out.println("\nsetbefore in ResultSet");
            modRes.setBefore(wb2, temp);
            System.out.println("setbefore Wildebiene Mittel -> Temp \n" + modRes);
        }

        System.out.println("Size: " + oSetWild.size());
    }

    @SafeVarargs
    private static <E> void fillSets(OrdSet<E, ?> set, E... items) {
        for (int i = 0; i < items.length - 1; i++) {
            set.setBefore(items[i], items[i+1]);
        }
    }
}