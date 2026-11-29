import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Helper for the date-time format used by every data file: {@code dd-MM-yyyy_HH:mm:ss}.
 */
public final class TimeUtil {

    /** Formatter for the {@code dd-MM-yyyy_HH:mm:ss} pattern. */
    public static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd-MM-yyyy_HH:mm:ss");

    private TimeUtil() {
    }

    /**
     * Returns the current date-time as a formatted string.
     *
     * @return the current time, e.g. {@code 13-05-2025_21:26:08}
     */
    public static String now() {
        return format(LocalDateTime.now());
    }

    /**
     * Formats a date-time using the project pattern.
     *
     * @param time the date-time to format
     * @return the formatted string
     */
    public static String format(LocalDateTime time) {
        return time.format(FORMAT);
    }

    /**
     * Parses a string in the project pattern.
     *
     * @param text the text to parse
     * @return the parsed date-time, or {@code null} if the text is not in the expected format
     */
    public static LocalDateTime parse(String text) {
        try {
            return LocalDateTime.parse(text, FORMAT);
        } catch (DateTimeParseException | NullPointerException e) {
            return null;
        }
    }

    /**
     * Picks a random moment between a start time and now.
     *
     * @param from the earliest possible moment
     * @return a random time that is not before {@code from} and not after now
     */
    public static LocalDateTime randomSince(LocalDateTime from) {
        LocalDateTime now = LocalDateTime.now();
        long seconds = Duration.between(from, now).getSeconds();
        return seconds <= 0 ? now : from.plusSeconds(ThreadLocalRandom.current().nextLong(seconds));
    }
}
