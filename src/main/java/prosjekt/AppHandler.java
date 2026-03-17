package prosjekt;

import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import prosjekt.ical.CalEvent;
import prosjekt.ical.CalendarImpl;
import prosjekt.ical.filehandling.FileHandler;
import prosjekt.ical.filehandling.FileParsingException;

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
            System.out.println("err");
			this.calendar = new CalendarImpl();
		}

        this.calendar.sort();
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

    public String getFilename() {
        return this.fileHandler.getFilename();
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
}
