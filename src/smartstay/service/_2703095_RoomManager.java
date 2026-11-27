package smartstay.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import smartstay.exception._2703095_InvalidInputException;
import smartstay.exception._2703095_RoomNotFoundException;
import smartstay.model._2703095_AvailabilityStatus;
import smartstay.model._2703095_BedType;
import smartstay.model._2703095_Room;
import smartstay.model._2703095_RoomType;
import java.util.HashMap;
import java.util.Map;

// HashMap key = Room ID
public class _2703095_RoomManager {

    private final Map<String, _2703095_Room> rooms = new HashMap<>();

    
    public _2703095_Room addRoom(String roomId, _2703095_RoomType type, _2703095_BedType bedType)
            throws _2703095_InvalidInputException {
        if (roomId == null || roomId.trim().isEmpty()) {
            throw new _2703095_InvalidInputException("Room ID cannot be empty.");
        }
        if (type == null || bedType == null) {
            throw new _2703095_InvalidInputException("Room type and bed type are required.");
        }

        String id = roomId.trim().toUpperCase();   
        if (rooms.containsKey(id)) {
            throw new _2703095_InvalidInputException("A room with ID " + id + " already exists.");
        }

        _2703095_Room room = _2703095_RoomFactory.createRoom(type, id, bedType);   
        rooms.put(room.getRoomId(), room);
        return room;
    }

    
    public _2703095_Room findRoom(String roomId) throws _2703095_RoomNotFoundException {
        String id = (roomId == null) ? "" : roomId.trim().toUpperCase();
        _2703095_Room room = rooms.get(id);
        if (room == null) {
            throw new _2703095_RoomNotFoundException(id);
        }
        return room;
    }

    
    public void updateBedType(String roomId, _2703095_BedType newBedType)
            throws _2703095_RoomNotFoundException, _2703095_InvalidInputException {
        if (newBedType == null) {
            throw new _2703095_InvalidInputException("Bed type is required.");
        }
        _2703095_Room room = findRoom(roomId);
        room.setBedType(newBedType);
    }

    
    public void updateStatus(String roomId, _2703095_AvailabilityStatus newStatus)
            throws _2703095_RoomNotFoundException, _2703095_InvalidInputException {
        if (newStatus == null) {
            throw new _2703095_InvalidInputException("Availability status is required.");
        }
        _2703095_Room room = findRoom(roomId);
        room.setStatus(newStatus);
    }

    // ASSUMPTION: a room that is currently Reserved cannot be removed. 
    public void removeRoom(String roomId)
        throws _2703095_RoomNotFoundException, _2703095_InvalidInputException {
        _2703095_Room room = findRoom(roomId);
        if (room.getStatus() == _2703095_AvailabilityStatus.RESERVED) {
            throw new _2703095_InvalidInputException("Room " + room.getRoomId()
                    + " is reserved and cannot be removed.");
        }
        rooms.remove(room.getRoomId());
    }

    
    public List<_2703095_Room> getAllRooms() {
        List<_2703095_Room> list = new ArrayList<>(rooms.values());
        list.sort(Comparator.comparing(_2703095_Room::getRoomId));
        return list;
    }

    // Fills the system with starting rooms -- guests see something on the first run.
    public void loadSampleRooms() {
        try {
            addRoom("R101", _2703095_RoomType.STANDARD, _2703095_BedType.SINGLE);
            addRoom("R102", _2703095_RoomType.STANDARD, _2703095_BedType.DOUBLE);
            addRoom("R201", _2703095_RoomType.DELUXE, _2703095_BedType.DOUBLE);
            addRoom("R202", _2703095_RoomType.DELUXE, _2703095_BedType.QUEEN);
            addRoom("R301", _2703095_RoomType.SUITE, _2703095_BedType.QUEEN);
            addRoom("R302", _2703095_RoomType.SUITE, _2703095_BedType.KING);
            addRoom("R401", _2703095_RoomType.FAMILY_SUITE, _2703095_BedType.KING);
            addRoom("R402", _2703095_RoomType.FAMILY_SUITE, _2703095_BedType.DOUBLE);
        } catch (_2703095_InvalidInputException e) {
           
            throw new IllegalStateException("Sample room data is invalid.", e);
        }
    }
}
