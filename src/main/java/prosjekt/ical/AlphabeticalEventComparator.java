package prosjekt.ical;

import java.util.Comparator;

import prosjekt.ical.model.CalEventInterface;

public class AlphabeticalEventComparator implements Comparator<CalEventInterface> {

    @Override
    public int compare(CalEventInterface event1, CalEventInterface event2) {
        return event1.getSummary().compareTo(event2.getSummary());
    }
    
}
