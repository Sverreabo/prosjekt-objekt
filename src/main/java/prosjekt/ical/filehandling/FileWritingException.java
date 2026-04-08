package prosjekt.ical.filehandling;

import java.io.IOException;

public class FileWritingException extends IOException {
    
    public FileWritingException() {
        super();
    }

    public FileWritingException(String message) {
        super(message);
    }

    public FileWritingException(IOException e) {
        super(e);
    }

}
