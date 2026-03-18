package prosjekt.ical.filehandling;

import java.io.IOException;

public class FileParsingException extends IOException {

    public FileParsingException() {
        super();
    }

    public FileParsingException(String message) {
        super(message);
    }

    public FileParsingException(IOException e) {
        super(e);
    }
    
}
