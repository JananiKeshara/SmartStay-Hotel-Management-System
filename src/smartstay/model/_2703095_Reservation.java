package smartstay.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

// A booking made by a guest for one room over a range of dates. 
public class _2703095_Reservation {

    // Refundable booking advance charged at the time of reservation -- from case study

    public static final double BOOKING_ADVANCE = 10000.00;

    private final String bookingId;
    private final _2703095_Guest guest;
    private final _2703095_Room room;
    private final LocalDate checkInDate;
    private final LocalDate checkOutDate;
    private final int numberOfGuests;
    private _2703095_ReservationStatus status;

    public _2703095_Reservation(String bookingId, _2703095_Guest guest, _2703095_Room room,
                       LocalDate checkInDate, LocalDate checkOutDate, int numberOfGuests) {
        this.bookingId = bookingId;
        this.guest = guest;
        this.room = room;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
        this.numberOfGuests = numberOfGuests;
        this.status = _2703095_ReservationStatus.CONFIRMED;   // new bookings start confirmed
    }

    public String getBookingId() { return bookingId; }
    public _2703095_Guest getGuest() { return guest; }
    public _2703095_Room getRoom() { return room; }
    public LocalDate getCheckInDate() { return checkInDate; }
    public LocalDate getCheckOutDate() { return checkOutDate; }
    public int getNumberOfGuests() { return numberOfGuests; }
    public _2703095_ReservationStatus getStatus() { return status; }

    // Number of nights between check-in and check-out. 
    public long getNights() {
        return ChronoUnit.DAYS.between(checkInDate, checkOutDate);
    }

    public boolean isCancelled() {
        return status == _2703095_ReservationStatus.CANCELLED;
    }

    
    public void cancel() {
        this.status = _2703095_ReservationStatus.CANCELLED;
    }

     
    public boolean overlaps(LocalDate otherCheckIn, LocalDate otherCheckOut) {
        return checkInDate.isBefore(otherCheckOut) && otherCheckIn.isBefore(checkOutDate);
    }

    @Override
    public String toString() {
        return String.format("%-8s | %-24s | %-5s | %s to %s | %d night(s) | %d guest(s) | %s",
                bookingId, guest.getFullName(), room.getRoomId(),
                checkInDate, checkOutDate, getNights(), numberOfGuests, status);
    }
}
