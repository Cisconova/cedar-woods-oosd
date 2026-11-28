package uk.ac.uwe.cedarwoods.model;

/** The four kinds of accommodation offered at Cedar Woods (Table 1). */
public enum AccommodationType {
    CABIN("Cabin"),
    GEODESIC_DOME("Geodesic Dome"),
    YURT("Yurt"),
    AIRSTREAM("Airstream");

    private final String displayName;

    AccommodationType(String displayName) {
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
