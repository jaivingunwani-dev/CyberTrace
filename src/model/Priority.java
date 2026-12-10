package model;

public enum Priority {

    LOW, MEDIUM, HIGH, CRITICAL;

    // Converts text to a Priority. Returns null if it is not valid.
    public static Priority fromString(String text) {

        if (text == null) {
            return null;
        }

        for (Priority p : values()) {
            if (p.name().equalsIgnoreCase(text.trim())) {
                return p;
            }
        }

        return null;
    }
}
