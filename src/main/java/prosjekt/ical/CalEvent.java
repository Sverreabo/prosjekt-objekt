package prosjekt.ical;

import java.time.ZonedDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

import prosjekt.ical.model.CalEventInterface;

public class CalEvent implements CalEventInterface {

    private String summary = "Unnamed Event";
    private ZonedDateTime startTime;
    private ZonedDateTime endTime;

    // LinkedHashMap bevarer rekkefølge
    private Map<String, String> properties = new LinkedHashMap<>();

    public void setProperty(String key, String value) {
        if (key == null || value == null) throw new IllegalArgumentException("Argumenter kan ikke være null");
        if (key.isBlank()) throw new IllegalArgumentException("key kan ikke være tom");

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
            throw new SetTimeException("Starttidspunkt kunne ikke leses");
        }
        
    }

    private void setEndTime(String timeString) {
        try {
            ZonedDateTime time = DateHandler.fromISO(timeString);

            if (this.startTime != null && time.isBefore(this.startTime)) {
                throw new SetTimeException("Sluttidspunkt kan ikke være før starttidspunkt");
            }
            this.endTime = time;

        } catch (java.time.format.DateTimeParseException e) {
            throw new SetTimeException("Sluttidspunkt kunne ikke leses");
        }
    }

    @Override
    public boolean isTimeNull() {
        // startTime og endTime defineres ikke i konstruktøren, men må settes med addProperty.
        // Metoder som er avhengige av tidspunkt må sjekke om tiden er null
        return this.startTime == null || this.endTime == null;
    }

    @Override
    public ZonedDateTime getStartTime() {
        if (this.isTimeNull()) throw new IllegalStateException("Tidspunkt ikke satt");
        return this.startTime;
    }

    @Override
    public ZonedDateTime getEndTime() {
        if (this.isTimeNull()) throw new IllegalStateException("Tidspunkt ikke satt");
        return this.endTime;
    }

    public String get(String key) {
        if (key == null) throw new IllegalArgumentException("key kan ikke være null");
        if (!properties.containsKey(key)) throw new IllegalStateException("Denne property-en er ikke satt");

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
	public int compareTo(CalEventInterface event) {
        if (this.isTimeNull()) throw new IllegalStateException("Event har ikke tidspunkt!");

		return this.startTime.compareTo(event.getStartTime());
	}

    public static CalEvent ofSummary(String summary) {
        if (summary == null) throw new IllegalArgumentException("summary kan ikke være null");

        CalEvent event = new CalEvent();
        event.setProperty("SUMMARY", summary);

        return event;
    }
    
}
