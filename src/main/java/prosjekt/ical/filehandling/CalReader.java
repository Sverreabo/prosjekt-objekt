package prosjekt.ical.filehandling;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Scanner;

import prosjekt.ical.CalEvent;
import prosjekt.ical.AbstractCalendar;
import prosjekt.ical.CalendarImpl;

public class CalReader {

    private static ArrayList<String> _fileLines(String filename) throws FileNotFoundException {
        // Leser filen inn i en liste
        
        Scanner scanner = new Scanner(new File(filename));

        ArrayList<String> lines = new ArrayList<>();
        while (scanner.hasNextLine()) {
            String line = scanner.nextLine();

            if (line.length() == 0) continue; // Ignorer tomme linjer

            // Hvis en linje starter med en tab eller space skal den settes
            //  sammen med forrige linje
            char firstChar = line.charAt(0);
            if (firstChar == '\t' || firstChar == ' ') {
                String lastLine = lines.removeLast();
                line = lastLine + line.substring(1);
            }

            lines.add(line);
        }
        
        scanner.close();

        return lines;
    }

    public static CalendarImpl readFile(String filename) throws FileNotFoundException, FileParsingException {
        if (filename == null) throw new IllegalArgumentException();

        ArrayList<String> lines = _fileLines(filename);
        Iterator<String> iterator = lines.iterator();
        
        CalendarImpl calendar = new CalendarImpl();

        // ICAL-filen inneholder metadata som tilhører selve kalenderen.
        // Dette vil vi lagre til senere slik at vi kan gi ut den samme metadataen.
        StringBuilder metaData = new StringBuilder();

        while (iterator.hasNext()) {
            String line = iterator.next();
            metaData.append(line);
            metaData.append("\n");

            if (line.equals("BEGIN:VEVENT")) {
                break; // Vi er ferdige med å lese metadata
            }
        }

        calendar.setMetaData(metaData.toString());

        // Leser inn events
        CalEvent event = new CalEvent();

        while (iterator.hasNext()) {
            String line = iterator.next();

            if (line.equals("BEGIN:VEVENT")) {
                if (event != null) {
                    throw new FileParsingException("Forrige event ikke avsluttet!");
                }
                event = new CalEvent();

            } else if (line.equals("END:VEVENT")) {
                if (event == null) {
                    throw new FileParsingException("Kan ikke avslutte et event som ikke er startet!");
                }
                calendar.addEvent(event);
                event = null;

            } else if (event != null) {
                String[] keyValue = line.split(":", 2);
                event.addProperty(keyValue[0], keyValue[1]);
            }
        }

        return calendar;
    }
}
