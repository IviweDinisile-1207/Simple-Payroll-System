package simplepayrollsystem.util;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import simplepayrollsystem.model.Identifiable;

/**
 * Stores objects by their ID, with no duplicates. Generic, so the same class
 * holds employees (Repository&lt;Employee&gt;) and timesheets
 * (Repository&lt;Timesheet&gt;). The bound "T extends Identifiable" is what
 * lets it call getId() on any T.
 *
 * Backed by a LinkedHashMap: lookups by ID are O(1), like a HashMap, but
 * getAll() returns items in the order they were added (the file's order).
 *
 * Not synchronized. It is filled on one thread while the CSVs load; during the
 * pay run the worker threads only read from it, which is safe.
 */
public class Repository<T extends Identifiable> {

    private final Map<String, T> items = new LinkedHashMap<>();

    /**
     * Adds an item unless one with the same ID is already stored.
     * O(1).
     *
     * @return true if added, false if the ID was a duplicate (the first one is kept)
     */
    public boolean add(T item) {
        Objects.requireNonNull(item, "item must not be null");
        return items.putIfAbsent(item.getId(), item) == null;
    }

    /** O(1). @return the item with this ID, or empty if there is none */
    public Optional<T> findById(String id) {
        return Optional.ofNullable(items.get(id));
    }

    /** O(1). */
    public boolean contains(String id) {
        return items.containsKey(id);
    }

    /** O(n). @return a copy of every item, in the order they were added */
    public List<T> getAll() {
        return new ArrayList<>(items.values());
    }

    public int size() {
        return items.size();
    }

    /** Empties the repository, e.g. before loading a new file. */
    public void clear() {
        items.clear();
    }
}
