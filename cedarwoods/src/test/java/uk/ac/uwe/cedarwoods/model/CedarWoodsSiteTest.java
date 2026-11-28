package uk.ac.uwe.cedarwoods.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for every use case (TC numbers match the test case table in the
 * portfolio) plus edge cases.
 */
class CedarWoodsSiteTest {

    private static final LocalDate DATE = LocalDate.of(2027, 3, 1);

    private CedarWoodsSite site;
    private Area hilltop;
    private Area woodland;
    private Accommodation cabin2;
    private Accommodation dome3;
    private Guest tim;

    @BeforeEach
    void setUp() {
        site = SiteFactory.createCedarWoods();
        hilltop = site.getAreas().get(0);
        woodland = site.getAreas().get(1);
        cabin2 = hilltop.findAccommodation(2).orElseThrow();
        dome3 = woodland.findAccommodation(3).orElseThrow();
        tim = new Guest("Tim", "Smith", "07891237123");
    }

    // ---------------------------------------------------------------- UC1 View accommodation by area

    @Test
    @DisplayName("TC01 Site is built with four areas and 20 accommodations, all Clean and Available")
    void siteStartsWithFourAreas() {
        assertEquals(List.of("Hilltop", "Woodland", "Meadow", "Lakeview"),
                site.getAreas().stream().map(Area::getName).toList());
        assertEquals(3, hilltop.getAccommodations().size());
        assertEquals(7, woodland.getAccommodations().size());
        assertEquals(5, site.getAreas().get(2).getAccommodations().size());
        assertEquals(5, site.getAreas().get(3).getAccommodations().size());
        for (Area area : site.getAreas()) {
            for (Accommodation a : area.getAccommodations()) {
                assertEquals(area.getAccommodationType(), a.getType());
                assertTrue(a.isAvailable());
                assertEquals("Unoccupied", a.getOccupancyText());
                assertEquals(CleaningStatus.CLEAN, a.getCleaningStatus());
            }
        }
    }

    @Test
    @DisplayName("TC02 Each accommodation type has the capacity and price from Table 1")
    void typesMatchTable1() {
        assertEquals(4, cabin2.getCapacity());
        assertEquals(160.0, cabin2.getPricePerNight());
        assertEquals(2, dome3.getCapacity());
        assertEquals(120.0, dome3.getPricePerNight());
        Accommodation yurt = site.getAreas().get(2).getAccommodations().get(0);
        assertEquals(2, yurt.getCapacity());
        assertEquals(110.0, yurt.getPricePerNight());
        Accommodation airstream = site.getAreas().get(3).getAccommodations().get(0);
        assertEquals(4, airstream.getCapacity());
        assertEquals(180.0, airstream.getPricePerNight());
    }

    // ---------------------------------------------------------------- UC2 Check in guest

    @Test
    @DisplayName("TC03 Check-in success creates a booking and makes the unit Occupied / Unavailable")
    void checkInSuccess() throws BookingException {
        Booking booking = site.checkIn(hilltop, cabin2, tim, DATE, 2, 2, true);

        assertSame(booking, cabin2.getCurrentBooking());
        assertSame(tim, booking.getGuest());
        assertTrue(cabin2.isOccupied());
        assertFalse(cabin2.isAvailable());
        assertEquals("Occupied", cabin2.getOccupancyText());
        assertEquals("Unavailable", cabin2.getAvailabilityText());
        assertEquals(2, cabin2.getNumberOfGuests());
        assertTrue(cabin2.isBreakfastRequired());
        assertEquals(DATE.plusDays(2), booking.getCheckOutDate());
        assertEquals(320.0, booking.getTotalCost());
        assertEquals(1, site.getBookingHistory().size());
    }

    @Test
    @DisplayName("TC04 Check-in refused when guests exceed capacity")
    void checkInOverCapacity() {
        assertThrows(CapacityExceededException.class,
                () -> site.checkIn(woodland, dome3, tim, DATE, 1, 3, false));
        assertFalse(dome3.isOccupied());
    }

    @Test
    @DisplayName("TC05 Check-in allowed at exactly maximum capacity (boundary)")
    void checkInAtCapacity() throws BookingException {
        site.checkIn(hilltop, cabin2, tim, DATE, 1, 4, false);
        assertEquals(4, cabin2.getNumberOfGuests());
    }

