import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;

/**
 * Container mit partieller Ordnung
 * before() gibt Iterator über Zwischenelemente zurück.
 *
 * Invariante: Ordnungsbeziehungen sind azyklisch, Einträge sind eindeutig, size >= 0, wenn c!= null: Alle Beziehungen erfüllen c.before(x,<) != null
 */
public class ISet<E> implements OrdSet<E, Iterator<E>> {
    private Node<E> vertices;
    private int size;
    private Ordered<? super E, ?> orderRelation;

    public ISet(Ordered<? super E, ?> orderRelation) {
        this.orderRelation = orderRelation;
    }

    @Override
    public void check(Ordered<? super E, ?> c) {
        for (Node<E> n = vertices; n != null; n = n.next) {
            for (Edge<E> e = n.out; e != null; e = e.next) {
                if (c.before(n.item, e.target.item) == null) {
                    throw new IllegalArgumentException("edge " + n.item + " -> " + e.target.item + " is not allowed.");
                }
            }
        }
        orderRelation = c;
    }

    @Override
    public void checkForced(Ordered<? super E, ?> c) {
        for (Node<E> n = vertices; n != null; n = n.next) {
            Edge<E> e = n.out;
            Edge<E> prev = null;
            while (e != null) {
                Edge<E> next = e.next;
                if (c.before(n.item, e.target.item) == null) {
                    if (prev == null) {
                        n.out = next;
                    } else {
                        prev.next = next;
                    }
                } else {
                    prev = e;
                }
                e = next;
            }
        }
        orderRelation = c;
    }

    @Override
    public Iterator<E> iterator() {
        return new Iterator<E>() {
            private Node<E> cur = vertices;

            @Override
            public boolean hasNext() {
                return cur != null;
            }

            @Override
            public E next() {
                if (cur == null) throw new NoSuchElementException();
                E v = cur.item;
                cur = cur.next;
                return v;
            }
        };
    }

    /**
     *
     * post condition:
     */
    @Override
    public Iterator<E> before(E x, E y) {
        Objects.requireNonNull(x); Objects.requireNonNull(y);

        Node<E> nx = findNode(x);
        Node<E> ny = findNode(y);
        if (nx == null || ny == null) {
            return null;
        }

        ResultNode<E> resHead = null;
        ResultNode<E> resTail = null;

        for (Node<E> n = vertices; n != null; n = n.next) {
            if (n == nx || n == ny) continue;

            if (!reachable(nx, n)) continue;

            if (!reachable(n, ny)) continue;

            ResultNode<E> rn = new ResultNode<>(n, null);
            if (resHead == null) {
                resHead = resTail = rn;
            } else {
                resTail.next = rn;
                resTail = rn;
            }
        }

        ResultNode<E> finalResHead = resHead;
        return new Iterator<E>() {
            private ResultNode<E> cur = finalResHead;

            @Override
            public boolean hasNext() {
                return cur != null;
            }

            @Override
            public E next() {
                if (cur == null) throw new NoSuchElementException();
                E v = cur.node.item;
                cur = cur.next;
                return v;
            }
        };
    }

    @Override
    public void setBefore(E x, E y) {
        Objects.requireNonNull(x);
        Objects.requireNonNull(y);
        if (x == y) {
            throw new IllegalArgumentException("x and y must be different");
        }
        if (orderRelation != null && orderRelation.before(x, y) == null) {
            throw new IllegalArgumentException("Relation x<y not allowed by c");
        }

        Node<E> nx = findNode(x);
        Node<E> ny = findNode(y);
        if (nx != null && ny != null && reachable(ny, nx)) {
            throw new IllegalArgumentException("Relation y<x already exists – would create cycle");
        }

        if (nx == null)
            nx = addNode(x);
        if (ny == null)
            ny = addNode(y);

        addEdge(nx, ny);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (E item : this) {
            Node<E> n = findNode(item);
            if (n != null) {
                sb.append(n.item);
                Edge<E> e = n.out;
                while (e != null) {
                    sb.append(" -> ");
                    sb.append(e.target.item);
                    e = e.next;
                }
                sb.append("\n");
            }
        }
        return sb.toString();
    }

    private Node<E> findNode(E e) {
        for (Node<E> n = vertices; n != null; n = n.next) {
            if (n.item == e) {
                return n;
            }
        }
        return null;
    }

    private Node<E> addNode(E e) {
        Node<E> n = findNode(e);
        if (n != null) return n;
        n = new Node<>(e, vertices);
        vertices = n;
        size++;
        return n;
    }

    private void addEdge(Node<E> n1, Node<E> n2) {
        for (Edge<E> e = n1.out; e != null; e = e.next) {
            if (e.target == n2) {
                return;
            }
        }
        n1.out = new Edge<>(n2, n1.out);
    }

    @Override
    public int size() {
        return size;
    }
    public boolean isEmpty() { return size == 0; }

    private boolean reachable(Node<E> start, Node<E> goal) {
        clearMarks();
        return dfs(start, goal);
    }

    private boolean dfs(Node<E> u, Node<E> goal) {
        if (u == goal) return true;
        u.mark = true;
        for (Edge<E> e = u.out; e != null; e = e.next) {
            Node<E> v = e.target;
            if (!v.mark && dfs(v, goal)) {
                return true;
            }
        }
        return false;
    }

    private void clearMarks() {
        for (Node<E> n = vertices; n != null; n = n.next) {
            n.mark = false;
        }
    }

    private static final class Node<E> {
        private E item;
        private Edge<E> out;
        private Node<E> next;
        private boolean mark;
        public Node(E item, Node<E> next) {
            this.item = item;
            this.next = next;
        }
    }

    private static final class Edge<E> {
        private Node<E> target;
        private Edge<E> next;

        public Edge(Node<E> target, Edge<E> next) {
            this.target = target;
            this.next = next;
        }
    }

    private static final class ResultNode<E> {
        private Node<E> node;
        private ResultNode<E> next;
        public ResultNode(Node<E> node, ResultNode<E> next) {
            this.node = node;
            this.next = next;
        }
    }
}
