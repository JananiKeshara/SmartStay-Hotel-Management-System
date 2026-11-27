package smartstay.service;

import smartstay.util._2703095_SearchUtil;
import smartstay.util._2703095_SortUtil;
import java.util.Map;
import java.util.TreeMap;

import smartstay.exception._2703095_InvalidInputException;
import smartstay.model._2703095_AvailabilityStatus;
import smartstay.model._2703095_Guest;
import smartstay.model._2703095_Reservation;
import smartstay.model._2703095_Room;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import smartstay.model._2703095_RoomType;

// Creates reservations and enforces the booking rules --- from the case study. 
public class _2703095_ReservationManager {

    //(Minimum 2 Days)
    private static final int MIN_DAYS_IN_ADVANCE = 2;

    // Cancellation is blocked when check-in is this many 1 day away or less (24-hour rule). 
    private static final int CANCEL_CUTOFF_DAYS = 1;

    private final List<_2703095_Reservation> reservations = new ArrayList<>();
    private int nextBookingNumber = 1;

    // Normal entry point: uses today's real date.
    public _2703095_Reservation makeReservation(_2703095_Guest guest, _2703095_Room room, LocalDate checkIn,
        LocalDate checkOut, int numberOfGuests)
        throws _2703095_InvalidInputException {
        return makeReservation(guest, room, checkIn, checkOut, numberOfGuests, LocalDate.now());
    }

    // Same method, but "today" is passed in so the 2-day rule can be tested with fixed dates.
    public _2703095_Reservation makeReservation(_2703095_Guest guest, _2703095_Room room, LocalDate checkIn,
        LocalDate checkOut, int numberOfGuests, LocalDate today)
        throws _2703095_InvalidInputException {

        if (guest == null || room == null) {
            throw new _2703095_InvalidInputException("A guest and a room are required.");
        }
        if (checkIn == null || checkOut == null) {
            throw new _2703095_InvalidInputException("Check-in and check-out dates are required.");
        }
        if (numberOfGuests < 1) {
            throw new _2703095_InvalidInputException("At least 1 guest is required.");
        }
        if (!checkOut.isAfter(checkIn)) {
            throw new _2703095_InvalidInputException("Check-out date must be after the check-in date.");
        }
        if (checkIn.isBefore(today.plusDays(MIN_DAYS_IN_ADVANCE))) {
            throw new _2703095_InvalidInputException("Bookings must be made at least "
            + MIN_DAYS_IN_ADVANCE + " days in advance.");
        }
        if (room.getStatus() != _2703095_AvailabilityStatus.AVAILABLE) {
            throw new _2703095_InvalidInputException("Room " + room.getRoomId()
            + " is not available for reservation (status: " + room.getStatus() + ").");
        }
        if (!isRoomFree(room, checkIn, checkOut)) {
            throw new _2703095_InvalidInputException("Room " + room.getRoomId()
            + " is already booked for some of those dates.");
        }

        String bookingId = String.format("BK%04d", nextBookingNumber++);
        _2703095_Reservation reservation = new _2703095_Reservation(bookingId, guest, room,
        checkIn, checkOut, numberOfGuests);
        reservations.add(reservation);
        return reservation;
    }

    // True if no active (not cancelled) reservation for this room overlaps the dates.
    public boolean isRoomFree(_2703095_Room room, LocalDate checkIn, LocalDate checkOut) {
        for (_2703095_Reservation r : reservations) {
            if (!r.isCancelled()
                    && r.getRoom().getRoomId().equals(room.getRoomId())
                    && r.overlaps(checkIn, checkOut)) {
                return false;
            }
        }
        return true;
    }

    // Returns a copy of all reservations, so outside code cannot change the internal list.
    public List<_2703095_Reservation> getAllReservations() {
        return new ArrayList<>(reservations);
    }

    
    // Normal entry point: uses today's real date.
    public double cancelReservation(_2703095_Reservation reservation) throws _2703095_InvalidInputException {
        return cancelReservation(reservation, LocalDate.now());
    }

