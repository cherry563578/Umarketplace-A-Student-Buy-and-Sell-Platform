package umarketplace.util;

import java.util.List;
import java.util.ArrayList;

public final class Algorithms {

    private Algorithms() {}

    // LINEAR SEARCH: returns items whose title contains query (case-insensitive)
    public static <T> List<T> linearSearchByTitle(List<T> source,
                                                  java.util.function.Function<T, String> titleGetter,
                                                  String query) {
        List<T> result = new ArrayList<>();
        if (source == null || query == null) return result;
        String q = query.trim().toLowerCase();
        if (q.isEmpty()) { result.addAll(source); return result; }
        for (int i = 0; i < source.size(); i++) {           // linear pass O(n)
            String title = titleGetter.apply(source.get(i));
            if (title != null && title.toLowerCase().contains(q)) {
                result.add(source.get(i));
            }
        }
        return result;
    }

    // MERGE SORT (stable). Comparator-less variant uses natural ordering via a comparator
    public static <T> void mergeSort(List<T> list, java.util.Comparator<T> cmp) {
        if (list == null || list.size() < 2) return;
        int mid = list.size() / 2;
        List<T> left  = new ArrayList<>(list.subList(0, mid));
        List<T> right = new ArrayList<>(list.subList(mid, list.size()));
        mergeSort(left, cmp);
        mergeSort(right, cmp);
        merge(left, right, list, cmp);
    }

    private static <T> void merge(List<T> left, List<T> right, List<T> out,
                                  java.util.Comparator<T> cmp) {
        int i = 0, j = 0, k = 0;
        while (i < left.size() && j < right.size()) {
            if (cmp.compare(left.get(i), right.get(j)) <= 0) {
                out.set(k++, left.get(i++));
            } else {
                out.set(k++, right.get(j++));
            }
        }
        while (i < left.size())  out.set(k++, left.get(i++));
        while (j < right.size()) out.set(k++, right.get(j++));
    }
}