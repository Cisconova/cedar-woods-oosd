package uk.ac.uwe.cedarwoods.model;

/** Thrown when more guests are entered than the accommodation can hold. */
public class CapacityExceededException extends BookingException {
    public CapacityExceededException(String message) {
        super(message);
    }
}
