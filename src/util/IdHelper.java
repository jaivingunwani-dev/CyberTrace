package util;

// Small helper for IDs like C101, S105, E102
public class IdHelper {

    // Returns the number part of an ID ("C105" -> 105), or 0 if it cannot be read
    public static int numberOf(String id) {

        if (id == null || id.length() < 2) {
            return 0;
        }

        try {
            return Integer.parseInt(id.substring(1));
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
