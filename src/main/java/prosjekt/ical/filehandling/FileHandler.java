package prosjekt.ical.filehandling;

import java.io.FileNotFoundException;

import prosjekt.ical.CalendarImpl;

public class FileHandler {
    private String filename;

    public FileHandler(String filename) {
        if (filename == null) {
            throw new IllegalArgumentException("filename kan ikke være null eller tom");
        }

        this.filename = filename;
    }

    public CalendarImpl read() throws FileNotFoundException, FileParsingException {
        
        CalendarImpl calendar = CalReader.readFile(this.filename);
        calendar.sort();

        return calendar;
    }

    public void write(CalendarImpl calendar) throws FileWritingException {

        calendar.sort();
        CalWriter.writeFile(calendar, filename);
    }

    public String getFilename() {
        return this.filename;
    }
}
