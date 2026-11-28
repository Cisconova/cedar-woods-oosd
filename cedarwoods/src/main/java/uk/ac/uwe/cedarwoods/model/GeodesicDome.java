package uk.ac.uwe.cedarwoods.model;

/** Geodesic dome in the Woodland area: sleeps 2, £120 per night. */
public class GeodesicDome extends Accommodation {

    public static final int CAPACITY = 2;
    public static final double PRICE_PER_NIGHT = 120.0;

    public GeodesicDome(int number, String description) {
        super(number, description);
    }

    @Override
    public AccommodationType getType() {
        return AccommodationType.GEODESIC_DOME;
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
