package smartstay.service;

import smartstay.exception._2703095_InvalidInputException;
import smartstay.exception._2703095_RoomNotFoundException;
import smartstay.model._2703095_AvailabilityStatus;
import smartstay.model._2703095_BedType;
import smartstay.model._2703095_Room;
import smartstay.model._2703095_RoomType;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import smartstay.model._2703095_Guest;
import java.util.Comparator;

import smartstay.model._2703095_Reservation;
import smartstay.model._2703095_ReservationStatus;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

// Saves data to CSV files in the data folder and loads it back. 
public class _2703095_FileStorage {

    private static final String DATA_FOLDER = "data";
    private static final String ROOMS_FILE = "rooms.csv";
    private static final String GUESTS_FILE = "guests.csv";
    private static final String RESERVATIONS_FILE = "reservations.csv";

    private final Path roomsPath = Paths.get(DATA_FOLDER, ROOMS_FILE);
    private final Path guestsPath = Paths.get(DATA_FOLDER, GUESTS_FILE);
    private final Path reservationsPath = Paths.get(DATA_FOLDER, RESERVATIONS_FILE);

    // Every room: roomId,roomType,bedType,status
    public void saveRooms(_2703095_RoomManager roomManager) throws IOException {
        Files.createDirectories(Paths.get(DATA_FOLDER));   

        List<String> lines = new ArrayList<>();
        for (_2703095_Room room : roomManager.getAllRooms()) {
            lines.add(room.getRoomId() + ","
                    + room.getRoomType().name() + ","
                    + room.getBedType().name() + ","
                    + room.getStatus().name());
        }
        Files.write(roomsPath, lines);   
    }

    
    public boolean loadRooms(_2703095_RoomManager roomManager) throws IOException {
        if (!Files.exists(roomsPath)) {
            return false;   // first run >>> nothing saved yet
        }

        for (String line : Files.readAllLines(roomsPath)) {
            if (line.isBlank()) {
                continue;
            }
            String[] parts = line.split(",");
            try {
                roomManager.addRoom(parts[0], _2703095_RoomType.valueOf(parts[1]), _2703095_BedType.valueOf(parts[2]));
                roomManager.updateStatus(parts[0], _2703095_AvailabilityStatus.valueOf(parts[3]));
            } catch (_2703095_InvalidInputException | _2703095_RoomNotFoundException
                |IllegalArgumentException | ArrayIndexOutOfBoundsException e) {
                System.out.println("Skipped a damaged room line: " + line);
            }
        }
        return true;
    }

    
    
    public void saveGuests(_2703095_GuestManager guestManager) throws IOException {
        Files.createDirectories(Paths.get(DATA_FOLDER));

        List<_2703095_Guest> sorted = new ArrayList<>(guestManager.getAll());
        sorted.sort(Comparator.comparing(_2703095_Guest::getIdNumber));   // same order every save

        List<String> lines = new ArrayList<>();
        for (_2703095_Guest guest : sorted) {
            lines.add(guest.getIdNumber() + ","
                    + guest.getFullName() + ","
                    + guest.getContactNumber() + ","
                    + guest.getEmail());
        }
        Files.write(guestsPath, lines);
    }

    
    public boolean loadGuests(_2703095_GuestManager guestManager) throws IOException {
        if (!Files.exists(guestsPath)) {
            return false;   // first run: nothing saved yet
        }

        for (String line : Files.readAllLines(guestsPath)) {
            if (line.isBlank()) {
                continue;
            }
            String[] parts = line.split(",");
            try {
                guestManager.register(parts[0], parts[1], parts[2], parts[3]);
            } catch (_2703095_InvalidInputException | ArrayIndexOutOfBoundsException e) {
                System.out.println("Skipped a damaged guest line: " + line);
            }
        }
        return true;
    }

    
    
    // bookingId,guestId,roomId,checkIn,checkOut,numberOfGuests,status
    public void saveReservations(_2703095_ReservationManager reservationManager) throws IOException {
        Files.createDirectories(Paths.get(DATA_FOLDER));

        List<String> lines = new ArrayList<>();
        for (_2703095_Reservation r : reservationManager.getAllReservations()) {
            lines.add(r.getBookingId() + ","
                    + r.getGuest().getIdNumber() + ","
                    + r.getRoom().getRoomId() + ","
                    + r.getCheckInDate() + ","
                    + r.getCheckOutDate() + ","
                    + r.getNumberOfGuests() + ","
                    + r.getStatus().name());
        }
        Files.write(reservationsPath, lines);
    }


    public boolean loadReservations(_2703095_ReservationManager reservationManager,
                                    _2703095_GuestManager guestManager,
                                    _2703095_RoomManager roomManager) throws IOException {
        if (!Files.exists(reservationsPath)) {
            return false;   // first run: nothing saved yet
        }

        for (String line : Files.readAllLines(reservationsPath)) {
            if (line.isBlank()) {
                continue;
            }
            String[] parts = line.split(",");
            try {
                _2703095_Guest guest = guestManager.findById(parts[1]);
                if (guest == null) {
                    throw new IllegalArgumentException("Unknown guest " + parts[1]);
                }
                _2703095_Room room = roomManager.findRoom(parts[2]);

                _2703095_Reservation reservation = new _2703095_Reservation(parts[0], guest, room,
                        LocalDate.parse(parts[3]), LocalDate.parse(parts[4]),
                        Integer.parseInt(parts[5]));

                if (_2703095_ReservationStatus.valueOf(parts[6]) == _2703095_ReservationStatus.CANCELLED) {
                    reservation.cancel();   // restore the saved status
                }
                reservationManager.restoreReservation(reservation);
            } catch (_2703095_RoomNotFoundException | DateTimeParseException
                     | IllegalArgumentException | ArrayIndexOutOfBoundsException e) {
                System.out.println("Skipped a damaged reservation line: " + line);
            }
        }
        return true;
    }
}
