import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Iterator;

public class Test {

    /**
     *
     * Begründung der Beziehungen
     * - Observation:
     *   Observation ist Obertyp von allen anderen angegebenen Typen wie verlangt.
     *
     * - Wasp & Pollinator:
     *   Wasp und Pollinator sind Unterklassen von Observation, da alle Wespenarten und alle Bestäuber
     *   beobachtet werden. Wasp und Pollinator stehen in keiner direkten Beziehung, weil nicht
     *   alle Bestäuber Wespen sind (Seite 2, FlowerFly: " nicht mit Bienen und Wespen verwandt. [...]  sind Bestäuber von Blütenpflanzen.")
     *   bzw. es Wespenarten gibt, die keine Bestäuber sind. (Seite 4: "Viele Wespenarten sind keine Bestäuber.")
     *
     * - Bee:
     *   Bee ist ein Untertyp von Wasp, weil in Aufgabe 4, Seite 4 steht:
     *   "Jede Biene ist eine Wespe, aber bei weitem nicht alle Wespen sind Bienen."
     *   Bee extended zusätzlich Pollinator, weil alle Bienenarten zu den Bestäubern zählen.
     *   (Seite 3, Pollinator: "Das trifft auf Bienen aller Art zu")
     *   Durch Wasp/Pollinator erbt Bee ebenfalls von Observation.
     *
     * - FlowerFly:
     *   FlowerFly ist ein Untertyp von Pollinator (Seite 3, Pollinator: "beispielsweise auch auf Schwebfliegen")
     *   Es existiert keine Beziehung mit Wasp (Seite 2, FlowerFly: "nicht mit Bienen und Wespen verwandt.")
     *   Durch die Beziehung mit Pollinator erbt FlowerFly auch von Observation.
     *
     * - WildBee:
     *   WildBee ist offensichtlich eine Unterart von Bienen und somit ein Untertyp von Bee
     *   In Aufgabe 4 lässt sich zwar keine direkte Begründung finden, aber es ist logisch.
     *   Da WildBee von Bee erbt, ist es auch ein Untertyp von Observation.
     *
     * - SolitaryBee:
     *   Aufgrund der folgenden Textstelle ist SolitaryBee ein Untertyp von WildBee.
     *   (Seite 4, WildBee: "Zu den Wildbienen zählen alle in Mitteleuropa heimischen, wild lebenden Bienenarten.
     *   Insbesondere alle solitär lebenden Arten gehören dazu.") D.h. alle solitär lebenden Bienen sind Wildbienen.
     *   Durch diese Beziehung erbt SolitaryBee ebenfalls von Observation.
     *
     * - SocialBee:
     *   Alle Bienen, die eine soziale Lebensweise haben, sind immernoch Bienen -> Untertyp von Bee.
     *   Durch diese Beziehung folgt: SocialBee ist Untertyp von Observation.
     *
     * - CommunalBee:
     *   Seite 4, CommunalBee: "Alle kommunalen Bienen können auch alleine, also solitär leben."
     *   Im Text wird nirgends erwähnt, dass solitäre Bienen auch kommunal leben können.
     *   Deshalb erbt CommunalBee von SolitaryBee und ist dadurch auch ein Untertyp von Observation.
     *
     * - Bumblebee:
     *   Im Text steht explizit, dass alle Hummeln sozial leben und alle den Wildbienen angehören.
     *   (Seite 1, Bumblebee: "Alle Hummeln sind staatenbildend."; Seite 4, WildBee: "Unter den Hummeln
     *   gibt es Arten, die [...] gezüchtet werden. Wir betrachten diese Arten dennoch als zu den Wildbienen gehörend.")
     *   Deshalb erbt Bunblebee von WildBee und SocialBee und dadurch unter anderem von Observation.
     *
     * - Honeybee:
     *   Alle Honigbienen leben sozial und erben deshalb nur von SocialBee und weder von CommunalBee, noch von SocialBee.
     *   (Seite 2, Honeybee: "Solitär oder kommunal lebende Honigbienengibt es nicht")
     *   Sie gehören auch nicht den Wildbienen an, deshalb keine Beziehung zu WildBees.
     *   (Seite 4, WildBees: "...Honigbienen generell nicht zu den Wildbienen zählen.")
     *   Durch die Beziehung zu SocialBee, ist Honeybee ein Untertyp von Bee, Pollinator und Observation.
     *
     * - AndrenaBucephala:
     *   Diese Art kann kommunal und solitär leben, und ist deshalb ein Untertyp von CommunalBee und somit auch von
     *   SolitaryBee. (Seite 1, AndrenaBucephala: "...die meist kommunal (siehe CommunalBee), ab und zu solitär in der Nähe [...] lebt.")
     *   Durch diese Beziehung ist AndrenaBucephala auch Untertyp von WildBee, Bee, Wasp, Pollinator und Observation.
     *
     * - OsmiaCornuta:
     *   Diese Art kann solitär leben (Seite 3, OsmiaCornuta: "Das ist eine solitär lebende Wildbiene,..." ).
     *   Weil nichts anderes angegeben ist, haben wir angenommen, dass sie nur solitär leben kann.
     *   Deshalb erbt sie nur von SolitaryBee und nicht von CommunalBee oder SocialBee.
     *   Durch diese Beziehung ist OsmiaCornuta auch Untertyp von WildBee, Bee, Pollinator, Wasp und Observation.
     *
     * - LasioglossumCalceatum:
     *   Diese Art kann solitär oder sozial leben und erbt deshalb von SolitaryBee und SocialBee,
     *   aber nicht von CommunalBee.
     *   (Seite 2, LasioglossumCalceatum: "...leben meist sozial"; "In kälteren Klimaten verhält sich die Art solitär")
     *   Durch diese Beziehungen erbt LasioglossumCalceatum ebenfalls von WildBee, Bee, Wasp, Pollinator und Observation.
     *
     * - Bienenarten:
     *   Die verschiedenen Bienenarten stehen untereinander nicht in Beziehung, weil es sich nicht um Unterarten oder
     *   ähnlichem handelt, sondern um verschiedene Unterarten der Biene, die zu unterschiedlich sind, um sie
     *   zusammenfassen zu können.
     *
     *
     * Aufteilung:
     * Nigl Sophie: Beschreibung der Vererbung, Testklasse
     * Eder Florian: Iteratoren, Verbesserung der Struktur
     * Hofauer David: Erstellung der Interfaces und Klassen, Testklasse
     * Miteinander: Grundlegende Struktur des Programms
     */


