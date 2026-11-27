package smartstay.service;

// Gives a 12% discount on the base room charge for stays of 5 or more nights. 
public class _2703095_LongStayDiscount implements _2703095_DiscountPolicy {

    private static final long MIN_NIGHTS = 5;
    private static final double DISCOUNT_RATE = 0.12;

    @Override
    public double getDiscountRate(long nights) {
        if (nights >= MIN_NIGHTS) {
            return DISCOUNT_RATE;
        }
        return 0.0;   // shorter stays get no discount
    }
}