    // Cancels an eligible reservation and returns the refunded booking advance.
    public double cancelReservation(_2703095_Reservation reservation, LocalDate today)
            throws _2703095_InvalidInputException {
        if (reservation == null) {
            throw new _2703095_InvalidInputException("A reservation is required.");
        }
        if (reservation.isCancelled()) {
            throw new _2703095_InvalidInputException("Reservation " + reservation.getBookingId()
                    + " is already cancelled.");
        }
        // 24-hour rule: no cancellation when check-in is tomorrow or sooner
        if (!reservation.getCheckInDate().isAfter(today.plusDays(CANCEL_CUTOFF_DAYS))) {
            throw new _2703095_InvalidInputException("Reservations cannot be cancelled within 24 hours "
                    + "of the check-in date.");
        }
        reservation.cancel();
        return _2703095_Reservation.BOOKING_ADVANCE;   // advance is refunded on a valid cancellation
    }

    
    // Finds a reservation by booking ID using binary search. >>> Returns null if not found.
    public _2703095_Reservation findByBookingId(String bookingId) {
        List<_2703095_Reservation> sortedById = _2703095_SortUtil.sortByBookingId(reservations);
        return _2703095_SearchUtil.binarySearchByBookingId(sortedById, bookingId);
    }

    // Finds reservations whose guest name include the typed text >>> (partial, any case /low and upper).
    public List<_2703095_Reservation> searchByGuestName(String namePart) {
        return _2703095_SearchUtil.searchByGuestName(reservations, namePart);
    }

    // Groups all reservations by check-in date. (A TreeMap) 
    public Map<LocalDate, List<_2703095_Reservation>> groupByCheckInDate() {
        Map<LocalDate, List<_2703095_Reservation>> grouped = new TreeMap<>();
        for (_2703095_Reservation r : _2703095_SortUtil.sortByCheckIn(reservations)) {
            grouped.computeIfAbsent(r.getCheckInDate(), date -> new ArrayList<>()).add(r);
        }
        return grouped;
    }

    // Returns the reservations that check in on one date (empty list for none).
    public List<_2703095_Reservation> getReservationsByCheckIn(LocalDate date) {
        List<_2703095_Reservation> found = groupByCheckInDate().get(date);
        return (found == null) ? new ArrayList<>() : found;
    }

    
    // Adds a stored reservation without re-checking
    // the booking rules (an old booking would fail the 2-day rule today).
    public void restoreReservation(_2703095_Reservation reservation) {
        reservations.add(reservation);

        // Keep the next booking number ahead of every loaded ID (BK0007 means next is 8).
        int number = Integer.parseInt(reservation.getBookingId().substring(2));
        if (number >= nextBookingNumber) {
            nextBookingNumber = number + 1;
        }
    }

    
    // Finds rooms of the selected type that are Available and free for the whole date range.
    // Passing null as the type searches every room type.
    public List<_2703095_Room> findAvailableRooms(List<_2703095_Room> allRooms, _2703095_RoomType type,
                                         LocalDate checkIn, LocalDate checkOut)
        throws _2703095_InvalidInputException {
        if (checkIn == null || checkOut == null || !checkOut.isAfter(checkIn)) {
            throw new _2703095_InvalidInputException("Check-out date must be after the check-in date.");
        }

        List<_2703095_Room> available = new ArrayList<>();
        for (_2703095_Room room : allRooms) {
            boolean typeMatches = (type == null) || room.getRoomType() == type;
            if (typeMatches
                    && room.getStatus() == _2703095_AvailabilityStatus.AVAILABLE
                    && isRoomFree(room, checkIn, checkOut)) {
                available.add(room);
            }
        }
        return available;
    }

    
    // True if the room has a confirmed reservation that has not finished yet.
    public boolean hasActiveReservations(_2703095_Room room) {
        LocalDate today = LocalDate.now();
        for (_2703095_Reservation r : reservations) {
            if (!r.isCancelled()
                    && r.getRoom().getRoomId().equals(room.getRoomId())
                    && r.getCheckOutDate().isAfter(today)) {
                return true;
            }
        }
        return false;
    }


}
