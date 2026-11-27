package smartstay.exception;


public class _2703095_RoomNotFoundException extends Exception {

    public _2703095_RoomNotFoundException(String roomId) {
        super("No room found with ID: " + roomId);
    }
}