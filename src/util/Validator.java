package util;

import exception.InvalidInputException;

public class Validator {

    public static void requireNonEmpty(String value, String fieldName)
            throws InvalidInputException {

        if (value == null || value.trim().isEmpty()) {
            throw new InvalidInputException(fieldName + " cannot be empty.");
        }
    }

    public static boolean isValidPhone(String phone) {
        return phone != null && phone.matches("[0-9]{10}");
    }

    public static boolean isValidEmail(String email) {
        return email != null
                && email.matches("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}");
    }

    // A contact can be a 10 digit phone number or an email
    public static void requireValidContact(String contact)
            throws InvalidInputException {

        if (!isValidPhone(contact) && !isValidEmail(contact)) {
            throw new InvalidInputException(
                    "Contact must be a 10 digit phone number or a valid email.");
        }
    }

    // Same rule that is used during registration
    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= 8;
    }
}
