package prosjekt.ical;

import java.io.FileNotFoundException;

public class CalendarProgram {
    public static void main(String[] args) {
        
		try {
			Calendar calendar = CalReader.readFile("example-simple.ics");
            System.out.println(calendar);

		} catch (FileNotFoundException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

    }
}
