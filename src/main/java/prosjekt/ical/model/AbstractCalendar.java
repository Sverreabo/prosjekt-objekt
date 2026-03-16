package prosjekt.ical.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;

import prosjekt.ical.CalEvent;

public abstract class AbstractCalendar implements Iterable<CalEvent> {
    
    private List<CalEvent> events = new ArrayList<>();

    public AbstractCalendar() {

    }

    public void addEvent(CalEvent event) {
        if (event == null) throw new IllegalArgumentException();
        this.events.add(event);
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

	public void sort(Comparator<CalEvent> comparator) {
		Collections.sort(events, comparator);
	}

    
}
