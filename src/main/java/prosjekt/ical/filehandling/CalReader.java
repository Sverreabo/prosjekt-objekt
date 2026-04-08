package prosjekt.ical.filehandling;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import prosjekt.ical.CalEvent;
import prosjekt.ical.CalendarImpl;

public class CalReader {

    private static List<String> _fileLines(String filename) throws FileNotFoundException, FileParsingException {
        // Leser filen inn i en liste
        
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {

            List<String> lines = new ArrayList<>();
            while (reader.ready()) {
                String line = reader.readLine();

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
            return lines;

        } catch (IOException e) {
            throw new FileParsingException(e);
        }
    }

    public static CalendarImpl readFile(String filename) throws FileNotFoundException, FileParsingException {
        if (filename == null) throw new IllegalArgumentException("filename kan ikke være null");

        List<String> lines = _fileLines(filename);
        Iterator<String> iterator = lines.iterator();
        
        CalendarImpl calendar = new CalendarImpl();

        // Hopp frem til vi har funnet BEGIN:VCALENDAR
        while (iterator.hasNext()) {
            String line = iterator.next();

            if (line.equals("BEGIN:VCALENDAR")) {
                break; // Vi er ferdige med å lese metadata
            }
        }
        
        // Hvis vi har sett igjennom hele filen uten å finne BEGIN:VCALENDAR
        if (!iterator.hasNext()) {
            throw new FileParsingException("Fant ingen kalender i filen");
        }

        // ICAL-filen inneholder metadata som tilhører selve kalenderen.
        // Dette vil vi lagre til senere slik at vi kan gi ut den samme metadataen.
        StringBuilder metaData = new StringBuilder();
        while (iterator.hasNext()) {
            String line = iterator.next();

            if (line.equals("BEGIN:VEVENT")) {
                break; // Vi er ferdige med å lese metadata
            }
            if (line.equals("END:VCALENDAR")) {
                // Kalender sluttet uten events
                calendar.setMetaData(metaData.toString());
                return calendar;
            }

            metaData.append(line);
            metaData.append("\n");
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
                event.setProperty(keyValue[0], keyValue[1]);
            }
        }

        return calendar;
    }
}
