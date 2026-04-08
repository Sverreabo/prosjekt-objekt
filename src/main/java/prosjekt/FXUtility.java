package prosjekt;

import java.io.File;
import java.util.Optional;

import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

public class FXUtility {
    public static void alertBox(String header, String message) {
        if (header == null || message == null) throw new IllegalArgumentException("Kan ikke være null");

        Alert alert = new Alert(AlertType.ERROR);

        alert.setHeaderText(header);
        alert.setContentText(message);

        alert.showAndWait();
    }

    public static boolean confirmDialog(String title, String header, String message) {
        if (title == null || header == null || message == null) throw new IllegalArgumentException("Kan ikke være null");

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);

        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(message);
        
        Optional<ButtonType> result = alert.showAndWait();

        return (result.isPresent() && result.get() == ButtonType.OK);
    }

    public static void infoBox(String header, String message) {
        if (header == null || message == null) throw new IllegalArgumentException("Kan ikke være null");

        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setHeaderText(header);
        alert.setContentText(message);
        
        alert.showAndWait();
    }

    private static FileChooser _generateFileChooser(Stage stage) {
        if (stage == null) throw new IllegalArgumentException("stage kan ikke være null");

        FileChooser fileChooser = new FileChooser();
        fileChooser.setInitialDirectory(new File(System.getProperty("user.home")));
        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("ICS-filer", "*.ics")
        );

        return fileChooser;
    }

    public static Optional<File> openFileDialog(Stage stage) {
        return Optional.ofNullable(_generateFileChooser(stage).showOpenDialog(stage));
    }

    public static Optional<File> saveFileDialog(Stage stage) {
        return Optional.ofNullable(_generateFileChooser(stage).showSaveDialog(stage));
    }
}
