package uk.ac.uwe.cedarwoods.model;

/**
 * Factory Method pattern: the only place that knows which subclass matches
 * each AccommodationType. Adding a new type means adding a subclass and one
 * case here; no other code changes (Open/Closed principle).
 */
public final class AccommodationFactory {

    private AccommodationFactory() {
    }

    public static Accommodation create(AccommodationType type, int number, String description) {
        if (type == null) {
            throw new IllegalArgumentException("Accommodation type is required");
        }
        return switch (type) {
            case CABIN -> new Cabin(number, description);
            case GEODESIC_DOME -> new GeodesicDome(number, description);
            case YURT -> new Yurt(number, description);
            case AIRSTREAM -> new Airstream(number, description);
        };
    }
}
