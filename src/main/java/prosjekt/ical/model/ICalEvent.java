package prosjekt.ical.model;

import java.time.ZonedDateTime;

public interface ICalEvent extends Comparable<ICalEvent> {
    String getSummary();
    boolean isTimeNull();
    ZonedDateTime getStartTime();
    ZonedDateTime getEndTime();
}
