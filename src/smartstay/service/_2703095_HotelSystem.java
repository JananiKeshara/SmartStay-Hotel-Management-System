package smartstay.service;

import smartstay.exception._2703095_InvalidInputException;
import smartstay.exception._2703095_RoomNotFoundException;
import smartstay.model._2703095_AvailabilityStatus;
import smartstay.model._2703095_BedType;
import smartstay.model._2703095_Guest;
import smartstay.model._2703095_Invoice;
import smartstay.model._2703095_Reservation;
import smartstay.model._2703095_Room;
import smartstay.model._2703095_RoomType;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * One entry point to the whole system (Facade pattern).
 */
public class _2703095_HotelSystem {

    private final _2703095_GuestManager guestManager = new _2703095_GuestManager();
    private final _2703095_RoomManager roomManager = new _2703095_RoomManager();
    private final _2703095_ReservationManager reservationManager = new _2703095_ReservationManager();
    private final _2703095_AuthService authService = new _2703095_AuthService(guestManager);
    private final _2703095_BillCalculator billCalculator = new _2703095_BillCalculator();
    private final _2703095_FileStorage storage = new _2703095_FileStorage();

    public _2703095_HotelSystem() {
        loadData();
    }

    // On the first run (no rooms file)>>> starts with the sample rooms.
    private void loadData() {
        try {
            boolean roomsLoaded = storage.loadRooms(roomManager);
            if (!roomsLoaded) {
                roomManager.loadSampleRooms();
                saveAll();   // creates the data files straight away
            }
            storage.loadGuests(guestManager);
            // Guests and rooms must be loaded before reservations refer to them.
            storage.loadReservations(reservationManager, guestManager, roomManager);
        } catch (IOException e) {
            System.out.println("Could not load saved data: " + e.getMessage());
            if (roomManager.getAllRooms().isEmpty()) {
                roomManager.loadSampleRooms();
            }
        }
    }

    // Writes all three files. A failure is reported but does not stop the program.
    private void saveAll() {
        try {
            storage.saveRooms(roomManager);
            storage.saveGuests(guestManager);
            storage.saveReservations(reservationManager);
        } catch (IOException e) {
            System.out.println("Warning: could not save data: " + e.getMessage());
        }
    }

    // ---------- Login and registration ----------

    public boolean loginAdmin(String username, String password) {
        return authService.loginAdmin(username, password);
    }

    
    public _2703095_Guest loginGuest(String idNumber) {
        return authService.loginGuest(idNumber);
    }

    public _2703095_Guest registerGuest(String idNumber, String name, String contact, String email)
        throws _2703095_InvalidInputException {
        _2703095_Guest guest = guestManager.register(idNumber, name, contact, email);
        saveAll();
        return guest;
    }

    // ---------- Room management (admin) ----------

    public List<_2703095_Room> getAllRooms() {
        return roomManager.getAllRooms();
    }

    public _2703095_Room findRoom(String roomId) throws _2703095_RoomNotFoundException {
        return roomManager.findRoom(roomId);
    }

    public _2703095_Room addRoom(String roomId, _2703095_RoomType type, _2703095_BedType bedType)
        throws _2703095_InvalidInputException {
        _2703095_Room room = roomManager.addRoom(roomId, type, bedType);
        saveAll();
        return room;
    }

    public void updateBedType(String roomId, _2703095_BedType bedType)
        throws _2703095_RoomNotFoundException, _2703095_InvalidInputException {
        roomManager.updateBedType(roomId, bedType);
        saveAll();
    }

    public void updateStatus(String roomId, _2703095_AvailabilityStatus status)
        throws _2703095_RoomNotFoundException, _2703095_InvalidInputException {
        roomManager.updateStatus(roomId, status);
        saveAll();
    }

    public void removeRoom(String roomId)
        throws _2703095_RoomNotFoundException, _2703095_InvalidInputException {
        _2703095_Room room = roomManager.findRoom(roomId);
        if (reservationManager.hasActiveReservations(room)) {
            throw new _2703095_InvalidInputException("Room " + room.getRoomId()
            + " has active reservations and cannot be removed. Cancel them first.");
        }
        roomManager.removeRoom(roomId);
        saveAll();
    }

    // ---------- Guest features ----------

    
    public List<_2703095_Room> searchAvailableRooms(_2703095_RoomType type, LocalDate checkIn, LocalDate checkOut)
        throws _2703095_InvalidInputException {
        return reservationManager.findAvailableRooms(roomManager.getAllRooms(),
        type, checkIn, checkOut);
    }

    public _2703095_Reservation makeReservation(_2703095_Guest guest, _2703095_Room room, LocalDate checkIn,
        LocalDate checkOut, int numberOfGuests)
        throws _2703095_InvalidInputException {
        _2703095_Reservation reservation = reservationManager.makeReservation(
        guest, room, checkIn, checkOut, numberOfGuests);
        saveAll();
        return reservation;
    }

    
    public double cancelReservation(_2703095_Reservation reservation) throws _2703095_InvalidInputException {
        double refund = reservationManager.cancelReservation(reservation);
        saveAll();
        return refund;
    }

    public _2703095_Invoice generateInvoice(_2703095_Reservation reservation) throws _2703095_InvalidInputException {
        return billCalculator.calculate(reservation);
    }

    // ---------- Reservation search and views ----------

    public _2703095_Reservation findReservationById(String bookingId) {
        return reservationManager.findByBookingId(bookingId);
    }

    public List<_2703095_Reservation> searchReservationsByName(String namePart) {
        return reservationManager.searchByGuestName(namePart);
    }

    public List<_2703095_Reservation> getReservationsByCheckIn(LocalDate date) {
        return reservationManager.getReservationsByCheckIn(date);
    }

    public Map<LocalDate, List<_2703095_Reservation>> getReservationsGroupedByCheckIn() {
        return reservationManager.groupByCheckInDate();
    }

    public List<_2703095_Reservation> getAllReservations() {
        return reservationManager.getAllReservations();
    }

    
    public List<_2703095_Reservation> getReservationsForGuest(_2703095_Guest guest) {
        List<_2703095_Reservation> own = new ArrayList<>();
        for (_2703095_Reservation r : reservationManager.getAllReservations()) {
            if (r.getGuest().getIdNumber().equals(guest.getIdNumber())) {
                own.add(r);
            }
        }
        return own;
    }
}