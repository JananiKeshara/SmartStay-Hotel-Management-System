package smartstay.model;

// room categories in SmartStay. 

public enum _2703095_RoomType {
    STANDARD("Standard"),
    DELUXE("Deluxe"),
    SUITE("Suite"),
    FAMILY_SUITE("Family Suite");

    private final String displayName;

    _2703095_RoomType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
