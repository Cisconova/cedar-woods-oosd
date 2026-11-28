package uk.ac.uwe.cedarwoods.model;

/** Thrown when check-in is attempted on an occupied, Dirty or Maintenance unit. */
public class AccommodationUnavailableException extends BookingException {
    public AccommodationUnavailableException(String message) {
        super(message);
    }
}