    @Test
    @DisplayName("TC06 Check-in refused when the unit is Dirty")
    void checkInWhenDirty() throws BookingException {
        site.updateCleaningStatus(hilltop, cabin2, CleaningStatus.DIRTY);
        assertThrows(AccommodationUnavailableException.class,
                () -> site.checkIn(hilltop, cabin2, tim, DATE, 1, 2, false));
        assertFalse(cabin2.isOccupied());
    }

    @Test
    @DisplayName("TC07 Check-in refused when the unit is in Maintenance")
    void checkInWhenMaintenance() throws BookingException {
        site.updateCleaningStatus(hilltop, cabin2, CleaningStatus.MAINTENANCE);
        assertThrows(AccommodationUnavailableException.class,
                () -> site.checkIn(hilltop, cabin2, tim, DATE, 1, 2, false));
    }

    @Test
    @DisplayName("TC08 Check-in refused when the unit is already occupied")
    void checkInWhenOccupied() throws BookingException {
        site.checkIn(hilltop, cabin2, tim, DATE, 1, 2, false);
        Guest other = new Guest("Ada", "Lovelace", "07700900123");
        assertThrows(AccommodationUnavailableException.class,
                () -> site.checkIn(hilltop, cabin2, other, DATE, 1, 2, false));
        assertSame(tim, cabin2.getCurrentBooking().getGuest());
    }

    @Test
    @DisplayName("TC09 Guest details are validated: blank names and bad phone numbers are rejected")
    void guestValidation() {
        assertThrows(IllegalArgumentException.class, () -> new Guest("", "Smith", "07891237123"));
        assertThrows(IllegalArgumentException.class, () -> new Guest("Tim", "  ", "07891237123"));
        assertThrows(IllegalArgumentException.class, () -> new Guest("Tim3", "Smith", "07891237123"));
        assertThrows(IllegalArgumentException.class, () -> new Guest("Tim", "Smith", "12345"));
        assertThrows(IllegalArgumentException.class, () -> new Guest("Tim", "Smith", "07891abc123"));
        assertEquals("O'Neil-Brown", new Guest("Mary", "O'Neil-Brown", "+44 7891 237123").getLastName());
    }

    @Test
    @DisplayName("TC10 Zero guests, zero nights or no date are rejected")
    void bookingValidation() {
        assertThrows(IllegalArgumentException.class,
                () -> site.checkIn(hilltop, cabin2, tim, DATE, 1, 0, false));
        assertThrows(IllegalArgumentException.class,
                () -> site.checkIn(hilltop, cabin2, tim, DATE, 0, 2, false));
        assertThrows(IllegalArgumentException.class,
                () -> site.checkIn(hilltop, cabin2, tim, null, 1, 2, false));
        assertFalse(cabin2.isOccupied());
    }

