package uk.ac.uwe.cedarwoods.model;

/** Thrown when the cleaning staff try a status change the rules do not allow. */
public class InvalidStatusChangeException extends BookingException {
    public InvalidStatusChangeException(String message) {
        super(message);
    }
}
