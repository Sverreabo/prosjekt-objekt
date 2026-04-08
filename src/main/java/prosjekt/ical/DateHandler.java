package prosjekt.ical;

import java.time.DateTimeException;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.DateTimeParseException;

public class DateHandler {
    private static final String ISO_FORMAT_STRING = "uuuuMMdd'T'HHmmss'Z'";
    private static final DateTimeFormatter ISO_FORMATTER = new DateTimeFormatterBuilder()
                .appendPattern(ISO_FORMAT_STRING)
                .toFormatter();

    public static ZonedDateTime fromISO(String isoString) throws DateTimeParseException {
        if (isoString == null) throw new IllegalArgumentException("isoString kan ikke være null");
        
        return ZonedDateTime.parse(isoString, ISO_FORMATTER.withZone(java.time.ZoneOffset.UTC));
    }

    public static String toISO(ZonedDateTime dateTime) throws DateTimeException {
        if (dateTime == null) throw new IllegalArgumentException("dateTime kan ikke være null");
    
        return dateTime.withZoneSameInstant(ZoneOffset.UTC).format(ISO_FORMATTER);
    }

    public static String toLocalString(ZonedDateTime zonedDateTime) {
        if (zonedDateTime == null) throw new IllegalArgumentException("zonedDateTime kan ikke være null");

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEE HH:mm dd/MM");

        return zonedDateTime.withZoneSameInstant(ZoneOffset.systemDefault()).format(formatter);
    }

    public static String getDefaultOffsetString() {
        return ZonedDateTime.now().getOffset().getId();
    }
}
