package prosjekt;

import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import prosjekt.ical.CalEvent;
import prosjekt.ical.Calendar;
import prosjekt.ical.filehandling.CalReader;
import prosjekt.ical.filehandling.FileParsingException;

import java.io.FileNotFoundException;

import javafx.collections.ObservableList;

public class ProsjektController extends AbstractController {
    @FXML
    private ListView<String> listView;

    @FXML
    private VBox detailsVBox;

    @FXML
    private Button 
        generalSaveChangesButton,
        generalDeleteButton,
        detailsSaveChangesButton;

    private Calendar calendar;
    private CalEvent selectedEvent;

    @FXML
    private void initialize() {
        
    }

    @Override
    protected void onStageReady() {
        // Legg til listener for valg i listview
        listView.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        listView.getSelectionModel().selectedIndexProperty().addListener(
            (property, prevIndex, newIndex) -> {
                this.handleSelectedChanged(newIndex.intValue());
            }
        );

        // Last inn kalender
        try {
            this.loadFromFile("example.ics");
        } catch (FileNotFoundException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } catch (FileParsingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
    }

    @FXML
    private void handleGeneralSaveChanges() {
        System.out.println("TODO");
    }

    @FXML
    private void handleGeneralDelete() {
        System.out.println("TOasdDO");

    }

    @FXML
    private void handleDetailsSaveChanges() {
        System.out.println("TODO");
    }

    private void loadFromFile(String filename) throws FileNotFoundException, FileParsingException {
        if (filename == null) throw new IllegalArgumentException();

        this.setWindowTitle(filename);

        calendar = CalReader.readFile(filename);
        calendar.sort();
        this.renderCalendarListView();
        
    }

    private void renderCalendarListView() {
        // Tegner hele listview på nytt
        ObservableList<String> list = listView.getItems();
        list.clear();

        for (CalEvent event : calendar) {
            list.add(event.toString());
        }
    }

    private void renderCalendarListView(int n) {
        // Tegner kun indeks n på nytt
        CalEvent event = calendar.get(n);
        listView.getItems().set(n, event.toString());
    }

    private void handleSelectedChanged(int index) {
        
        generalDeleteButton.setDisable(false);
        detailsSaveChangesButton.setDisable(true);

        ObservableList<Node> detailsChildren = detailsVBox.getChildren();
        detailsChildren.clear();

        this.selectedEvent = calendar.get(index);

        Label header = new Label(selectedEvent.getSummary());
        header.setStyle("-fx-font-family: 'Courier New';");
        header.setPrefHeight(25.0);
        detailsChildren.add(header);
        
        this.selectedEvent.getProperties().forEach(
            (key, value) -> {
                Label label = new Label(key);
                TextField textField = new TextField(value);
                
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
