package prosjekt.ical.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;


public abstract class AbstractCalendar<TEvent extends CalEventInterface> implements Iterable<TEvent> {
    
    private List<TEvent> events = new ArrayList<>();

	// Bruker et Set for å effektivt sjekke etter duplikat
	private HashSet<TEvent> events_set = new HashSet<>();

    public AbstractCalendar() {

    }

    public void addEvent(TEvent event) {
        if (event == null) throw new IllegalArgumentException("event kan ikke være null");

		if (this.events_set.contains(event)) throw new IllegalStateException("Kan ikke legge til duplikat-event");

        this.events.add(event);
		this.events_set.add(event);
    }

	public void remove(int index) {
		this.validateIndex(index);
		this.events_set.remove(this.events.get(index));
		this.events.remove(index);
	}

	@Override
	public String toString() {
		return "Calendar " + events;
	}

	@Override
	public Iterator<TEvent> iterator() {
		return events.iterator();
	}

	public TEvent get(int n) {
		this.validateIndex(n);
		return this.events.get(n);
	}

	public int size() {
		return this.events.size();
	}

	public void sort(Comparator<CalEventInterface> comparator) {
		if (comparator == null) {
			throw new IllegalArgumentException("comparator kan ikke være null");
		}
		Collections.sort(events, comparator);
	}

	public abstract void sort(); // Må definere en standard-sortering

	private void validateIndex(int n) {
		if (n < 0 || n >= this.events.size()) {
			throw new IndexOutOfBoundsException("Ugyldig indeks");
		}
	}
    
}
