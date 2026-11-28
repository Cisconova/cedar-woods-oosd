package uk.ac.uwe.cedarwoods.model;

/** Yurt in the Meadow area: sleeps 2, £110 per night. */
public class Yurt extends Accommodation {

    public static final int CAPACITY = 2;
    public static final double PRICE_PER_NIGHT = 110.0;

    public Yurt(int number, String description) {
        super(number, description);
    }

    @Override
    public AccommodationType getType() {
        return AccommodationType.YURT;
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
