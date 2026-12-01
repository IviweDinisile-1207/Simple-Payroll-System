package simplepayrollsystem.util;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.ListIterator;
import java.util.Objects;
import java.util.function.Function;

/**
 * Hand-written sorting and searching, generic over any type.
 *
 * Java already has Collections.sort (a merge sort variant) and
 * Collections.binarySearch. They are written out here on purpose, to show the
 * recursion and to be able to reason about their cost:
 *
 *   mergeSort     O(n log n) time in every case, O(n) extra memory, stable
 *   binarySearch  O(log n) time, O(1) extra memory, list must already be sorted
 *
 * Compare with a linear search, O(n): for 10 000 payslips, binary search needs
 * at most 14 comparisons where a linear search may need 10 000.
 */
public final class Sorting {

    private Sorting() {
        // static methods only; never instantiated
    }

    /**
     * Sorts the list in place with a recursive merge sort.
     *
     * Stable: items that compare as equal keep their original order. Sorting
     * payslips by department, for example, keeps each department's payslips
     * in the order they were before.
     *
     * @param list       the list to sort; must be modifiable
     * @param comparator decides the order, e.g. Payslip.BY_NET
     */
    public static <T> void mergeSort(List<T> list, Comparator<? super T> comparator) {
        Objects.requireNonNull(list, "list must not be null");
        Objects.requireNonNull(comparator, "comparator must not be null");

        List<T> sorted = sort(new ArrayList<>(list), comparator);

        // Write the result back into the caller's list
        ListIterator<T> it = list.listIterator();
        for (T item : sorted) {
            it.next();
            it.set(item);
        }
    }

    /**
     * The recursion: split the list in half, sort each half, merge them.
     *   Base case: a list of 0 or 1 items is already sorted.
     *   Each level halves the list, so there are log2(n) levels, and merging
     *   every level touches all n items: O(n log n).
     */
    private static <T> List<T> sort(List<T> items, Comparator<? super T> comparator) {
        if (items.size() <= 1) {
            return items;
        }
        int mid = items.size() / 2;
        List<T> left = sort(items.subList(0, mid), comparator);
        List<T> right = sort(items.subList(mid, items.size()), comparator);
        return merge(left, right, comparator);
    }

    /**
     * Combines two sorted lists into one sorted list by repeatedly taking the
     * smaller front item. O(left + right).
     */
    private static <T> List<T> merge(List<T> left, List<T> right, Comparator<? super T> comparator) {
        List<T> result = new ArrayList<>(left.size() + right.size());
        int i = 0;
        int j = 0;
        while (i < left.size() && j < right.size()) {
            // "<= 0" takes from the left on a tie; that is what makes the sort stable
            if (comparator.compare(left.get(i), right.get(j)) <= 0) {
                result.add(left.get(i++));
            } else {
                result.add(right.get(j++));
            }
        }
        // One side has run out; the rest of the other side is already in order
        while (i < left.size()) {
            result.add(left.get(i++));
        }
        while (j < right.size()) {
            result.add(right.get(j++));
        }
        return result;
    }

    /**
     * Finds an item by a key, in a list already sorted by that key.
     *
     * Each step compares the key with the middle item and throws away the half
     * that cannot contain it, so the search area halves every time: O(log n).
     * Written as a loop rather than recursion so it needs no extra memory.
     *
     * Example: binarySearch(payslipsSortedById, "EMP-0006", Payslip::getEmployeeId)
     *
     * @param sorted    the list, sorted ascending by the same key
     * @param key       the value to look for
     * @param keyOf     how to get the key from an item
     * @return the index of a matching item, or -1 if there is none
     */
    public static <T, K extends Comparable<? super K>> int binarySearch(
            List<? extends T> sorted, K key, Function<? super T, ? extends K> keyOf) {
        Objects.requireNonNull(sorted, "sorted must not be null");
        Objects.requireNonNull(key, "key must not be null");
        Objects.requireNonNull(keyOf, "keyOf must not be null");

        int low = 0;
        int high = sorted.size() - 1;
        while (low <= high) {
            int mid = low + (high - low) / 2; // not (low + high) / 2, which can overflow
            int cmp = keyOf.apply(sorted.get(mid)).compareTo(key);
            if (cmp == 0) {
                return mid;
            } else if (cmp < 0) {
                low = mid + 1;   // middle is too small: the key can only be to the right
            } else {
                high = mid - 1;  // middle is too big: the key can only be to the left
            }
        }
        return -1;
    }
}
