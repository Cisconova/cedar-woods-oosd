package uk.ac.uwe.cedarwoods.model;

/**
 * Cleaning status of an accommodation.
 * Allowed lifecycle: CLEAN -> DIRTY (check-out) -> CLEAN (cleaned),
 * any -> MAINTENANCE, and MAINTENANCE -> DIRTY only (it needs a deep clean
 * before it can be rented again).
 */
public enum CleaningStatus {
    CLEAN("Clean"),
    DIRTY("Dirty"),
    MAINTENANCE("Maintenance");

    private final String displayName;

    CleaningStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    /** True if the cleaning staff may move from this status to {@code next}. */
    public boolean canChangeTo(CleaningStatus next) {
        if (next == null) {
            return false;
        }
        if (this == MAINTENANCE && next == CLEAN) {
            return false; // after maintenance the unit must be cleaned first
        }
        return true;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
