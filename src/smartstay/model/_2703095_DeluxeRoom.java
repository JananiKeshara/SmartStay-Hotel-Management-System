package smartstay.model;

// Deluxe room: LKR 9,000/night, breakfast included, 12% tax. 

public class _2703095_DeluxeRoom extends _2703095_Room {

    public _2703095_DeluxeRoom(String roomId, _2703095_BedType bedType) {
        super(roomId, bedType);
    }

    @Override public _2703095_RoomType getRoomType() { return _2703095_RoomType.DELUXE; }
    @Override public double getDailyRate() { return 9000.00; }
    @Override public double getTaxRate() { return 0.12; }
    @Override public double getExtraGuestCharge() { return 1500.00; }
    @Override public int getCapacity() { return 2; }
    @Override public boolean isBreakfastIncluded() { return true; }
}
