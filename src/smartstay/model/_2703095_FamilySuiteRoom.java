package smartstay.model;

// Family Suite room: LKR 18,000/night, breakfast included, 15% tax. 

public class _2703095_FamilySuiteRoom extends _2703095_Room {

    public _2703095_FamilySuiteRoom(String roomId, _2703095_BedType bedType) {
        super(roomId, bedType);
    }

    @Override public _2703095_RoomType getRoomType() { return _2703095_RoomType.FAMILY_SUITE; }
    @Override public double getDailyRate() { return 18000.00; }
    @Override public double getTaxRate() { return 0.15; }
    @Override public double getExtraGuestCharge() { return 2500.00; }
    @Override public int getCapacity() { return 4; }
    @Override public boolean isBreakfastIncluded() { return true; }
}
