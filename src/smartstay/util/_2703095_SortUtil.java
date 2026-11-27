package smartstay.util;

import smartstay.model._2703095_Reservation;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

// Hand-written merge sort for reservations (O(n log n), stable). - Algorithm 
public final class _2703095_SortUtil {

    private _2703095_SortUtil() { }   // utility class

    
    public static List<_2703095_Reservation> sortByCheckIn(List<_2703095_Reservation> reservations) {
        return mergeSort(new ArrayList<>(reservations),
                Comparator.comparing(_2703095_Reservation::getCheckInDate));
    }

    
    public static List<_2703095_Reservation> sortByBookingId(List<_2703095_Reservation> reservations) {
        return mergeSort(new ArrayList<>(reservations),
                Comparator.comparing(_2703095_Reservation::getBookingId));
    }

    
    private static List<_2703095_Reservation> mergeSort(List<_2703095_Reservation> list,
                                               Comparator<_2703095_Reservation> order) {
        if (list.size() <= 1) {
            return list;   // base case: 0 or 1 items are already sorted
        }
        int middle = list.size() / 2;
        List<_2703095_Reservation> left = mergeSort(new ArrayList<>(list.subList(0, middle)), order);
        List<_2703095_Reservation> right = mergeSort(new ArrayList<>(list.subList(middle, list.size())), order);
        return merge(left, right, order);
    }

    // Merges two sorted lists into one sorted list.
    private static List<_2703095_Reservation> merge(List<_2703095_Reservation> left, List<_2703095_Reservation> right,
        Comparator<_2703095_Reservation> order) {
        List<_2703095_Reservation> merged = new ArrayList<>();
        int i = 0;
        int j = 0;

        while (i < left.size() && j < right.size()) {
            // <= keeps equal items in their original order (a stable sort)
            if (order.compare(left.get(i), right.get(j)) <= 0) {
                merged.add(left.get(i++));
            } else {
                merged.add(right.get(j++));
            }
        }
        while (i < left.size()) {
            merged.add(left.get(i++));
        }
        while (j < right.size()) {
            merged.add(right.get(j++));
        }
        return merged;
    }
}
