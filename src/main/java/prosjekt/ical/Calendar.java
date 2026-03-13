package prosjekt.ical;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;

public class Calendar implements Iterable<CalEvent> {
    
    private List<CalEvent> events = new ArrayList<>();
	private String metaData;

    public Calendar() {

    }

    public void addEvent(CalEvent event) {
        if (event == null) throw new IllegalArgumentException();
        this.events.add(event);
    }

	public void setMetaData(String metaData) {
		if (metaData == null) throw new IllegalArgumentException();

		this.metaData = metaData;
	}

	@Override
	public String toString() {
		return "Calendar " + events;
	}

	@Override
	public Iterator<CalEvent> iterator() {
		return events.iterator();
	}

	public CalEvent get(int n) {
		return this.events.get(n);
	}

	public void sort() {
		Collections.sort(events);
	}

	public void sort(Comparator<CalEvent> comparator) {
		Collections.sort(events, comparator);
	}

    
}
