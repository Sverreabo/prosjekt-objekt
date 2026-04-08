package prosjekt.ical;

import java.io.FileNotFoundException;

import prosjekt.ical.filehandling.CalReader;
import prosjekt.ical.filehandling.CalWriter;
import prosjekt.ical.filehandling.FileParsingException;
import prosjekt.ical.filehandling.FileWritingException;
import prosjekt.ical.model.CalEventInterface;

public class CalendarProgram {
    public static void main(String[] args) throws FileNotFoundException, FileParsingException, FileWritingException {


		CalendarImpl calendar = CalReader.readFile("example-simple.ics");

		System.out.println(calendar.getMetaData());

		calendar.setSortType("Tidspunkt");
		calendar.sort();
		
		for (CalEventInterface event : calendar) {
			System.out.println(event);
		}
		CalWriter.writeFile(calendar, "test.ics");

    }
}
