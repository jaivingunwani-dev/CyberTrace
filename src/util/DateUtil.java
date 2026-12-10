package util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;

public class DateUtil {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd-MM-uuuu")
                    .withResolverStyle(ResolverStyle.STRICT);

    // Current date and time as text
    public static String now() {
        return LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"));
    }

    // Checks a date written as dd-MM-yyyy
    public static boolean isValidDate(String date) {

        try {
            LocalDate.parse(date.trim(), DATE_FORMAT);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    // True if the date (dd-MM-yyyy) is before today
    public static boolean isPast(String date) {
        return LocalDate.parse(date.trim(), DATE_FORMAT)
                .isBefore(LocalDate.now());
    }
}
