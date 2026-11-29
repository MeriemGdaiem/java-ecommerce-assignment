import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.concurrent.ThreadLocalRandom;

public final class TimeUtil {
    public static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd-MM-yyyy_HH:mm:ss");

    private TimeUtil() {
    }
    public static String now() {
        return format(LocalDateTime.now());
    }
    public static String format(LocalDateTime time) {
        return time.format(FORMAT);
    }
    public static LocalDateTime parse(String text) {
        try {
            return LocalDateTime.parse(text, FORMAT);
        } catch (DateTimeParseException | NullPointerException e) {
            return null;
        }
    }
    public static LocalDateTime randomSince(LocalDateTime from) {
        LocalDateTime now = LocalDateTime.now();
        long seconds = Duration.between(from, now).getSeconds();
        return seconds <= 0 ? now : from.plusSeconds(ThreadLocalRandom.current().nextLong(seconds));
    }
}