    public static void main(String[] args) {


        Honeybee honeybee1 = new Honeybee(LocalDate.of(2025, 12, 20), LocalTime.of(10,20), "Honeybee1", null, 12);
        LasioglossumCalceatum lasioglossumCalceatum11 = new LasioglossumCalceatum(LocalDate.of(2025, 1, 12), LocalTime.of(3, 32), "LasioglossumCalceatum1", true, true, null, 7);
        LasioglossumCalceatum lasioglossumCalceatum12 = new LasioglossumCalceatum(LocalDate.of(2025, 2, 12), LocalTime.of(3, 55), "LasioglossumCalceatum1 again", true, false, lasioglossumCalceatum11, 7);
        OsmiaCornuta osmiaCornuta1 = new OsmiaCornuta(LocalDate.of(2025, 12, 20), LocalTime.of(10,20), "OsmiaCornuta1", false, true, null, 5);
        AndrenaBucephala andrenaBucephala1 = new AndrenaBucephala(LocalDate.of(2025, 10, 1), LocalTime.of(10,20), "AndrenaBucephala1", false, true, null, 10);
        AndrenaBucephala andrenaBucephala2 = new AndrenaBucephala(LocalDate.of(2025, 9, 1), LocalTime.of(10,20), "AndrenaBucephala2", true, true, null, 10);
        AndrenaBucephala andrenaBucephala3 = new AndrenaBucephala(LocalDate.of(2025, 12, 1), LocalTime.of(10,20), "AndrenaBucephala2 again", false, true, andrenaBucephala2, 5);
        AndrenaBucephala andrena41 = new AndrenaBucephala(LocalDate.of(2025, 5, 29), LocalTime.of(17, 49), "AndrenaBucephala4", true, false, null, null);
        AndrenaBucephala andrena42 = new AndrenaBucephala(LocalDate.of(2025, 7, 2), LocalTime.of(12, 34), "AndrenaBucephala4 again", true, true, andrena41, null);
        AndrenaBucephala andrena43 = new AndrenaBucephala(LocalDate.of(2025, 12, 2), LocalTime.of(2, 55), "AndrenaBucephala4 again again", true, true, andrena42, 6);
        AndrenaBucephala andrena44 = new AndrenaBucephala(LocalDate.of(2022, 7, 12), LocalTime.of(10, 2), "AndrenaBucephala4 2022", true, false, null, 6);


        andrenaBucephala1.remove();

        ArrayList<Observation> beesIter = new ArrayList<Observation>();
        ArrayList<Observation> beesTest = new ArrayList<Observation>();
        System.out.println("SameBee Iterator Test:");
        Iterator<Bee> iterSame = andrenaBucephala2.sameBee();
        beesTest.add(andrenaBucephala2);
        beesTest.add(andrenaBucephala3);
        while (iterSame.hasNext()) {
            Bee b = iterSame.next();
            //System.out.println(b.print());
            beesIter.add(b);
        }
        if (!beesTest.containsAll(beesIter)) {System.out.println("Iterator doesnt have the wanted outcome");
        } else {System.out.println("OK");}

        System.out.println("--------------------------------------------------------------------------------");

        beesTest.clear();
        beesIter.clear();
        Iterator<Bee> iterSame2 = andrena41.sameBee();
        beesTest.add(andrena41);
        beesTest.add(andrena42);
        beesTest.add(andrena43);
        beesTest.add(andrena44);
        while (iterSame2.hasNext()) {
            Bee b = iterSame2.next();
            System.out.println(b.print());
            beesIter.add(b);
        }
        if (!beesTest.containsAll(beesIter)) {System.out.println("Iterator doesnt have the wanted outcome");
        } else {System.out.println("OK");}

        System.out.println("--------------------------------------------------------------------------------");

        System.out.println("Range Iterator Test:");
        beesTest.clear();
        beesIter.clear();
        beesTest.add(andrenaBucephala3);

        Iterator<Bee> iterRange = andrenaBucephala2.sameBee(LocalDateTime.of(2025, 10, 2, 0, 0), LocalDateTime.of(2025, 12, 2, 0, 0));
        while (iterRange.hasNext()) {
            Bee b = iterRange.next();
            //System.out.println(b.print());
            beesIter.add(b);
        }
        if (!beesTest.containsAll(beesIter)) {System.out.println("Iterator doesnt have the wanted outcome");
        } else {System.out.println("OK");}

        System.out.println("--------------------------------------------------------------------------------");

        System.out.println("Reverse Iterator Test:");
        beesTest.clear();
        beesIter.clear();

        Iterator<Bee> iterReverse = andrena41.sameBee(true);
        while (iterReverse.hasNext()) {
            Bee b = iterReverse.next();
            System.out.println(b.print());
            beesIter.add(b);
        }

        System.out.println("--------------------------------------------------------------------------------");

        System.out.println("Earlier Iterator Test:");
        beesTest.clear();
        beesIter.clear();
        beesTest.add(andrena44);
        beesTest.add(lasioglossumCalceatum11);
        beesTest.add(lasioglossumCalceatum12);

        Iterator<Observation> iterEarlier = andrena41.earlier();
        while (iterEarlier.hasNext()) {
            Observation o = iterEarlier.next();
            //System.out.println(o.print());
            beesIter.add(o);
        }
        if (!beesTest.containsAll(beesIter)) {
            System.out.println("Iterator doesnt have the wanted outcome");
        } else {System.out.println("OK");}

        System.out.println("--------------------------------------------------------------------------------");

        System.out.println("Later Iterator Test:");
        beesTest.clear();
        beesIter.clear();
        beesTest.add(andrena42);
        beesTest.add(andrena43);
        beesTest.add(honeybee1);
        beesTest.add(osmiaCornuta1);
        beesTest.add(andrenaBucephala2);
        beesTest.add(andrenaBucephala3);
        Iterator<Observation> iterLater = andrena41.later();
        while (iterLater.hasNext()) {
            Observation o = iterLater.next();
            //System.out.println(o.print());
            beesIter.add(o);
        }
        if (!beesTest.containsAll(beesIter)) {
            System.out.println("Iterator doesnt have the wanted outcome");
        } else {System.out.println("OK");}

        System.out.println("--------------------------------------------------------------------------------");

        System.out.println("Solitary Iterator Test:");
        beesTest.clear();
        beesIter.clear();
        beesTest.add(andrena41);
        beesTest.add(andrena44);
        Iterator<SolitaryBee> iterSolitary = andrena42.solitary();
        while (iterSolitary.hasNext()) {
            SolitaryBee b = iterSolitary.next();
            //System.out.println(b.print());
            beesIter.add(b);
        }
        if (!beesTest.containsAll(beesIter)) {
            System.out.println("Iterator doesnt have the wanted outcome");
        } else {System.out.println("OK");}

        System.out.println("--------------------------------------------------------------------------------");

        System.out.println("Communal Iterator Test:");
        beesTest.clear();
        beesIter.clear();
        beesTest.add(andrena42);
        beesTest.add(andrena43);

        Iterator<CommunalBee> iterCommunal = andrena42.communal();
        while (iterCommunal.hasNext()) {
            CommunalBee b = iterCommunal.next();
            //System.out.println(b.print());
            beesIter.add(b);
        }
        if (!beesTest.containsAll(beesIter)) {
            System.out.println("Iterator doesnt have the wanted outcome");
        } else {System.out.println("OK");}

        System.out.println("--------------------------------------------------------------------------------");

        System.out.println("Social Iterator Test:");
        beesTest.clear();
        beesIter.clear();
        beesTest.add(lasioglossumCalceatum11);

        Iterator<SocialBee> iterSocial = lasioglossumCalceatum11.social();
        while (iterSocial.hasNext()) {
            SocialBee b = iterSocial.next();
            //System.out.println(b.print());
            beesIter.add(b);
        }
        if (!beesTest.containsAll(beesIter)) {
            System.out.println("Iterator doesnt have the wanted outcome");
        } else {System.out.println("OK");}

        System.out.println("--------------------------------------------------------------------------------");

        System.out.println("Wild Iterator Test:");
        beesTest.clear();
        beesIter.clear();
        beesTest.add(andrenaBucephala2);

        Iterator<WildBee> iterWild = andrenaBucephala2.wild(true);
        while (iterWild.hasNext()) {
            WildBee b = iterWild.next();
            //System.out.println(b.print());
            beesIter.add(b);
        }
        if (!beesTest.containsAll(beesIter)) {
            System.out.println("Iterator doesnt have the wanted outcome");
        } else {System.out.println("OK");}

    }
}
