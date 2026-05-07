package A6;

import A6.Annotation.*;
import A6.Bees.Bee;
import A6.Plants.Plant;

import java.util.Iterator;

@Invariant(condition = "size entspricht der Anzahl der Elemente im Set. Dabei dürfen keine Elemente doppelt vorkommen")
@HistoryConstraint(constraint = "Durch add(Object) können neue Elemente hinzugefügt werden, wodurch auch size um 1 erhöht wird.")
@getMemberName(name = "Florian Eder")
public class Set implements Iterable {
    private Node head;
    private int size;

    @PostCondition(condition = "Erzeugt ein leeres Set mit size == 0 und head == null")
    public Set() {
        size = 0;
    }

    @PostCondition(condition = "Gibt die Anzahl an Elementen im Set zurück")
    public int size() {
        return size;
    }

    @PreCondition(condition = "Der Parameter element ist nicht null")
    @PostCondition(condition = "Fügt element zum Set hinzu, falls es noch nicht enthalten war. Ansonsten bleibt das Set unverändert")
    public void add(Object element) {
        if (find(element) != null)
            return;
        head = new Node(element, head);
        size++;
    }

    @PreCondition(condition = "Der Parameter element ist nicht null")
    @PostCondition(condition = "Sucht element im Set und gibt es zurück, falls es gefunden wurde")
    public Object find(Object element) {
        Object result = null;
        SetIterator iterator = iterator();
        while (result == null && iterator.hasNext()) {
            Object obj = iterator.next();
            if (obj == element)
                result = obj;
        }
        return result;
    }

    @PreCondition(condition = "idx muss größer als 0 und kleiner gleich size sein")
    public Object getByIdx(int idx) {
        if (idx < 0 || idx >= size)
            return null;

        int currIdx = 0;
        Object result = null;
        SetIterator iterator = iterator();
        while (currIdx <= idx && iterator.hasNext()) {
            result = iterator.next();
            currIdx++;
        }
        return currIdx - 1 == idx ? result : null;
    }

    @PostCondition(condition = "Gibt einen Iterator zurück, der die aktuell im Set enthaltenen Elemente in Listenreihenfolge durchläuft")
    public SetIterator iterator() {
        return new SetIterator(head);
    }

    private record Node(Object element, Set.Node next) { }

    @getMemberName(name = "Florian Eder")
    public static class SetIterator implements Iterator {
        private Node current;

        @PostCondition(condition = "Erzeugt einen Iterator, der mit dem übergebenen head-Knoten als Startposition beginnt")
        private SetIterator(Node head) {
            this.current = head;
        }

        @PostCondition(condition = "Gibt true zurück, wenn noch mindestens ein weiteres Element über next() geliefert werden kann, sonst false")
        public boolean hasNext() {
            return current != null;
        }

        @PostCondition(condition = "Gibt das aktuelle Element zurück und bewegt den Iterator auf das nächste Element; " +
                "wenn kein weiteres Element vorhanden ist, wird nu ll zurückgegeben")
        public Object next() {
            Object result = null;
            if (hasNext()) {
                result = current.element;
                current = current.next;
            }
            return result;
        }
    }


}
