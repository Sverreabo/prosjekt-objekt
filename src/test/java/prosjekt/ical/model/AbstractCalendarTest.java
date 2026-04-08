package prosjekt.ical.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import prosjekt.ical.CalEvent;

class TestImplCalendar extends AbstractCalendar<CalEvent> {

    @Override
    public void sort() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'sort'");
    }

}

public class AbstractCalendarTest {
    private TestImplCalendar calendar;

    @BeforeEach
    void init() {
        calendar = new TestImplCalendar();
    }

    @Test
    @DisplayName("Test constructor")
    void constructor() {

        assertEquals(calendar.size(), 0, "Kalender skal starte tom");
    
        assertThrows(IndexOutOfBoundsException.class, () -> {
            calendar.get(0);
        }, "Kalender skal starte tom og kaste IndexOutOfBoundsException på ugyldig indeks");

    }

    @Test
    @DisplayName("Adding events")
    void addEvent() {
        CalEvent event = new CalEvent();
        calendar.addEvent(event);
        event.setProperty("SUMMARY", "testvalue");
        assertEquals("testvalue", calendar.get(0).getSummary(), "Nytt event skal være første i kalenderen og skal ikke være en kopi");

        assertThrows(IllegalStateException.class, () -> {
            calendar.addEvent(event);
        }, "Skal ikke tillate duplikat-events");

        calendar.addEvent(CalEvent.ofSummary("othervalue"));
        calendar.addEvent(CalEvent.ofSummary("thirdvalue"));
        assertEquals(3, calendar.size(), "Feil size returnert");
        assertEquals("thirdvalue", calendar.get(calendar.size() - 1).getSummary(), "Siste element som er lagt til skal ha siste indeks");

        assertThrows(IllegalArgumentException.class, () -> {
            calendar.addEvent(null);
        }, "Event kan ikke være null");
    }

    @Test
    @DisplayName("Removing events")
    void removeEvent() {
        CalEvent event = new CalEvent();
        
        calendar.addEvent(event);

        assertThrows(IndexOutOfBoundsException.class, () -> {
            calendar.remove(-1);
        }, "Indeks kan ikke være negativt");

        assertThrows(IndexOutOfBoundsException.class, () -> {
            calendar.remove(1);
        }, "Indeks 1 eksisterer ikke med kun ett event");

        calendar.remove(0);

        assertThrows(IndexOutOfBoundsException.class, () -> {
            calendar.remove(0);
        }, "Kan ikke fjerne indeks 0 når kalenderen er tom");
    }

    @Test
    void iteration() {
        final int N = 8;
        for (int i = 0; i < N; i++) {
            CalEvent event = new CalEvent();
            calendar.addEvent(event);
        }

        int count = 0;
        for (CalEvent event : calendar) {
            count += 1;
        }
        assertEquals(count, N, "Iterering skal gi riktig antall events");

        int i = 1;
        for (CalEvent event : calendar) {
            event.setProperty("SUMMARY", "" + i);
            i += 1;
        }
        
        final int expected_total = (N*(1+N))/2; // Aritmetisk sum
        int total = 0;
        for (CalEvent event : calendar) {
            total += Integer.parseInt(event.getSummary());
        }

        assertEquals(total, expected_total, "Iterering skal gi riktige events tilbake og disse skal ikke være kopier");
        
    }

    @Test
    void sorting() {

        assertThrows(IllegalArgumentException.class, () -> {
            calendar.sort(null);
        }, "comparator kan ikke være null");
        
        CalEvent event1 = CalEvent.ofSummary("event1");
        CalEvent event2 = CalEvent.ofSummary("event2");
        CalEvent event3 = CalEvent.ofSummary("event3");

        calendar.addEvent(event3);
        calendar.addEvent(event1);
        calendar.addEvent(event2);

        calendar.sort((eventA, eventB) -> (eventA.getSummary().compareTo(eventB.getSummary())));

        final String message = "Alfabetisk sortering feilet";
        assertEquals(calendar.get(0), event1, message);
        assertEquals(calendar.get(1), event2, message);
        assertEquals(calendar.get(2), event3, message);
    }
}