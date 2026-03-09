package prosjekt.ical;

import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;

public class DateHandler {
    public static ZonedDateTime fromISO(String isoString) {
        if (isoString == null) throw new IllegalArgumentException();

        // Define a custom DateTimeFormatter
        DateTimeFormatter formatter = new DateTimeFormatterBuilder()
                .appendPattern("uuuuMMdd'T'HHmmss'Z'") // Custom pattern for your date string
                .toFormatter();

        return ZonedDateTime.parse(isoString, formatter.withZone(java.time.ZoneOffset.UTC));
    }

    public static String toLocalString(ZonedDateTime zonedDateTime) {
        if (zonedDateTime == null) throw new IllegalArgumentException();

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEE HH:mm dd/MM");

        return zonedDateTime.format(formatter);
    }
}
