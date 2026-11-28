package uk.ac.uwe.cedarwoods.model;

import java.util.Objects;

/**
 * A single rentable unit. Subclasses fix the type, capacity and nightly price,
 * so the rest of the system works with any Accommodation polymorphically.
 */
public abstract class Accommodation {

    private final int number;
    private final String description;
    private CleaningStatus cleaningStatus = CleaningStatus.CLEAN;
    private Booking currentBooking;

    protected Accommodation(int number, String description) {
        if (number < 1) {
            throw new IllegalArgumentException("Accommodation number must be 1 or more");
        }
        this.number = number;
        this.description = description == null ? "" : description;
    }

    public abstract AccommodationType getType();

    public abstract int getCapacity();

    public abstract double getPricePerNight();

    public int getNumber() {
        return number;
    }

    public String getDescription() {
        return description;
    }

    public CleaningStatus getCleaningStatus() {
        return cleaningStatus;
    }

    public Booking getCurrentBooking() {
        return currentBooking;
    }

    public boolean isOccupied() {
        return currentBooking != null;
    }

    /** Available only when unoccupied and Clean (not Dirty or Maintenance). */
    public boolean isAvailable() {
        return !isOccupied() && cleaningStatus == CleaningStatus.CLEAN;
    }

    public String getOccupancyText() {
        return isOccupied() ? "Occupied" : "Unoccupied";
    }

    public String getAvailabilityText() {
        return isAvailable() ? "Available" : "Unavailable";
    }

    public int getNumberOfGuests() {
        return isOccupied() ? currentBooking.getNumberOfGuests() : 0;
    }

    public boolean isBreakfastRequired() {
        return isOccupied() && currentBooking.isBreakfastRequired();
    }

    /** Breakfasts needed each morning for this unit (one per guest when requested). */
    public int getBreakfastsRequired() {
        return isBreakfastRequired() ? getNumberOfGuests() : 0;
    }

    public boolean needsCleaning() {
        return cleaningStatus == CleaningStatus.DIRTY;
    }

    // --- state changes, called by CedarWoodsSite (package-private on purpose) ---

    void occupy(Booking booking) {
        this.currentBooking = Objects.requireNonNull(booking);
    }

    Booking vacate() {
        Booking finished = currentBooking;
        currentBooking = null;
        cleaningStatus = CleaningStatus.DIRTY; // spec: set to Dirty automatically on check-out
        return finished;
    }

    void setCleaningStatus(CleaningStatus status) {
        this.cleaningStatus = Objects.requireNonNull(status);
    }

    @Override
    public String toString() {
        return getType().getDisplayName() + " " + number;
    }
}
