/**
 * Honigbiene mit Sortenbezeichnung.
 *
 * Invariante: description, sort bleibt unverändert
 */
public class HoneyBee extends Bee implements Modifiable<String, HoneyBee> {
    private final String sort;

    public HoneyBee(String description, String sort) {
        super(description);
        this.sort = sort;
    }
    public HoneyBee(HoneyBee other) {
        super(other.getDescription());
        sort = other.sort;
    }

    @Override
    public HoneyBee add(String s) {
        if (!s.isEmpty()) {
            StringBuilder sb = new StringBuilder();
            sb.append(getDescription());
            sb.append(s);
            return new HoneyBee(sb.toString(), sort);
        }
        return this;
    }

    @Override
    public HoneyBee subtract(String s) {
        if (!s.isEmpty() && getDescription().contains(s)) {
            String descriptionCopy = getDescription();
            String newDescription = descriptionCopy.replace(s, "");
            return new HoneyBee(newDescription, sort);
        }
        return this;
    }

    public boolean compareStrings(String b) {
        if (getDescription() == null || b == null) {
            throw new IllegalArgumentException("Strings must not be null");
        }

        int lenA = getDescription().length();
        int lenB = b.length();
        int minLen = Math.min(lenA, lenB);

        for (int i = 0; i < minLen; i++) {
            char ca = getDescription().charAt(i);
            char cb = b.charAt(i);

            if (ca < cb) {
                return true;
            }
            if (ca > cb) {
                return false;
            }
        }

        if (lenA < lenB) return true;
        return false;
    }

    public String sort() {
        return sort;
    }

    public HoneyBee copy() {
        return new HoneyBee(this);
    }

    @Override
    public String toString() {
        return getDescription();
    }
}
