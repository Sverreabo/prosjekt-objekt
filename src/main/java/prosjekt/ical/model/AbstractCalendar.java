package prosjekt.ical.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;


public abstract class AbstractCalendar implements Iterable<ICalEvent> {
    
    private List<ICalEvent> events = new ArrayList<>();

    public AbstractCalendar() {

    }

    public void addEvent(ICalEvent event) {
        if (event == null) throw new IllegalArgumentException();

		// Kunne sjekket om event allerede er i listen men dette blir veldig
		//  ineffektivt for mange events

        this.events.add(event);
    }

	public void remove(int index) {
		this.validateIndex(index);

		this.events.remove(index);
	}

	@Override
	public String toString() {
		return "Calendar " + events;
	}

	@Override
	public Iterator<ICalEvent> iterator() {
		return events.iterator();
	}

	public ICalEvent get(int n) {
		this.validateIndex(n);
		return this.events.get(n);
	}

	public void sort(Comparator<ICalEvent> comparator) {
		if (comparator == null) {
			throw new IllegalArgumentException("comparator kan ikke være null");
		}
		Collections.sort(events, comparator);
	}

	private void validateIndex(int n) {
		if (n < 0 || n >= this.events.size()) {
			throw new IndexOutOfBoundsException("Ugyldig indeks");
		}
	}

    
}
