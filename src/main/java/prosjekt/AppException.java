package prosjekt;

// Exception som kastes av AppHandler
// Krever melding som kan vises til brukeren
public class AppException extends Exception {
    public AppException(String message) {
        super(message);
    }
}
