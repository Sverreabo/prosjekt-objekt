package prosjekt.ical.filehandling;

import java.io.FileNotFoundException;

import prosjekt.ical.CalendarImpl;

public class FileHandler {
    private static final String DEFAULT_FILENAME = "example.ics";
    private String filename;

    public FileHandler(String filename) {
        if (filename == null) {
            throw new IllegalArgumentException("filename kan ikke være null eller tom");
        }

        this.filename = filename.equals("<DEFAULT>") ? DEFAULT_FILENAME : filename;
    }

    public CalendarImpl read() throws FileNotFoundException, FileParsingException {
        return CalReader.readFile(this.filename);
    }

    public void write() {
        // TODO
        
    }
}
