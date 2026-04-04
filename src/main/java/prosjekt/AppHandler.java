package prosjekt;

import java.io.FileNotFoundException;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;

import prosjekt.ical.CalEvent;
import prosjekt.ical.CalendarImpl;
import prosjekt.ical.DateHandler;
import prosjekt.ical.SetTimeException;
import prosjekt.ical.filehandling.FileHandler;
import prosjekt.ical.filehandling.FileParsingException;
import prosjekt.ical.filehandling.FileWritingException;

public class AppHandler implements Iterable<CalEvent> {
    // AppHandler håndterer logikken og delegerer
    
    private static final String DEFAULT_FILENAME = "example.ics";
    
    private CalendarImpl calendar;
    private FileHandler fileHandler;


    public AppHandler() {
        this.fileHandler = new FileHandler(DEFAULT_FILENAME);

        try {
			this.calendar = this.fileHandler.read();
		} catch (FileNotFoundException | FileParsingException e) {
            // Hvis vi ikke finner default-filen åpner vi en ny tom kalender
            this.emptyCalendar();
		}

        this.calendar.sort();
    }

    public void emptyCalendar() {
        this.calendar = new CalendarImpl();
    }

    private void _save() throws AppException {
        try {
            this.fileHandler.write(this.calendar);
        } catch (FileWritingException e) {
            throw new AppException("En feil skjedde under skriving til filen");
        }
    }

    public void save() throws AppException {
        if (!this.fileHandler.hasBeenUsed()) {
            throw new AppException("Ingen fil valgt for lagring! Bruk 'Lagre som'");
        }
        this._save();
    }

    public void saveAs(String filename) throws AppException {
        this.fileHandler = new FileHandler(filename);
        this._save();
    }

    public void openFile(String filename) throws AppException {
        this.fileHandler = new FileHandler(filename);

        try {
            this.calendar = this.fileHandler.read();
        } catch (FileNotFoundException e) {
            throw new AppException("Fil ikke funnet");
        } catch (FileParsingException e) {
            throw new AppException("Feil under lesing av fil");
        }
    }

    public void removeAllIndices(List<Integer> indices) {
        if (indices == null) {
			throw new IllegalArgumentException("indices kan ikke være null");
		}
        if (indices.contains(null)) {
            throw new IllegalArgumentException("indices kan ikke inneholde null");
        }
    
        List<Integer> sortedIndices = new ArrayList<>(indices);
        sortedIndices.sort(Integer::compare);

        for (int i = indices.size() - 1; i >= 0; i--) {
            this.calendar.remove((int)sortedIndices.get(i));
        }
    }

    public CalEvent getEvent(int n) {
        return this.calendar.get(n);
    }

    public void addEvent(String summary, LocalDateTime startTime, LocalDateTime endTime, ZoneOffset zoneOffset) throws AppException {
        if (summary == null || startTime == null || endTime == null || zoneOffset == null) throw new IllegalArgumentException("Argumenter kan ikke være null");
        if (summary.isBlank()) throw new AppException("Navn kan ikke være tomt");
        if (endTime.isBefore(startTime)) throw new AppException("Hendelse kan ikke slutte før den begynner");
        
        String startTimeISO = DateHandler.toISO(ZonedDateTime.of(startTime, zoneOffset));
        String endTimeISO = DateHandler.toISO(ZonedDateTime.of(endTime, zoneOffset));

        CalEvent event = new CalEvent();
        event.setProperty("SUMMARY", summary);
        event.setProperty("DTSTART", startTimeISO);
        event.setProperty("DTEND", endTimeISO);

        this.calendar.addEvent(event);
        this.calendar.sort();
    }

    public void setPropertyForEvent(CalEvent event, String key, String value) throws AppException {
        if (event == null || key == null || value == null) throw new AppException("Ingen argumenter kan være null");
        
        if (key.equals("SUMMARY") && value.isBlank()) {
            throw new AppException("SUMMARY kan ikke være tomt");
        }
        
        try {
            event.setProperty(key, value);
        } catch (SetTimeException e) {
            throw new AppException("Du skrev inn et ugyldig tidspunkt: " + e.getMessage());
        }
    }

    public Optional<String> getFilename() {
        return Optional.ofNullable(this.fileHandler.hasBeenUsed() ? this.fileHandler.getFilename() : null);
    }

    public List<String> getSupportedSortTypes() {
        return this.calendar.getSupportedSortTypes();
    }

    public String getSortType() {
        return this.calendar.getSortType();
    }

    public void sortBy(String sortType) {
        this.calendar.setSortType(sortType);
        this.calendar.sort();
    }

	@Override
	public Iterator<CalEvent> iterator() {
		return this.calendar.iterator();
	}

    public String getDescription() {
        return "Dette er et verktøy for å redigere .ics-filer (ICalendar-filer), altså filer som inneholder kalender-data. Dette verktøyet kan lese og redigere mange slike filer, men jeg kan ikke garantere at du ikke mister noen data. Filer kan bli uleselige for andre programmer siden jeg ikke følger ICalendar-standarden til punkt og prikke. Det er også fullt mulig å korrumpere data ved å redigere felter under detaljer";
    }
}
