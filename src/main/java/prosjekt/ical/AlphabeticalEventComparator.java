package prosjekt.ical;

import java.util.Comparator;

import prosjekt.ical.model.ICalEvent;

public class AlphabeticalEventComparator implements Comparator<ICalEvent> {

    @Override
    public int compare(ICalEvent event1, ICalEvent event2) {
        return event1.getSummary().compareTo(event2.getSummary());
    }
    
}
