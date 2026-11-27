package smartstay.model;

//  Suite room: LKR 14,000/night, breakfast included, 15% tax. 

public class _2703095_SuiteRoom extends _2703095_Room {

    public _2703095_SuiteRoom(String roomId, _2703095_BedType bedType) {
        super(roomId, bedType);
    }

    @Override public _2703095_RoomType getRoomType() { return _2703095_RoomType.SUITE; }
    @Override public double getDailyRate() { return 14000.00; }
    @Override public double getTaxRate() { return 0.15; }
    @Override public double getExtraGuestCharge() { return 2000.00; }
    @Override public int getCapacity() { return 3; }
    @Override public boolean isBreakfastIncluded() { return true; }
}
