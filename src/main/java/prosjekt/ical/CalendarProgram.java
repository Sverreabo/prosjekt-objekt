package prosjekt.ical;

import java.io.FileNotFoundException;

import prosjekt.ical.filehandling.CalReader;
import prosjekt.ical.filehandling.FileParsingException;

public class CalendarProgram {
    public static void main(String[] args) {
        
		try {
			CalendarImpl calendar = CalReader.readFile("example.ics");
			calendar.setSortType("Tidspunkt");
			calendar.sort();
            for (CalEvent event : calendar) {
				System.out.println(event);
			}

		} catch (FileNotFoundException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (FileParsingException e) {
			e.printStackTrace();

		}

    }
}
