package prosjekt.ical;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class CalEventTest {

    private static final ZonedDateTime BASE_TIME = ZonedDateTime.of(2020, 1, 1, 12, 0, 0, 0, ZoneId.of("UTC"));

    private CalEvent event;

    private static void setStartTime(CalEvent event, int hours) {
        event.setProperty("DTSTART", DateHandler.toISO(BASE_TIME.plusHours(hours)));
    }

    private static void setEndTime(CalEvent event, int hours) {
        event.setProperty("DTEND", DateHandler.toISO(BASE_TIME.plusHours(hours)));
    }

    private static ZonedDateTime ofHours(int hours) {
        return BASE_TIME.plusHours(hours);
    }
    
    @BeforeEach
    void init() {
        event = new CalEvent();
    }

    @Test
    @DisplayName("Test constructor")
    void constructor() {
        assertEquals(event.getSummary(), "Unnamed Event", "CalEvent skal starte som 'Unnamed Event'");

        assertEquals(0, event.getProperties().size(), "Ingen properties skal være satt for et nytt event");
        
        assertThrows(IllegalStateException.class, () -> {
            event.get("SUMMARY");
        }, "get(\"SUMMARY\") skal kaste unntak før SUMMARY eksplisitt er satt med setProperty. Altså returner ikke getSummary() og get(\"SUMMARY\") alltid det samme");
        
        assertTrue(event.isTimeNull(), "Tid skal ikke være satt for nytt event");
    }

    @Test
    void setProperty() {
        event.setProperty("NOE", "abcde");
        event.setProperty("NOEANNET", "ABCDE");
        assertEquals(event.get("NOE"), "abcde", "Skal huske property");
        assertEquals(event.get("NOEANNET"), "ABCDE", "Skal huske property");

        event.setProperty("NOE", "fghij");
        assertEquals(event.get("NOE"), "fghij", "Skal være mulig å overskrive property");
        
        assertThrows(IllegalArgumentException.class, () -> {
            event.setProperty("ABC", null);
        }, "Value kan ikke være null");
        assertThrows(IllegalArgumentException.class, () -> {
            event.setProperty(null, "ABC");
        }, "Key kan ikke være null");
        assertThrows(IllegalArgumentException.class, () -> {
            event.setProperty("", "ABC");
        }, "Key kan ikke være tom");

        assertDoesNotThrow(() -> {
            event.setProperty("ABC", "");
        }, "Value *kan* være tom (dette gjelder ikke summary)");
        
    }

    @Test
    @DisplayName("Getting properties")
    void getting() {

        assertThrows(IllegalArgumentException.class, () -> {
            event.get(null);
        }, "key kan ikke være null");

        assertThrows(IllegalStateException.class, () -> {
            event.get("gaklsdfasiufyhasiudf");
        }, "get() Skal kaste ved nøkkel som ikke eksisterer");

        event.setProperty("GHI", "jkl");
        event.setProperty("ABC", "DEF");
        event.setProperty("GHI", "JKL");

        // Fyller ut for å redusere sjansen for riktig rekkefølge med flaks
        event.setProperty("Mer", "klk");
        event.setProperty("Mer2", "asd");
        event.setProperty("Mer3", "wqa");

        assertEquals(5, event.getProperties().size(), "getProperties() returnerte feil antall properties");
        
        // Sjekker korrekt rekkefølge:

        ArrayList<String> keys = new ArrayList<>();
        ArrayList<String> values = new ArrayList<>();
        event.getProperties().forEach((key, value) -> {
            keys.add(key);
            values.add(value);
        });
        
        assertEquals("GHI", keys.get(0),  "forEach ga feil nøkkel. Husk at iterering skal skje i samme rekkefølge som ting først ble lagt til");
        assertEquals("JKL", values.get(0));
        assertEquals("ABC", keys.get(1));
        assertEquals("DEF", values.get(1));
        
    }

    @Test
    @DisplayName("Summary")
    void summary() {
        assertThrows(IllegalArgumentException.class, () -> {
            event.setProperty("SUMMARY", "");
        }, "Kan ikke tillate tom summary");

        assertThrows(IllegalArgumentException.class, () -> {
            event.setProperty("SUMMARY", "  \n  \t");
        }, "Kan ikke tillate summary som kun består av whitespace");

        event.setProperty("SUMMARY", "\t  En streng\n\n ");
        assertEquals(event.get("SUMMARY"), "\t  En streng\n\n ", "get(\"SUMMARY\") skal returnere akkurat det samme som ble satt, også med whitespace");
        assertEquals(event.getSummary(), "En streng", "getSummary() skal fjerne whitespace rundt (strip)");

    }

    @Test
    @DisplayName("Setting DTSTART and DTEND to illegal ISO values")
    void setDTSTARTEND() {
        final String illegalTime = "20260105T101561Z"; // 61 sekunder er ugyldig

        assertThrows(SetTimeException.class, () -> {
            event.setProperty("DTSTART", illegalTime);
        });
        assertThrows(SetTimeException.class, () -> {
            event.setProperty("DTEND", illegalTime);
        });
    }
    
    @Test
    @DisplayName("Setting and getting time")
    void timeHandling() {
        assertThrows(IllegalStateException.class, () -> {
            event.getStartTime();
        }, "Skal kaste når tiden ikke er satt");

        assertThrows(IllegalStateException.class, () -> {
            event.getEndTime();
        }, "Skal kaste når tiden ikke er satt");

        setStartTime(event, 1);

        assertTrue(event.isTimeNull(), "isTimeNull() skal returnere true frem til begge tidspunkter er satt");

        assertThrows(IllegalStateException.class, () -> {
            event.getStartTime();
        }, "Skal kaste når ikke begge er satt");

        assertThrows(IllegalStateException.class, () -> {
            event.getEndTime();
        }, "Skal kaste når tiden ikke er satt");

        
        setEndTime(event, 2);

        assertTrue(!event.isTimeNull(), "Feil: Tidspunkt er satt");

        assertTrue(event.getStartTime().isEqual(ofHours(1)), "Returnerte feil tidspunkt");
        assertTrue(event.getEndTime().isEqual(ofHours(2)), "Returnerte feil tidspunkt");

        assertDoesNotThrow(() -> {
            setEndTime(event, 1);
        }, "Et event kan starte og slutte samtidig");
        
        assertThrows(SetTimeException.class, () -> {
            setEndTime(event, 0);
        }, "Et event kan ikke slutte før det starter");

        assertThrows(SetTimeException.class, () -> {
            setStartTime(event, 2);
        }, "Et event kan ikke starte etter det slutter");

        assertTrue(event.getStartTime().isEqual(ofHours(1)), "Returnerte feil tidspunkt");
        assertTrue(event.getEndTime().isEqual(ofHours(1)), "Returnerte feil tidspunkt");
    }

    @Test
    @DisplayName("compareTo etter starttidspunkt")
    void comparing() {
        CalEvent event1 = CalEvent.ofSummary("event1");
        CalEvent event2 = CalEvent.ofSummary("event2");

        assertThrows(IllegalStateException.class, () -> {
            event1.compareTo(event2);
        }, "Kan ikke bruke compareTo før tidspunkt er satt");

        setStartTime(event1, 2);
        setEndTime(event1, 3);

        setStartTime(event2, 1);
        setEndTime(event2, 5);

        assertTrue(event1.compareTo(event2) > 0, "Events skal sammenlignes på stigende starttidspunkt og uavhengig av sluttidspunkt");
        assertTrue(event2.compareTo(event1) < 0, "Events skal sammenlignes på stigende starttidspunkt og uavhengig av sluttidspunkt");

        setStartTime(event2, 2);

        assertEquals(event2.compareTo(event1), 0, "To events som starter likt er 'like' (compareTo skal returnere 0)");

    }

    @Test
    @DisplayName("ofSummary")
    void ofSummary() {
        CalEvent event = CalEvent.ofSummary("Heisann");

        assertEquals(event.getSummary(), "Heisann");

        assertThrows(IllegalArgumentException.class, () -> {
            CalEvent.ofSummary(null);
        });
    }
}
