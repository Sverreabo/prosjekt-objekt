package prosjekt.ical;

import java.util.Map;

import prosjekt.ical.model.ICalEvent;

import java.time.ZonedDateTime;
import java.util.LinkedHashMap;

public class CalEvent implements ICalEvent {

    private String summary = "Unnamed Event";
    private ZonedDateTime startTime;
    private ZonedDateTime endTime;

    // LinkedHashMap bevarer rekkefølge
    private Map<String, String> properties = new LinkedHashMap<>();

    public void setProperty(String key, String value) {
        if (key == null || value == null || key.isBlank()) {
            throw new IllegalArgumentException();
        }

        if (key.equals("DTSTART")) {
            this.setStartTime(value);
        } else if (key.equals("DTEND")) {
            this.setEndTime(value);
        } else if (key.equals("SUMMARY")) {
            String summary = value.replace("\\n", " ").strip();
            if (summary.length() == 0) {
                throw new IllegalArgumentException("Summary kan ikke være en tom streng");
            }
            this.summary = summary;
        }

        properties.put(key, value);
    }

    private void setStartTime(String timeString) {
        try {
            ZonedDateTime time = DateHandler.fromISO(timeString);

            if (this.endTime != null && time.isAfter(this.endTime)) {
                throw new SetTimeException("Starttidspunkt kan ikke være etter sluttidspunkt");
            }
            this.startTime = time;

        } catch (java.time.format.DateTimeParseException e) {
            throw new SetTimeException("Start-tidspunkt kunne ikke leses");
        }
        
    }

    private void setEndTime(String timeString) {
        try {
            ZonedDateTime time = DateHandler.fromISO(timeString);

            if (this.startTime != null && time.isBefore(this.startTime)) {
                throw new SetTimeException("Slutt-tidspunkt kan ikke være før starttidspunkt");
            }
            this.endTime = time;

        } catch (java.time.format.DateTimeParseException e) {
            throw new SetTimeException("Slutt-tidspunkt kunne ikke leses");
        }
    }

    @Override
    public boolean isTimeNull() {
        // startTime og endTime defineres ikke i konstruktøren, men må settes med addProperty.
        // Metoder som er avhengige av disse må sjekke dette
        return this.startTime == null || this.endTime == null;
    }

    @Override
    public ZonedDateTime getStartTime() {
        if (isTimeNull()) throw new IllegalStateException("Tidspunkt ikke satt");
        return this.startTime;
    }

    @Override
    public ZonedDateTime getEndTime() {
        if (isTimeNull()) throw new IllegalStateException("Tidspunkt ikke satt");
        return this.endTime;
    }

    public String get(String key) {
        return properties.get(key);
    }

    public Map<String, String> getProperties() {
        return new LinkedHashMap<>(this.properties);
    }

    @Override
    public String getSummary() {
        return this.summary;
    }

	@Override
	public String toString() {
        if (this.isTimeNull()) return this.summary;

		return DateHandler.toLocalString(this.startTime) + " : " + this.summary;
	}

	@Override
	public int compareTo(ICalEvent event) {
        if (this.isTimeNull()) throw new IllegalStateException("Event har ikke tidspunkt!");

		return this.startTime.compareTo(event.getStartTime());
	}
    
    
}
