package uk.ac.uwe.cedarwoods.model;

import java.util.regex.Pattern;

/** The primary guest who booked the accommodation (Table 3). */
public class Guest {

    /** Digits with optional spaces and a leading +; 10 to 15 digits in total. */
    private static final Pattern PHONE = Pattern.compile("\\+?[0-9 ]+");

    private final String firstName;
    private final String lastName;
    private final String telephone;

    public Guest(String firstName, String lastName, String telephone) {
        this.firstName = requireName(firstName, "First name");
        this.lastName = requireName(lastName, "Last name");
        this.telephone = requirePhone(telephone);
    }

    private static String requireName(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " is required");
        }
        String trimmed = value.trim();
        if (!trimmed.matches("[\\p{L}' -]+")) {
            throw new IllegalArgumentException(field + " can only contain letters, spaces, hyphens and apostrophes");
        }
        return trimmed;
    }

    private static String requirePhone(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Telephone number is required");
        }
        String trimmed = value.trim();
        int digits = trimmed.replaceAll("[^0-9]", "").length();
        if (!PHONE.matcher(trimmed).matches() || digits < 10 || digits > 15) {
            throw new IllegalArgumentException("Telephone number must have 10 to 15 digits");
        }
        return trimmed;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    public String getTelephone() {
        return telephone;
    }

    @Override
    public String toString() {
        return getFullName();
    }
}
