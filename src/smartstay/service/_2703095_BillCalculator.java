package smartstay.service;

import smartstay.exception._2703095_InvalidInputException;
import smartstay.model._2703095_Invoice;
import smartstay.model._2703095_Reservation;
import smartstay.model._2703095_Room;

// Calculates the final bill using the 5 steps from the case study. 
public class _2703095_BillCalculator {

    private final _2703095_DiscountPolicy discountPolicy;

    // Default: the 12% discount for stays of 5 or more nights.
    public _2703095_BillCalculator() {
        this(new _2703095_LongStayDiscount());
    }

    // (Strategy pattern).
    public _2703095_BillCalculator(_2703095_DiscountPolicy discountPolicy) {
        this.discountPolicy = discountPolicy;
    }

    // invoice for a reservation. 
    public _2703095_Invoice calculate(_2703095_Reservation reservation) throws _2703095_InvalidInputException {
        if (reservation == null) {
            throw new _2703095_InvalidInputException("A reservation is required to create an invoice.");
        }
        if (reservation.isCancelled()) {
            throw new _2703095_InvalidInputException("A cancelled reservation cannot be invoiced.");
        }

        _2703095_Room room = reservation.getRoom();
        long nights = reservation.getNights();

        // base room charge = daily rate x number of nights
        double baseCharge = room.getDailyRate() * nights;

        //extra guest charge, only for guests above the room capacity
        int extraGuests = Math.max(0, reservation.getNumberOfGuests() - room.getCapacity());
        double extraGuestCharge = extraGuests * room.getExtraGuestCharge() * nights;

        // discount, applied to the base room charge only (before tax)
        double discountRate = discountPolicy.getDiscountRate(nights);
        double discountAmount = baseCharge * discountRate;

        // tax on (base + extra guest charges - discount), at the room type's rate
        double taxableAmount = baseCharge + extraGuestCharge - discountAmount;
        double taxAmount = taxableAmount * room.getTaxRate();

        // the refundable booking advance is deducted from the total
        double advance = _2703095_Reservation.BOOKING_ADVANCE;

        return new _2703095_Invoice(reservation, baseCharge, extraGuestCharge,
                discountRate, discountAmount, room.getTaxRate(), taxAmount, advance);
    }
}
