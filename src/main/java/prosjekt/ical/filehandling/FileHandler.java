package prosjekt.ical.filehandling;

import java.io.FileNotFoundException;

import prosjekt.ical.CalendarImpl;

public class FileHandler {
    private String filename;
    private boolean hasBeenUsed = false;

    public FileHandler(String filename) {
        if (filename == null || filename.isBlank()) {
            throw new IllegalArgumentException("filename kan ikke være null eller tom");
        }

        this.filename = filename;
    }

    public CalendarImpl read() throws FileNotFoundException, FileParsingException {
        
        CalendarImpl calendar = CalReader.readFile(this.filename);
        calendar.sort();

        this.hasBeenUsed = true;

        return calendar;
    }

    public void write(CalendarImpl calendar) throws FileWritingException {
        if (calendar == null) throw new IllegalArgumentException("calendar kan ikke være null");

        calendar.sort();
        CalWriter.writeFile(calendar, filename);

        this.hasBeenUsed = true;
    }

    public String getFilename() {
        return this.filename;
    }

    public boolean hasBeenUsed() {
        return this.hasBeenUsed;
    }
}
