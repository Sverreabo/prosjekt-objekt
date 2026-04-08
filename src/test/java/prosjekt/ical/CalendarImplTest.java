package prosjekt.ical;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class CalendarImplTest {

    private CalendarImpl calendar;
    
    @BeforeEach
    void init() {
        calendar = new CalendarImpl();
    }

    @Test
    @DisplayName("Test constructor")
    void constructor() {
        assertNotNull(calendar.getSortType(), "Kalenderen skal ha en default sortType");

        assertNotNull(calendar.getMetaData(), "metaData skal ikke initialiseres til null");
        assertEquals(calendar.getMetaData(), "", "metaData skal starte som tom streng");

    }

    @Test
    @DisplayName("Test setMetaData")
    void setMetaData() {

        assertThrows(IllegalArgumentException.class, () -> {
            calendar.setMetaData(null);
        }, "Kan ikke sette metaData til null");

        assertThrows(IllegalArgumentException.class, () -> {
            calendar.setMetaData("TEST:DATA");
        }, "Metadata må slutte på newline");

        assertDoesNotThrow(() -> {
            calendar.setMetaData("");
        }, "Metadata kan være tom streng");

        calendar.setMetaData("TEST:DATA\n");

        assertEquals(calendar.getMetaData(), "TEST:DATA\n", "Kalender skal huske metadata");
    }

    @Test
    @DisplayName("Test getting sortTypes")
    void getSortTypes() {
        
        List<String> supported = calendar.getSupportedSortTypes();
        
        assertTrue(supported.contains(calendar.getSortType()), "Default sortType skal være en supported sortType");
        assertTrue(supported.contains("Alfabetisk"), "Alfabetisk sorting skal støttes");

        try {
            supported.add("Oisann");
            assertEquals(supported.size() - 1, calendar.getSupportedSortTypes().size(), "getSupportedSortTypes må returnere en kopi av listen!");
        } catch (UnsupportedOperationException e) {
            // Listen var Immutable
        }
    }

    @Test
    @DisplayName("setSortType")
    void setSortType() {
        List<String> supported = calendar.getSupportedSortTypes();

        for (String sortType : supported) {
            calendar.setSortType(sortType);
            assertEquals(sortType, calendar.getSortType(), "Skal sette sortType");
        }

        assertThrows(IllegalArgumentException.class, () ->  {
            calendar.setSortType(null);
        }, "sortType kan ikke være null");

        assertThrows(IllegalArgumentException.class, () ->  {
            calendar.setSortType("lgjaskhdlkfjhasdf");
        }, "Skal kun kunne sette støttede sorttypes");
    }

    @Test
    @DisplayName("Test alphabetic sorting")
    void sorting() {
        CalEvent event1 = CalEvent.ofSummary("event1");
        CalEvent event2 = CalEvent.ofSummary("event2");
        CalEvent event3 = CalEvent.ofSummary("event3");

        calendar.addEvent(event3);
        calendar.addEvent(event1);
        calendar.addEvent(event2);

        calendar.setSortType("Alfabetisk");

        assertEquals(calendar.get(0), event3, "setSortType skal ikke sortere kalenderen før sort() kalles");

        calendar.sort();

        final String message = "Alfabetisk sortering feilet";
        assertEquals(calendar.get(0), event1, message);
        assertEquals(calendar.get(1), event2, message);
        assertEquals(calendar.get(2), event3, message);
    }

}
