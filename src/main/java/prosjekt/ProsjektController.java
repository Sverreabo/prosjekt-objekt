package prosjekt;

import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.Optional;

import prosjekt.ical.CalEvent;
import prosjekt.ical.model.ICalEvent;

public class ProsjektController extends AbstractController {
    @FXML
    private ListView<String> listView;

    @FXML
    private VBox detailsVBox;

    @FXML
    private ChoiceBox<String> SortingChoiceBox;

    @FXML
    private Button 
        newEventButton,
        deleteButton,
        detailsSaveChangesButton;

    private AppHandler appHandler;
    private CalEvent selectedEvent = null;

    @FXML
    private void initialize() {
        // Laster inn default kalender fra fil
        appHandler = new AppHandler();
    }

    @Override
    protected void onStageReady() {
        // onStageReady kalles av AbstractController når den er klar.
        // Dette er nødvendig for å bruke this.setWindowTitle

        this.setWindowTitle(appHandler.getFilename());

        this.renderCalendarListView();

        // Legg til listener for valg i listview
        listView.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        listView.getSelectionModel().selectedIndexProperty().addListener(
            (property, prevIndex, newIndex) -> {
                this.handleSelectedChanged(newIndex.intValue());
            }
        );

        // Initialiser valg av sortering
        SortingChoiceBox.getItems().addAll(appHandler.getSupportedSortTypes());
        SortingChoiceBox.setValue(appHandler.getSortType());

        SortingChoiceBox.setOnAction(event -> {
            this.handleSortingChanged();
        });

    }

    @FXML
    private void handleNewEvent() {
        System.out.println("TODO");
    }

    @FXML
    private void handleDelete() {
        
        List<Integer> selectedIndices = this.listView.getSelectionModel().getSelectedIndices();
        
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Bekreft sletting");
        alert.setHeaderText("Du er i ferd med å slette " + selectedIndices.size() + " hendelse(r)");
        alert.setContentText("Dette kan ikke gjøres om");
        
        Optional<ButtonType> result = alert.showAndWait();

        if (!result.isPresent() || result.get() != ButtonType.OK) {
            return;
        }

        appHandler.removeAllIndices(selectedIndices);

        this.renderCalendarListView();

    }

    @FXML
    private void handleDetailsSaveChanges() {
        System.out.println("TODO");
    }

    private void renderCalendarListView() {
        // Tegner hele listview på nytt
        ObservableList<String> list = listView.getItems();
        list.clear();

        for (ICalEvent event : appHandler) {
            list.add(event.toString());
        }
    }

    private void renderCalendarListView(int n) {
        // Tegner kun indeks n på nytt
        ICalEvent event = appHandler.getEvent(n);
        listView.getItems().set(n, event.toString());
    }

    private void setSelectedEvent(ICalEvent event) {
        // Noen knapptilstander følger tilstanden til this.selectedEvent
        // null er gyldig og betyr at ingen event er valgt
        if (!(event instanceof CalEvent)) {
            throw new IllegalArgumentException("event må være av type CalEvent");
        }
        this.selectedEvent = (CalEvent)event;
        
        deleteButton.setDisable(event == null);
        
    }

    private void handleSelectedChanged(int index) {
        // Genererer detaljer-tabben

        ObservableList<Node> detailsChildren = detailsVBox.getChildren();
        detailsChildren.clear();

        detailsSaveChangesButton.setDisable(true);

        if (index == -1) {
            // Noe var valgt -> Ingenting valgt
            this.setSelectedEvent(null);
            return;
        }
        
        this.setSelectedEvent(appHandler.getEvent(index));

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

    private void handleSortingChanged() {
        String newSortType = SortingChoiceBox.getValue();
        appHandler.sortBy(newSortType);
        this.renderCalendarListView();
    }
}
