package prosjekt.ical.model;

import java.time.ZonedDateTime;

public interface CalendarEventInterface extends Comparable<CalendarEventInterface> {
    String getSummary();
    boolean isTimeNull();
    ZonedDateTime getStartTime();
    ZonedDateTime getEndTime();
}
