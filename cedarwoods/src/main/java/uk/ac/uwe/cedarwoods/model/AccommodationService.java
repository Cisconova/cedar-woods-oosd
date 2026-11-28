package uk.ac.uwe.cedarwoods.model;

import java.time.LocalDate;
import java.util.List;

/**
 * The operations the GUI needs (one per use case). The GUI depends on this
 * interface, not on the concrete class (Dependency Inversion principle).
 */
public interface AccommodationService {

    List<Area> getAreas();

    Booking checkIn(Area area, Accommodation accommodation, Guest guest, LocalDate checkInDate,
                    int numberOfNights, int numberOfGuests, boolean breakfastRequired)
            throws BookingException;

    Booking checkOut(Area area, Accommodation accommodation) throws BookingException;

    void updateCleaningStatus(Area area, Accommodation accommodation, CleaningStatus newStatus)
            throws InvalidStatusChangeException;

    int getTotalBreakfastsRequired();

    int getTotalRequiringCleaning();

    void addObserver(SiteObserver observer);

    void removeObserver(SiteObserver observer);
}
