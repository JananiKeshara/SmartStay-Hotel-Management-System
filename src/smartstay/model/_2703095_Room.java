package smartstay.model;

 
public abstract class _2703095_Room {

    private final String roomId;          // unique
    private _2703095_BedType bedType;
    private _2703095_AvailabilityStatus status;

    protected _2703095_Room(String roomId, _2703095_BedType bedType) {
        if (roomId == null || roomId.trim().isEmpty()) {
            throw new IllegalArgumentException("Room ID cannot be empty.");
        }
        this.roomId = roomId.trim().toUpperCase();
        this.bedType = bedType;
        this.status = _2703095_AvailabilityStatus.AVAILABLE; // new rooms start available
    }

    
    public abstract _2703095_RoomType getRoomType();
    public abstract double getDailyRate();
    public abstract double getTaxRate();            // example: 0.10 = 10%
    public abstract double getExtraGuestCharge();   // per extra guest, per night
    public abstract int getCapacity();              
    public abstract boolean isBreakfastIncluded();

    
    public String getRoomId() { return roomId; }
    public _2703095_BedType getBedType() { return bedType; }
    public _2703095_AvailabilityStatus getStatus() { return status; }

    public void setBedType(_2703095_BedType bedType) { this.bedType = bedType; }
    public void setStatus(_2703095_AvailabilityStatus status) { this.status = status; }

    @Override
    public String toString() {
        return String.format("%-6s | %-12s | %-6s | LKR %,9.2f | %s",
                roomId, getRoomType(), bedType, getDailyRate(), status);
    }
}
