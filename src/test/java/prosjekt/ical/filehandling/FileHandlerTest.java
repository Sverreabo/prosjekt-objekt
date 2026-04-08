package prosjekt.ical.filehandling;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.FileNotFoundException;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import prosjekt.ical.CalEvent;
import prosjekt.ical.CalendarImpl;

public class FileHandlerTest {

    @Test
    @DisplayName("Test constructor")
    void constructor() {
        assertThrows(IllegalArgumentException.class, () -> {
            new FileHandler(null);
        }, "filename skal ikke være null");

        assertThrows(IllegalArgumentException.class, () -> {
            new FileHandler("");
        }, "filename skal ikke være tom");

        FileHandler fileHandler = new FileHandler("testfile.ics");
        
        assertEquals("testfile.ics", fileHandler.getFilename());
        assertEquals(false, fileHandler.hasBeenUsed());
    }

    @Test
    @DisplayName("Write and read to file")
    void write_and_read() throws FileWritingException, FileNotFoundException, FileParsingException {

        FileHandler fileHandler = new FileHandler("testfile.ics");

        CalendarImpl calendar = new CalendarImpl();
        calendar.setMetaData("SOMETHING:ABC\n");
        calendar.addEvent(CalEvent.ofSummary("EVENTNAME"));

        assertThrows(IllegalArgumentException.class, () -> {
            fileHandler.write(null);
        });
        
        fileHandler.write(calendar);

        CalendarImpl loadedCal = fileHandler.read();

        assertEquals("SOMETHING:ABC\n", loadedCal.getMetaData(), "Fillagring skal bevare metadata");
        assertEquals("EVENTNAME", loadedCal.get(0).getSummary(), "Fillagring skal bevare navn (SUMMARY) på event");
    }
}
