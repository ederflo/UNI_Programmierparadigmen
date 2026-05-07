import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;

/**
 * Container mit partieller Ordnung
 * before() gibt Result-Objekt mit Sub-Container zurück.
 *
 * Invariante: Ordnungsbeziehungen sind azyklisch, Einträge sind eindeutig, size >= 0, wenn c!= null: Alle Beziehungen erfüllen c.before(x,<) != null
 */
public class OSet<E> implements OrdSet<E, OSet.Result<E>> {

    public interface Result<E> extends Ordered<E, Boolean>, Modifiable<E, Result<E>> {
    }

    private Ordered<? super E, ?> orderRelation;
    private int size;
    private OSetNode<E> vertices;



    public OSet(Ordered<? super E, ?> orderRelation) {
        this.orderRelation = orderRelation;
        this.size = 0;
        this.vertices = null;
    }

    @Override
    public void check(Ordered<? super E, ?> c) {
        OSetNode<E> node = vertices;
        while (node != null) {
            EdgeNode<E> edge = node.successors;
            while (edge != null) {
                if (c != null && c.before(node.e, edge.target.e) == null) {
                    throw new IllegalArgumentException("edge " + node.e + " -> " + edge.target.e + " is not allowed.");
                }
                edge = edge.next;
            }
            node = node.next;
        }
        orderRelation = c;
    }

    @Override
    public void checkForced(Ordered<? super E, ?> c) {
        OSetNode<E> node = vertices;
        while (node != null) {
            EdgeNode<E> edge = node.successors;
            EdgeNode<E> prev = null;
            while (edge != null) {
                EdgeNode<E> next = edge.next;
                if (c != null && c.before(node.e, edge.target.e) == null) {
                    if (prev == null) {
                        node.successors = next;
                    } else {
                        prev.next = next;
                    }
                } else {
                    prev = edge;
                }
                edge = next;
            }
            node = node.next;
        }
        orderRelation = c;
    }

    @Override
    public Iterator<E> iterator() {
        return new Iterator<E>() {
            OSetNode<E> current = vertices;

            @Override
            public boolean hasNext() {
                return current != null;
            }

            @Override
            public E next() {
                if (!hasNext()) throw new NoSuchElementException();
                E v = current.e;
                current = current.next;
                return v;
            }
        };
    }

    @Override
    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public Result<E> before(E x, E y) {
        Objects.requireNonNull(x);
        Objects.requireNonNull(y);

        OSetNode<E> xNode = findNode(x);
        OSetNode<E> yNode = findNode(y);
        if (xNode == null || yNode == null)
            return null;
        if (!reachable(xNode, yNode))
            return null;

        OSet<E> subset = new OSet<>(orderRelation);
        // Alle Knoten durchsuchen, die "dazwischen" liegen
        OSetNode<E> cur = vertices;
        while (cur != null) {
            if (cur != xNode && cur != yNode) {
                if (reachable(xNode, cur) && reachable(cur, yNode)) {
                    subset.addNode(cur.e);
                }
            }
            cur = cur.next;
        }

        cur = vertices;
        while (cur != null) {
            if (subset.contains(cur.e)) {
                EdgeNode<E> edge = cur.successors;
                while (edge != null) {
                    if (subset.contains(edge.target.e)) {
                        OSetNode<E> from = subset.findNode(cur.e);
                        OSetNode<E> to = subset.findNode(edge.target.e);
                        if (from != null && to != null) {
                            subset.addEdge(from, to);
                        }
                    }
                    edge = edge.next;
                }
            }
            cur = cur.next;
        }
        return new OSetResult(subset);
    }

    @Override
    public void setBefore(E x, E y) {
        Objects.requireNonNull(x);
        Objects.requireNonNull(y);
        if (x == y) {
            throw new IllegalArgumentException("x and y must be different");
        }
        if (orderRelation != null && orderRelation.before(x, y) == null) {
            throw new IllegalArgumentException("Relation y<x not allowed by c");
        }

        OSetNode<E> xNode = findNode(x);
        OSetNode<E> yNode = findNode(y);
        if (xNode != null && yNode != null && reachable(yNode, xNode)) {
            throw new IllegalArgumentException("Relation y<x already exists – would create cycle");
        }

        if (xNode == null)
            xNode = addNode(x);
        if (yNode == null)
            yNode = addNode(y);

        addEdge(xNode, yNode);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (E item : this) {
            OSet.OSetNode<E> n = findNode(item);
            if (n != null) {
                sb.append(n.e);
                OSet.EdgeNode<E> e = n.successors;
                while (e != null) {
                    sb.append(" -> ");
                    sb.append(e.target.e);
                    e = e.next;
                }
                sb.append("\n");
            }
        }
        return sb.toString();
    }

