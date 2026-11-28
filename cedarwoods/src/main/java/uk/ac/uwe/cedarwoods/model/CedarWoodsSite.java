package uk.ac.uwe.cedarwoods.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Facade over the model: the single entry point the GUI uses for every use
 * case. It enforces the business rules and then notifies observers.
 */
public class CedarWoodsSite implements AccommodationService {

    private final List<Area> areas = new ArrayList<>();
    private final List<Booking> bookingHistory = new ArrayList<>();
    private final List<SiteObserver> observers = new ArrayList<>();

    public void addArea(Area area) {
        if (area == null) {
            throw new IllegalArgumentException("Area is required");
        }
        areas.add(area);
    }

    @Override
    public List<Area> getAreas() {
        return Collections.unmodifiableList(areas);
    }

    public List<Booking> getBookingHistory() {
        return Collections.unmodifiableList(bookingHistory);
    }

    @Override
    public Booking checkIn(Area area, Accommodation accommodation, Guest guest, LocalDate checkInDate,
                           int numberOfNights, int numberOfGuests, boolean breakfastRequired)
            throws BookingException {
        requireBelongs(area, accommodation);
        if (accommodation.isOccupied()) {
            throw new AccommodationUnavailableException(accommodation + " is already occupied.");
        }
        if (!accommodation.isAvailable()) {
            throw new AccommodationUnavailableException(accommodation + " is "
                    + accommodation.getCleaningStatus().getDisplayName()
                    + " and cannot be checked into until it is Clean.");
        }
        if (numberOfGuests > accommodation.getCapacity()) {
            throw new CapacityExceededException(accommodation + " sleeps a maximum of "
                    + accommodation.getCapacity() + " guests (" + numberOfGuests + " entered).");
        }
        Booking booking = new Booking(guest, accommodation, checkInDate,
                numberOfNights, numberOfGuests, breakfastRequired);
        accommodation.occupy(booking);
        bookingHistory.add(booking);
        notifyObservers(area, accommodation);
        return booking;
    }

    @Override
    public Booking checkOut(Area area, Accommodation accommodation) throws BookingException {
        requireBelongs(area, accommodation);
        if (!accommodation.isOccupied()) {
            throw new BookingException(accommodation + " has no guest to check out.");
        }
        Booking finished = accommodation.vacate(); // also sets status to Dirty
        notifyObservers(area, accommodation);
        return finished;
    }

    @Override
    public void updateCleaningStatus(Area area, Accommodation accommodation, CleaningStatus newStatus)
            throws InvalidStatusChangeException {
        requireBelongs(area, accommodation);
        if (newStatus == null) {
            throw new InvalidStatusChangeException("Choose a cleaning status.");
        }
        CleaningStatus current = accommodation.getCleaningStatus();
        if (current == newStatus) {
            return; // nothing to do
        }
        if (accommodation.isOccupied()) {
            throw new InvalidStatusChangeException(accommodation
                    + " is occupied; its status can be changed after the guest checks out.");
        }
        if (!current.canChangeTo(newStatus)) {
            throw new InvalidStatusChangeException(accommodation + " is in Maintenance; set it to Dirty"
                    + " so it is cleaned before it is marked Clean.");
        }
        accommodation.setCleaningStatus(newStatus);
        notifyObservers(area, accommodation);
    }

    @Override
    public int getTotalBreakfastsRequired() {
        return areas.stream().mapToInt(Area::getBreakfastsRequired).sum();
    }

    @Override
    public int getTotalRequiringCleaning() {
        return areas.stream().mapToInt(Area::getNumberRequiringCleaning).sum();
    }

    @Override
    public void addObserver(SiteObserver observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    @Override
    public void removeObserver(SiteObserver observer) {
        observers.remove(observer);
    }

    private void notifyObservers(Area area, Accommodation accommodation) {
        for (SiteObserver observer : List.copyOf(observers)) {
            observer.accommodationChanged(area, accommodation);
        }
    }

    private void requireBelongs(Area area, Accommodation accommodation) {
        if (area == null || accommodation == null) {
            throw new IllegalArgumentException("Select an accommodation first.");
        }
        if (!areas.contains(area) || !area.getAccommodations().contains(accommodation)) {
            throw new IllegalArgumentException(accommodation + " is not part of " + area);
        }
    }
}
