package bank.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Utility class to parse and format dates using the Java 8 Time API.
 * Demonstrates: Java Time API, formatting.
 */
public class DateUtil {

    private static final DateTimeFormatter STANDARD_FORMATTER = DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm:ss");

    private DateUtil() {
        // Prevent instantiation
    }

    /**
     * Formats a LocalDateTime into a standardized banking date string.
     * Example: "29-Jun-2026 19:30:15"
     *
     * @param dateTime LocalDateTime object
     * @return Formatted date string, or "N/A" if input is null
     */
    public static String format(LocalDateTime dateTime) {
        if (dateTime == null) {
            return "N/A";
        }
        return dateTime.format(STANDARD_FORMATTER);
    }
}