    //added methods

    private OSetNode<E> addNode(E e) {
        Objects.requireNonNull(e);
        OSetNode<E> found = findNode(e);
        if (found != null)
            return found;
        OSetNode<E> newNode = new OSetNode<>(vertices, e);
        vertices = newNode;
        size++;
        return newNode;
    }

    private void removeNode(E e) {
        if (!contains(e)) {
            return;
        }
        if (findNode(e) == vertices) {
            vertices = vertices.next;
            size--;
            return;
        }
        OSetNode<E> current = vertices.next;
        OSetNode<E> prev = vertices;
        while (current != null) {
            if (current.e == findNode(e)) {
               prev.next = current.next;
               size--;
            }
            prev = current;
            current = current.next;
        }
    }

    private boolean contains(E e) {return findNode(e) != null;}

    private OSetNode<E> findNode(E e) {
        OSetNode<E> current = vertices;
        while (current != null) {
            if (current.e == e) {
                return current;
            }
            current = current.next;
        }
        return null;
    }

    private boolean reachable(OSet.OSetNode<E> start, OSet.OSetNode<E> goal) {
        clearMarks();
        return dfs(start, goal);
    }

    private boolean dfs(OSet.OSetNode<E> u, OSet.OSetNode<E> goal) {
        if (u == goal) return true;
        u.mark = true;
        EdgeNode<E> edge = u.successors;
        while (edge != null) {
            if (!edge.target.mark && dfs(edge.target, goal))
                return true;
            edge = edge.next;
        }
        return false;
    }

    private void clearMarks() {
        for (OSet.OSetNode<E> n = vertices; n != null; n = n.next) {
            n.mark = false;
        }
    }

    private OSet<E> copyOSet(OSet<E> original) {
        OSet<E> copy = new OSet<>(original.orderRelation);
        OSetNode<E> node = original.vertices;
        while (node != null) {
            copy.addNode(node.e);
            node = node.next;
        }

        node = original.vertices;
        while (node != null) {
            EdgeNode<E> edge = node.successors;
            while (edge != null) {
                OSetNode<E> from = copy.findNode(node.e);
                OSetNode<E> to = copy.findNode(edge.target.e);
                if (from != null && to != null) {
                    copy.addEdge(from, to);
                }
                edge = edge.next;
            }
            node = node.next;
        }

        return copy;
    }

    private class OSetResult implements Result<E> {

        private final OSet<E> resultSet;

        public OSetResult(OSet<E> set) {
            this.resultSet = set;
        }

        @Override
        public Result<E> add(E e) {
            if (resultSet.contains(e))
                return this;
            OSet<E> copy = copyOSet(resultSet);
            copy.addNode(e);
            return new OSetResult(copy);
        }

        @Override
        public Result<E> subtract(E e) {
            if (!resultSet.contains(e))
                return this;
            OSet<E> copy = copyOSet(resultSet);
            copy.removeNode(e);
            return new OSetResult(copy);
        }

        @Override
        public Boolean before(E x, E y) {
            OSetNode<E> xNode = resultSet.findNode(x);
            OSetNode<E> yNode = resultSet.findNode(y);
            return xNode != null && yNode != null && reachable(xNode, yNode) ? Boolean.TRUE : null;
        }

        @Override
        public void setBefore(E x, E y) { //
            Objects.requireNonNull(x);
            Objects.requireNonNull(y);
            if (!resultSet.contains(x) || !resultSet.contains(y))
                return;
            if (x == y)
                throw new IllegalArgumentException("x and y must be different");

            OSetNode<E> xNode = resultSet.findNode(x);
            OSetNode<E> yNode = resultSet.findNode(y);

            if (resultSet.reachable(yNode, xNode)) {
                throw new IllegalArgumentException("Relation y<x already exists – would create cycle");
            }

            resultSet.addEdge(xNode, yNode);
        }

        @Override
        public String toString() {
            return resultSet.toString();
        }
    }

    private static final class OSetNode<E> {
        private OSetNode<E> next;
        private EdgeNode<E> successors;
        private E e;
        private boolean mark;

        public OSetNode(OSetNode<E> next, E element) {
            this.next = next;
            this.e = element;
            this.successors = null;
        }
    }

    private static final class EdgeNode<E> {
        private OSetNode<E> target;
        private EdgeNode<E> next;

        public EdgeNode(OSetNode<E> target, EdgeNode<E> next) {
            this.target = target;
            this.next = next;
        }

    }

    private void addEdge(OSetNode<E> start, OSetNode<E> out) {
        EdgeNode<E> current = start.successors;
        while (current != null) {
            if (current.target == out)
                return;
            current = current.next;
        }
        start.successors = new EdgeNode<>(out, start.successors);
    }
}
