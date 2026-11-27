package smartstay.model;

// Standard room: LKR 6,000/night, no breakfast, 10% tax. 

public class _2703095_StandardRoom extends _2703095_Room {

    public _2703095_StandardRoom(String roomId, _2703095_BedType bedType) {
        super(roomId, bedType);
    }

    @Override public _2703095_RoomType getRoomType() { return _2703095_RoomType.STANDARD; }
    @Override public double getDailyRate() { return 6000.00; }
    @Override public double getTaxRate() { return 0.10; }
    @Override public double getExtraGuestCharge() { return 1000.00; }
    @Override public int getCapacity() { return 2; }
    @Override public boolean isBreakfastIncluded() { return false; }
}
