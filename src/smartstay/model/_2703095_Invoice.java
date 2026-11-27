package smartstay.model;

// printable invoice. 
public class _2703095_Invoice {

    private final _2703095_Reservation reservation;
    private final double baseCharge;        // daily rate x nights
    private final double extraGuestCharge;  // extra guests x charge x nights
    private final double discountPercent;   // example: 0.12 for 12%
    private final double discountAmount;
    private final double taxRate;           // example: 0.10 for 10%
    private final double taxAmount;
    private final double advanceDeducted;

    public _2703095_Invoice(_2703095_Reservation reservation, double baseCharge, double extraGuestCharge,
                   double discountPercent, double discountAmount,
                   double taxRate, double taxAmount, double advanceDeducted) {
        this.reservation = reservation;
        this.baseCharge = baseCharge;
        this.extraGuestCharge = extraGuestCharge;
        this.discountPercent = discountPercent;
        this.discountAmount = discountAmount;
        this.taxRate = taxRate;
        this.taxAmount = taxAmount;
        this.advanceDeducted = advanceDeducted;
    }

    public _2703095_Reservation getReservation() { return reservation; }
    public double getBaseCharge() { return baseCharge; }
    public double getExtraGuestCharge() { return extraGuestCharge; }
    public double getDiscountAmount() { return discountAmount; }
    public double getTaxAmount() { return taxAmount; }
    public double getAdvanceDeducted() { return advanceDeducted; }

    // Amount tax is charged on: base + extra guest charges - discount. 
    public double getTaxableAmount() {
        return baseCharge + extraGuestCharge - discountAmount;
    }

    // Total after tax, before the advance is deducted. 
    public double getTotalBeforeAdvance() {
        return getTaxableAmount() + taxAmount;
    }

    // The final amount the guest has to pay. 
    public double getFinalPayable() {
        return getTotalBeforeAdvance() - advanceDeducted;
    }

    private String line(String label, double amount) {
        return String.format("%-32s LKR %,13.2f%n", label, amount);
    }

    @Override
    public String toString() {
        _2703095_Room room = reservation.getRoom();
        _2703095_Guest guest = reservation.getGuest();
        StringBuilder sb = new StringBuilder();

        sb.append("============================================================\n");
        sb.append("                   SMARTSTAY HOTEL INVOICE\n");
        sb.append("============================================================\n");
        sb.append(String.format("Booking ID   : %s%n", reservation.getBookingId()));

        sb.append("\n--- Guest Details ---\n");
        sb.append(String.format("Name         : %s%n", guest.getFullName()));
        sb.append(String.format("NIC/Passport : %s%n", guest.getIdNumber()));
        sb.append(String.format("Contact      : %s%n", guest.getContactNumber()));
        sb.append(String.format("Email        : %s%n", guest.getEmail()));

        sb.append("\n--- Room Details ---\n");
        sb.append(String.format("Room ID      : %s%n", room.getRoomId()));
        sb.append(String.format("Room Type    : %s%n", room.getRoomType()));
        sb.append(String.format("Bed Type     : %s%n", room.getBedType()));
        sb.append(String.format("Daily Rate   : LKR %,.2f%n", room.getDailyRate()));
        sb.append(String.format("Breakfast    : %s%n",
                room.isBreakfastIncluded() ? "Included" : "Not included"));

        sb.append("\n--- Stay Details ---\n");
        sb.append(String.format("Check-in     : %s%n", reservation.getCheckInDate()));
        sb.append(String.format("Check-out    : %s%n", reservation.getCheckOutDate()));
        sb.append(String.format("Nights       : %d%n", reservation.getNights()));
        sb.append(String.format("Guests       : %d (room capacity %d)%n",
                reservation.getNumberOfGuests(), room.getCapacity()));

        sb.append("\n--- Charges ---\n");
        sb.append(line("Base room charge", baseCharge));
        sb.append(line("Extra guest charges", extraGuestCharge));
        sb.append(line(String.format("Discount (%.0f%% of base)", discountPercent * 100),
                -discountAmount));
        sb.append(line("Taxable amount", getTaxableAmount()));
        sb.append(line(String.format("Tax (%.0f%%)", taxRate * 100), taxAmount));
        sb.append(line("Total", getTotalBeforeAdvance()));
        sb.append(line("Booking advance deducted", -advanceDeducted));
        sb.append("------------------------------------------------------------\n");
        sb.append(line("FINAL PAYABLE", getFinalPayable()));
        sb.append("============================================================\n");

        return sb.toString();
    }
}
