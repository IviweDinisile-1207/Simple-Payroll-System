package simplepayrollsystem.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.Random;
import org.junit.Test;

/**
 * Merge sort and binary search, including checks of their cost. The cost
 * tests count comparisons, so they do not depend on how fast the computer is.
 */
public class SortingTest {

    private static final Comparator<Integer> NATURAL = Comparator.naturalOrder();

    /** An item whose key can repeat; seq remembers where it started, to test stability. */
    private static final class Item {
        final int key, seq;

        Item(int key, int seq) {
            this.key = key;
            this.seq = seq;
        }
    }

    private static List<Integer> sorted(List<Integer> input) {
        List<Integer> list = new ArrayList<>(input);
        Sorting.mergeSort(list, NATURAL);
        return list;
    }

    @Test
    public void sortsSmallLists() {
        assertEquals(List.of(), sorted(List.of()));
        assertEquals(List.of(7), sorted(List.of(7)));
        assertEquals(List.of(1, 2, 3, 4, 5), sorted(List.of(5, 4, 3, 2, 1)));
        assertEquals(List.of(1, 2, 2, 3, 3, 3), sorted(List.of(3, 2, 3, 1, 3, 2)));
    }

    @Test
    public void isStableEqualKeysKeepTheirOrder() {
        List<Item> items = new ArrayList<>();
        int[] keys = {2, 1, 2, 1, 2, 1};
        for (int i = 0; i < keys.length; i++) {
            items.add(new Item(keys[i], i));
        }
        Sorting.mergeSort(items, Comparator.comparingInt(it -> it.key));
        int[] expectedSeq = {1, 3, 5, 0, 2, 4};
        for (int i = 0; i < items.size(); i++) {
            assertEquals(expectedSeq[i], items.get(i).seq);
        }
    }

    @Test
    public void agreesWithCollectionsSortOnAThousandRandomLists() {
        Random random = new Random(42); // fixed seed: the same lists every run
        for (int trial = 0; trial < 1000; trial++) {
            List<Integer> list = new ArrayList<>();
            int n = random.nextInt(50);
            for (int i = 0; i < n; i++) {
                list.add(random.nextInt(20));
            }
            List<Integer> expected = new ArrayList<>(list);
            Collections.sort(expected);
            assertEquals(expected, sorted(list));
        }
    }

    @Test
    public void worksOnALinkedListToo() {
        List<Integer> list = new LinkedList<>(List.of(3, 1, 2));
        Sorting.mergeSort(list, NATURAL);
        assertEquals(List.of(1, 2, 3), list);
    }

    @Test
    public void mergeSortNeedsAtMostNTimesLog2NComparisons() {
        int n = 10_000;
        List<Integer> list = new ArrayList<>();
        Random random = new Random(7);
        for (int i = 0; i < n; i++) {
            list.add(random.nextInt());
        }
        int[] comparisons = {0};
        Sorting.mergeSort(list, (a, b) -> {
            comparisons[0]++;
            return Integer.compare(a, b);
        });
        int log2n = 32 - Integer.numberOfLeadingZeros(n - 1); // ceil(log2 10000) = 14
        assertTrue(comparisons[0] + " comparisons", comparisons[0] <= n * log2n);
    }

    @Test
    public void binarySearchFindsEveryItemAndOnlyThose() {
        List<Integer> evens = new ArrayList<>();
        for (int i = 0; i < 500; i++) {
            evens.add(i * 2);
        }
        for (int i = 0; i < 500; i++) {
            assertEquals(i, Sorting.binarySearch(evens, i * 2, (Integer v) -> v));
            assertEquals(-1, Sorting.binarySearch(evens, i * 2 + 1, (Integer v) -> v));
        }
        assertEquals(-1, Sorting.binarySearch(evens, -4, (Integer v) -> v));
        assertEquals(-1, Sorting.binarySearch(List.<Integer>of(), 1, (Integer v) -> v));
    }

    @Test
    public void binarySearchNeedsAtMostLog2NPlusOneComparisons() {
        int n = 1_000_000;
        List<Integer> list = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            list.add(i);
        }
        int worst = 0;
        Random random = new Random(3);
        for (int k = 0; k < 1000; k++) {
            int[] comparisons = {0};
            Sorting.binarySearch(list, random.nextInt(2 * n) - n / 2, (Integer v) -> {
                comparisons[0]++;
                return v;
            });
            worst = Math.max(worst, comparisons[0]);
        }
        assertTrue("worst case " + worst, worst <= 20); // floor(log2 1,000,000) + 1 = 20
    }
}
