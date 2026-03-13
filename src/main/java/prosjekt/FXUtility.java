package prosjekt;

import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;

public class FXUtility {
    public static void alertBox(String title, String message) {
        if (title == null || message == null) throw new IllegalArgumentException();

        Alert alert = new Alert(AlertType.ERROR);
        alert.setContentText(message);
        alert.setTitle(title);
        alert.showAndWait();
    }
}
