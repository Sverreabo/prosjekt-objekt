package prosjekt.ical.filehandling;

import java.io.FileWriter;
import java.io.IOException;

import prosjekt.ical.CalEvent;
import prosjekt.ical.CalendarImpl;

public class CalWriter {
    private static void _writeFile(String content, String filename) throws FileWritingException {
        
        try (FileWriter writer = new FileWriter(filename)) {

            writer.write(content);

        } catch (IOException e) {
            throw new FileWritingException(e);
        }
    }

    public static void writeFile(CalendarImpl calendar, String filename) throws FileWritingException {
        if (calendar == null || filename == null) throw new IllegalArgumentException("Argumenter kan ikke være null");

        StringBuilder fileContent = new StringBuilder();
        fileContent.append("BEGIN:VCALENDAR\n");
        fileContent.append(calendar.getMetaData());

        // Sørg for newline etter metadata
        if (fileContent.charAt(fileContent.length() - 1) != '\n') {
            fileContent.append("\n");
        }

        for (CalEvent event : calendar) {
            fileContent.append("BEGIN:VEVENT\n");
            
            event.getProperties().forEach((key, value) -> {
                fileContent.append(key + ":" + value + "\n");
            });
            
            fileContent.append("END:VEVENT\n");
        }

        fileContent.append("END:VCALENDAR\n");
        
        _writeFile(fileContent.toString(), filename);
    }
}
