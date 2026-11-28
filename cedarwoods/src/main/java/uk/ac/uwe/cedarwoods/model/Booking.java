package uk.ac.uwe.cedarwoods.model;

import java.time.LocalDate;
import java.util.Objects;

/** Links a Guest to an Accommodation for a stay, created at check-in. */
public class Booking {

    private final Guest guest;
    private final Accommodation accommodation;
    private final LocalDate checkInDate;
    private final int numberOfNights;
    private final int numberOfGuests;
    private final boolean breakfastRequired;

    public Booking(Guest guest, Accommodation accommodation, LocalDate checkInDate,
                   int numberOfNights, int numberOfGuests, boolean breakfastRequired) {
        this.guest = Objects.requireNonNull(guest, "Guest is required");
        this.accommodation = Objects.requireNonNull(accommodation, "Accommodation is required");
        if (checkInDate == null) {
            throw new IllegalArgumentException("Check-in date is required");
        }
        if (numberOfNights < 1) {
            throw new IllegalArgumentException("Number of nights must be at least 1");
        }
        if (numberOfGuests < 1) {
            throw new IllegalArgumentException("Number of guests must be at least 1");
        }
        this.checkInDate = checkInDate;
        this.numberOfNights = numberOfNights;
        this.numberOfGuests = numberOfGuests;
        this.breakfastRequired = breakfastRequired;
    }

    public LocalDate getCheckOutDate() {
        return checkInDate.plusDays(numberOfNights);
    }

    public double getTotalCost() {
        return accommodation.getPricePerNight() * numberOfNights;
    }

    public Guest getGuest() {
        return guest;
    }

    public Accommodation getAccommodation() {
        return accommodation;
    }

    public LocalDate getCheckInDate() {
        return checkInDate;
    }

    public int getNumberOfNights() {
        return numberOfNights;
    }

    public int getNumberOfGuests() {
        return numberOfGuests;
    }

    public boolean isBreakfastRequired() {
        return breakfastRequired;
    }
}
