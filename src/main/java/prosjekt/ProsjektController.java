package prosjekt;

import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import prosjekt.ical.CalEvent;
import prosjekt.ical.CalReader;
import prosjekt.ical.Calendar;

import java.io.FileNotFoundException;

import javafx.collections.ObservableList;
import javafx.event.ActionEvent;

public class ProsjektController {
    @FXML
    private ListView<String> listview;

    @FXML
    private VBox detailsVBox;

    @FXML
    private Button detailsSaveChangesButton;

    private Calendar calendar;
    private CalEvent selectedEvent;

    @FXML
    private void initialize() {
        // Legg til listener for valg i listview
        listview.getSelectionModel().selectedIndexProperty().addListener(
            (property, name, index) -> {
                this.handleSelectedChanged(index.intValue());
            }
        );

        try {
			calendar = CalReader.readFile("example.ics");
            calendar.sort();
            for (CalEvent event : calendar) {
                listview.getItems().add(event.toString());
            }

		} catch (FileNotFoundException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
    }

    @FXML
    private void handleDetailsSaveChanges() {
        System.out.println("TODO");
    }

    private void handleSelectedChanged(int index) {
        
        detailsSaveChangesButton.setDisable(true);

        ObservableList<Node> detailsChildren = detailsVBox.getChildren();
        detailsChildren.clear();

        this.selectedEvent = calendar.get(index);
        
        this.selectedEvent.getProperties().forEach(
            (key, value) -> {
                Label label = new Label();
                TextField textField = new TextField();
                
                label.setText(key);
                textField.setText(value);
                label.setLabelFor(textField);

                textField.textProperty().addListener((prop, prevValue, newValue) -> {
                    this.handleEventValueChanged(key, newValue);
                });
                
                // Spacer sørger tekstboksen går helt ut til høyre
                Region spacer = new Region();
                HBox.setHgrow(spacer, Priority.ALWAYS);
                
                HBox hbox = new HBox(label, spacer, textField);

                detailsChildren.add(hbox);
            }
        );
    }

    private void handleEventValueChanged(String key, String newValue) {
        if (this.selectedEvent.get(key).equals(newValue)) {
            // Ingen endring
            detailsSaveChangesButton.setDisable(true);
            return;
        }

        detailsSaveChangesButton.setDisable(false);

    }
}
