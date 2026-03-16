package prosjekt.ical;

import java.util.Map;

import prosjekt.ical.model.CalendarEventInterface;

import java.time.ZonedDateTime;
import java.util.HashMap;

public class CalEvent implements CalendarEventInterface {

    private String summary = "Unnamed Event";
    private ZonedDateTime startTime;
    private ZonedDateTime endTime;

    private Map<String, String> properties = new HashMap<>();

    public void addProperty(String key, String value) {
        if (key == null || value == null) {
            throw new IllegalArgumentException();
        }

        if (key.equals("DTSTART")) {
            this.startTime = DateHandler.fromISO(value);
        } else if (key.equals("DTEND")) {
            this.endTime = DateHandler.fromISO(value);
        } else if (key.equals("SUMMARY")) {
            this.summary = value.replace("\\n", " ");
        }

        properties.put(key, value);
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
        return new HashMap<>(this.properties);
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
	public int compareTo(CalendarEventInterface event) {
        if (this.isTimeNull()) throw new IllegalStateException("Event har ikke tidspunkt!");

		return this.startTime.compareTo(event.getStartTime());
	}
    
    
}