    @Test
    @DisplayName("TC11 Accommodation from a different area is rejected")
    void wrongAreaRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> site.checkIn(woodland, cabin2, tim, DATE, 1, 2, false));
    }

    // ---------------------------------------------------------------- UC3 Check out guest

    @Test
    @DisplayName("TC12 Check-out frees the unit and sets it to Dirty automatically")
    void checkOutSuccess() throws BookingException {
        Booking booking = site.checkIn(hilltop, cabin2, tim, DATE, 2, 2, true);
        Booking finished = site.checkOut(hilltop, cabin2);

        assertSame(booking, finished);
        assertFalse(cabin2.isOccupied());
        assertNull(cabin2.getCurrentBooking());
        assertEquals(CleaningStatus.DIRTY, cabin2.getCleaningStatus());
        assertFalse(cabin2.isAvailable());
        assertEquals(0, cabin2.getNumberOfGuests());
        assertFalse(cabin2.isBreakfastRequired());
    }

    @Test
    @DisplayName("TC13 Check-out of an empty unit is refused")
    void checkOutWhenEmpty() {
        assertThrows(BookingException.class, () -> site.checkOut(hilltop, cabin2));
        assertEquals(CleaningStatus.CLEAN, cabin2.getCleaningStatus());
    }

    // ---------------------------------------------------------------- UC4 Update cleaning status

    @Test
    @DisplayName("TC14 Dirty -> Clean makes the unit Available again")
    void cleanAfterCheckOut() throws BookingException {
        site.checkIn(hilltop, cabin2, tim, DATE, 1, 2, false);
        site.checkOut(hilltop, cabin2);
        site.updateCleaningStatus(hilltop, cabin2, CleaningStatus.CLEAN);
        assertTrue(cabin2.isAvailable());
    }

    @Test
    @DisplayName("TC15 Maintenance -> Clean is refused; Maintenance -> Dirty -> Clean is allowed")
    void maintenanceLifecycle() throws BookingException {
        site.updateCleaningStatus(hilltop, cabin2, CleaningStatus.MAINTENANCE);
        assertThrows(InvalidStatusChangeException.class,
                () -> site.updateCleaningStatus(hilltop, cabin2, CleaningStatus.CLEAN));
        assertEquals(CleaningStatus.MAINTENANCE, cabin2.getCleaningStatus());

        site.updateCleaningStatus(hilltop, cabin2, CleaningStatus.DIRTY);
        site.updateCleaningStatus(hilltop, cabin2, CleaningStatus.CLEAN);
        assertTrue(cabin2.isAvailable());
    }

    @Test
    @DisplayName("TC16 Status of an occupied unit cannot be changed")
    void statusLockedWhileOccupied() throws BookingException {
        site.checkIn(hilltop, cabin2, tim, DATE, 1, 2, false);
        assertThrows(InvalidStatusChangeException.class,
                () -> site.updateCleaningStatus(hilltop, cabin2, CleaningStatus.DIRTY));
        assertEquals(CleaningStatus.CLEAN, cabin2.getCleaningStatus());
    }

    @Test
    @DisplayName("TC17 A null status is rejected")
    void nullStatusRejected() {
        assertThrows(InvalidStatusChangeException.class,
                () -> site.updateCleaningStatus(hilltop, cabin2, null));
    }

    // ---------------------------------------------------------------- UC5 View area statistics

    @Test
    @DisplayName("TC18 Breakfasts = one per guest in units that asked for breakfast")
    void breakfastStatistics() throws BookingException {
        site.checkIn(hilltop, cabin2, tim, DATE, 1, 3, true);
        site.checkIn(hilltop, hilltop.findAccommodation(1).orElseThrow(),
                new Guest("Ada", "Lovelace", "07700900123"), DATE, 1, 4, false);
        site.checkIn(woodland, dome3, new Guest("Alan", "Turing", "07700900456"), DATE, 1, 2, true);

        assertEquals(3, hilltop.getBreakfastsRequired());
        assertEquals(2, woodland.getBreakfastsRequired());
        assertEquals(5, site.getTotalBreakfastsRequired());
    }

    @Test
    @DisplayName("TC19 Number requiring cleaning counts Dirty units only, per area")
    void cleaningStatistics() throws BookingException {
        site.checkIn(hilltop, cabin2, tim, DATE, 1, 2, true);
        site.checkOut(hilltop, cabin2);
        site.updateCleaningStatus(woodland, dome3, CleaningStatus.MAINTENANCE);

        assertEquals(1, hilltop.getNumberRequiringCleaning());
        assertEquals(0, woodland.getNumberRequiringCleaning());
        assertEquals(1, woodland.getNumberInMaintenance());
        assertEquals(1, site.getTotalRequiringCleaning());
        assertEquals(0, hilltop.getBreakfastsRequired()); // guest left, no breakfast needed
    }

    @Test
    @DisplayName("TC20 Observers are notified after check-in, check-out and status change only")
    void observersNotified() throws BookingException {
        List<Accommodation> changes = new ArrayList<>();
        site.addObserver((area, accommodation) -> changes.add(accommodation));

        site.checkIn(hilltop, cabin2, tim, DATE, 1, 2, false);
        site.checkOut(hilltop, cabin2);
        site.updateCleaningStatus(hilltop, cabin2, CleaningStatus.CLEAN);
        assertThrows(CapacityExceededException.class,
                () -> site.checkIn(woodland, dome3, tim, DATE, 1, 5, false));

        assertEquals(List.of(cabin2, cabin2, cabin2), changes); // the failed check-in did not notify
    }

    // ---------------------------------------------------------------- model integrity

    @Test
    @DisplayName("TC21 An area refuses the wrong type or a duplicate number")
    void areaIntegrity() {
        Area area = new Area("Test", "", AccommodationType.YURT);
        area.addAccommodation(AccommodationFactory.create(AccommodationType.YURT, 1, ""));
        assertThrows(IllegalArgumentException.class,
                () -> area.addAccommodation(AccommodationFactory.create(AccommodationType.CABIN, 2, "")));
        assertThrows(IllegalArgumentException.class,
                () -> area.addAccommodation(AccommodationFactory.create(AccommodationType.YURT, 1, "")));
        assertThrows(UnsupportedOperationException.class,
                () -> area.getAccommodations().clear());
    }
}
