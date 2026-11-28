package uk.ac.uwe.cedarwoods.model;

/** Traditional log cabin in the Hilltop area: sleeps 4, £160 per night. */
public class Cabin extends Accommodation {

    public static final int CAPACITY = 4;
    public static final double PRICE_PER_NIGHT = 160.0;

    public Cabin(int number, String description) {
        super(number, description);
    }

    @Override
    public AccommodationType getType() {
        return AccommodationType.CABIN;
    }

    @Override
    public int getCapacity() {
        return CAPACITY;
    }

    @Override
    public double getPricePerNight() {
        return PRICE_PER_NIGHT;
    }
}
