package prosjekt.ical;

import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;

public class DateHandler {
    private static String ISO_FORMAT = "uuuuMMdd'T'HHmmss'Z'";

    public static ZonedDateTime fromISO(String isoString) {
        if (isoString == null) throw new IllegalArgumentException();

        DateTimeFormatter formatter = new DateTimeFormatterBuilder()
                .appendPattern(ISO_FORMAT)
                .toFormatter();

        return ZonedDateTime.parse(isoString, formatter.withZone(java.time.ZoneOffset.UTC));
    }

    public static String toISO(ZonedDateTime dateTime) {
        if (dateTime == null) throw new IllegalArgumentException();
    
        DateTimeFormatter formatter = new DateTimeFormatterBuilder()
                .appendPattern(ISO_FORMAT)
                .toFormatter();
    
        return dateTime.withZoneSameInstant(ZoneOffset.UTC).format(formatter);
    }

    public static String toLocalString(ZonedDateTime zonedDateTime) {
        if (zonedDateTime == null) throw new IllegalArgumentException();

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEE HH:mm dd/MM");

        return zonedDateTime.withZoneSameInstant(ZoneOffset.systemDefault()).format(formatter);
    }

    public static String getDefaultOffsetString() {
        return ZonedDateTime.now().getOffset().getId();
    }
}
