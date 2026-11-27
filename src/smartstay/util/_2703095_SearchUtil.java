package smartstay.util;

import smartstay.model._2703095_Reservation;
import java.util.ArrayList;
import java.util.List;

// Search algorithms for reservations. 
public final class _2703095_SearchUtil {

    private _2703095_SearchUtil() { }   // utility class

    /**
     * Binary search by booking ID, O(log n).
     * The list MUST already be sorted by booking ID 
     * Returns the reservation, or null >>> if there is no match.
     */
    public static _2703095_Reservation binarySearchByBookingId(List<_2703095_Reservation> sortedById, String bookingId) {
        if (bookingId == null) {
            return null;
        }
        String target = bookingId.trim().toUpperCase();
        int low = 0;
        int high = sortedById.size() - 1;

        while (low <= high) {
            int middle = (low + high) / 2;
            int result = sortedById.get(middle).getBookingId().compareTo(target);

            if (result == 0) {
                return sortedById.get(middle);   // found it
            } else if (result < 0) {
                low = middle + 1;                // target is in the upper half
            } else {
                high = middle - 1;               // target is in the lower half
            }
        }
        return null;   // not found
    }

    /**
     * Linear search by guest name, O(n).
     * Matches part of the name and ignores upper/lower case, so "kesh" finds "Keshara".
     * A linear search is used because names are searched by partial text, >>>  binary search cannot do.
     */
    public static List<_2703095_Reservation> searchByGuestName(List<_2703095_Reservation> reservations, String namePart) {
        List<_2703095_Reservation> matches = new ArrayList<>();
        if (namePart == null || namePart.trim().isEmpty()) {
            return matches;   // an empty search returns nothing
        }
        String target = namePart.trim().toLowerCase();

        for (_2703095_Reservation r : reservations) {
            if (r.getGuest().getFullName().toLowerCase().contains(target)) {
                matches.add(r);
            }
        }
        return matches;
    }
}
