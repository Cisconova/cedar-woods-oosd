package uk.ac.uwe.cedarwoods.model;

/** Airstream trailer in the Lakeview area: sleeps 4, £180 per night. */
public class Airstream extends Accommodation {

    public static final int CAPACITY = 4;
    public static final double PRICE_PER_NIGHT = 180.0;

    public Airstream(int number, String description) {
        super(number, description);
    }

    @Override
    public AccommodationType getType() {
        return AccommodationType.AIRSTREAM;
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
