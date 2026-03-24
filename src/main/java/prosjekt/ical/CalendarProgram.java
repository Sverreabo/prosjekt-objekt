package prosjekt.ical;

import java.io.FileNotFoundException;

import prosjekt.ical.filehandling.CalReader;
import prosjekt.ical.filehandling.CalWriter;
import prosjekt.ical.filehandling.FileParsingException;
import prosjekt.ical.filehandling.FileWritingException;
import prosjekt.ical.model.ICalEvent;

public class CalendarProgram {
    public static void main(String[] args) {
        
		try {
			CalendarImpl calendar = CalReader.readFile("example.ics");
			calendar.setSortType("Tidspunkt");
			calendar.sort();
            for (ICalEvent event : calendar) {
				System.out.println(event);
			}
			CalWriter.writeFile(calendar, "test.ics");

		} catch (FileNotFoundException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (FileParsingException e) {
			e.printStackTrace();
		} catch (FileWritingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

    }
}
