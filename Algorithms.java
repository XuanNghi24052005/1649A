import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;

public class Algorithms {
    // -------- Sorting --------
    public static <T> List<T> insertionSort(List<T> arr, Comparator<T> cmp) {
        List<T> a = new ArrayList<>(arr);
        for (int i = 1; i < a.size(); i++) {
            T cur = a.get(i);
            int j = i - 1;
            while (j >= 0 && cmp.compare(a.get(j), cur) > 0) {
                a.set(j + 1, a.get(j));
                j--;
            }
            a.set(j + 1, cur);
        }
        return a;
    }

    public static <T> List<T> selectionSort(List<T> arr, Comparator<T> cmp) {
        List<T> a = new ArrayList<>(arr);
        for (int i = 0; i < a.size(); i++) {
            int min = i;
            for (int j = i + 1; j < a.size(); j++) {
                if (cmp.compare(a.get(j), a.get(min)) < 0) min = j;
            }
            T tmp = a.get(i);
            a.set(i, a.get(min));
            a.set(min, tmp);
        }
        return a;
    }

    public static <T> List<T> mergeSort(List<T> arr, Comparator<T> cmp) {
        if (arr.size() <= 1) return new ArrayList<>(arr);
        int mid = arr.size() / 2;
        List<T> left = mergeSort(arr.subList(0, mid), cmp);
        List<T> right = mergeSort(arr.subList(mid, arr.size()), cmp);
        return merge(left, right, cmp);
    }

    private static <T> List<T> merge(List<T> left, List<T> right, Comparator<T> cmp) {
        List<T> out = new ArrayList<>(left.size() + right.size());
        int i = 0, j = 0;
        while (i < left.size() && j < right.size()) {
            if (cmp.compare(left.get(i), right.get(j)) <= 0) {
                out.add(left.get(i++));
            } else {
                out.add(right.get(j++));
            }
        }
        while (i < left.size()) out.add(left.get(i++));
        while (j < right.size()) out.add(right.get(j++));
        return out;
    }

    public static <T> List<T> quickSort(List<T> arr, Comparator<T> cmp) {
        List<T> a = new ArrayList<>(arr);
        quickSortInPlace(a, 0, a.size() - 1, cmp);
        return a;
    }

    private static <T> void quickSortInPlace(List<T> a, int lo, int hi, Comparator<T> cmp) {
        if (lo >= hi) return;
        T pivot = a.get((lo + hi) / 2);
        int i = lo, j = hi;
        while (i <= j) {
            while (cmp.compare(a.get(i), pivot) < 0) i++;
            while (cmp.compare(a.get(j), pivot) > 0) j--;
            if (i <= j) {
                T tmp = a.get(i);
                a.set(i, a.get(j));
                a.set(j, tmp);
                i++; j--;
            }
        }
        quickSortInPlace(a, lo, j, cmp);
        quickSortInPlace(a, i, hi, cmp);
    }

    // -------- Searching --------
    public static <T, K extends Comparable<K>> int linearSearch(List<T> list, K key, Function<T, K> keyFn) {
        for (int i = 0; i < list.size(); i++) {
            if (keyFn.apply(list.get(i)).compareTo(key) == 0) return i;
        }
        return -1;
    }

    public static <T, K extends Comparable<K>> int binarySearch(List<T> sorted, K key, Function<T, K> keyFn) {
        int lo = 0, hi = sorted.size() - 1;
        while (lo <= hi) {
            int mid = (lo + hi) / 2;
            K midKey = keyFn.apply(sorted.get(mid));
            int c = midKey.compareTo(key);
            if (c == 0) return mid;
            if (c < 0) lo = mid + 1; else hi = mid - 1;
        }
        return -1;
    }
}
