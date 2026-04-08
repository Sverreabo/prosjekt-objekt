package prosjekt.ical.model;

import java.time.ZonedDateTime;

public interface CalEventInterface extends Comparable<CalEventInterface> {
    String getSummary();
    boolean isTimeNull();
    ZonedDateTime getStartTime();
    ZonedDateTime getEndTime();
}
