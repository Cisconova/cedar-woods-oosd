package uk.ac.uwe.cedarwoods.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * One of the four areas of the site. Each area holds a single type of
 * accommodation and works out its own daily statistics.
 */
public class Area {

    private final String name;
    private final String description;
    private final AccommodationType accommodationType;
    private final List<Accommodation> accommodations = new ArrayList<>();

    public Area(String name, String description, AccommodationType accommodationType) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Area name is required");
        }
        if (accommodationType == null) {
            throw new IllegalArgumentException("Area accommodation type is required");
        }
        this.name = name;
        this.description = description == null ? "" : description;
        this.accommodationType = accommodationType;
    }

    public void addAccommodation(Accommodation accommodation) {
        if (accommodation.getType() != accommodationType) {
            throw new IllegalArgumentException(name + " only holds " + accommodationType + " accommodation");
        }
        if (findAccommodation(accommodation.getNumber()).isPresent()) {
            throw new IllegalArgumentException("Accommodation number " + accommodation.getNumber()
                    + " already exists in " + name);
        }
        accommodations.add(accommodation);
    }

    public List<Accommodation> getAccommodations() {
        return Collections.unmodifiableList(accommodations);
    }

    public Optional<Accommodation> findAccommodation(int number) {
        return accommodations.stream().filter(a -> a.getNumber() == number).findFirst();
    }

    /** Total breakfasts the owner must prepare each morning for this area. */
    public int getBreakfastsRequired() {
        return accommodations.stream().mapToInt(Accommodation::getBreakfastsRequired).sum();
    }

    /** Number of units marked Dirty, i.e. scheduled for cleaning. */
    public int getNumberRequiringCleaning() {
        return (int) accommodations.stream().filter(Accommodation::needsCleaning).count();
    }

    public int getNumberAvailable() {
        return (int) accommodations.stream().filter(Accommodation::isAvailable).count();
    }

    public int getNumberOccupied() {
        return (int) accommodations.stream().filter(Accommodation::isOccupied).count();
    }

    public int getNumberInMaintenance() {
        return (int) accommodations.stream()
                .filter(a -> a.getCleaningStatus() == CleaningStatus.MAINTENANCE).count();
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public AccommodationType getAccommodationType() {
        return accommodationType;
    }

    @Override
    public String toString() {
        return name;
    }
}
