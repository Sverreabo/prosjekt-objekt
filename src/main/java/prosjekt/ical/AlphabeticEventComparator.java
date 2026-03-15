package prosjekt.ical;

import java.util.Comparator;

public class AlphabeticEventComparator implements Comparator<CalEvent> {

    @Override
    public int compare(CalEvent event1, CalEvent event2) {
        return event1.getSummary().compareTo(event2.getSummary());
    }
    
}
