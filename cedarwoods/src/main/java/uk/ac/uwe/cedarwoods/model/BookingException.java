package uk.ac.uwe.cedarwoods.model;

/** Base class for business-rule failures the owner should see as an error message. */
public class BookingException extends Exception {
    public BookingException(String message) {
        super(message);
    }
}
