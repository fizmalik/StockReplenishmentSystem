package algorithms;

import java.util.*;

public class MergeSort {

    public static <T> void sort(List<T> list, Comparator<? super T> cmp) {
        int n = list.size();
        if (n < 2) return;
        @SuppressWarnings("unchecked")
        Comparator<Object> c = (Comparator<Object>) cmp;
        Object[] a = list.toArray();
        Object[] tmp = new Object[n];
        mergeSort(a, tmp, 0, n - 1, c);
        for (int i = 0; i < n; i++) {
            @SuppressWarnings("unchecked")
            T item = (T) a[i];
            list.set(i, item);
        }
    }

    private static void mergeSort(Object[] a, Object[] tmp, int lo, int hi, Comparator<Object> c) {
        if (lo >= hi) return;
        int mid = (lo + hi) >>> 1;
        mergeSort(a, tmp, lo, mid, c);
        mergeSort(a, tmp, mid + 1, hi, c);

        int i = lo, j = mid + 1, k = lo;
        while (i <= mid && j <= hi) {
            tmp[k++] = c.compare(a[i], a[j]) <= 0 ? a[i++] : a[j++];
        }
        while (i <= mid) tmp[k++] = a[i++];
        while (j <= hi) tmp[k++] = a[j++];
        for (k = lo; k <= hi; k++) a[k] = tmp[k];
    }
}