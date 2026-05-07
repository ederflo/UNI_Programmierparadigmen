import java.time.MonthDay;
import java.util.*;

// --- [OBJECT-ORIENTED] ---
/**
 * CLASS INVARIANT:
 *  - weatherByDay is never null.
 *  - All keys in weatherByDay are non-null MonthDay values.
 *  - All values in weatherByDay are non-null WeatherData objects.
 *  - No duplicate keys (enforced by Map semantics).
 */
public class WeatherHistory {

    private final Map<MonthDay, WeatherData> weatherByDay = new HashMap<>();

    // --- [OBJECT-ORIENTED] ---
    /**
     * PRECONDITION:
     *  - day != null
     * POSTCONDITION:
     *  - Returns true if weatherByDay contains data for the given day.
     *  - Does not modify the object state.
     */
    public boolean has(MonthDay day) {
        return weatherByDay.containsKey(day);
    }

    // --- [OBJECT-ORIENTED] ---
    /**
     * PRECONDITION:
     *  - day != null
     * POSTCONDITION:
     *  - Returns the WeatherData for the given day, or null if none exists.
     *  - Does not modify the object state.
     */
    public WeatherData get(MonthDay day) {
        return weatherByDay.get(day);
    }

    // --- [OBJECT-ORIENTED] ---
    /**
     * PRECONDITIONS:
     *  - day != null
     *  - data != null
     * POSTCONDITIONS:
     *  - Adds or replaces the entry (day -> data) in weatherByDay.
     *  - Class invariant remains valid.
     */
    public void put(MonthDay day, WeatherData data) {
        weatherByDay.put(day, data);
    }

    // --- [OBJECT-ORIENTED] ---
    /**
     * PRECONDITIONS:
     *  - data != null
     *  - All keys and values in data are non-null.
     * POSTCONDITIONS:
     *  - All entries from 'data' are copied into weatherByDay.
     *  - Existing entries with the same key are replaced.
     */
    public void putAll(Map<MonthDay, WeatherData> data) {
        weatherByDay.putAll(data);
    }

    // --- [OBJECT-ORIENTED] ---
    /**
     * POSTCONDITION:
     *  - All entries in weatherByDay are removed.
     *  - The map remains non-null (empty state).
     */
    public void clear() {
        weatherByDay.clear();
    }
}
