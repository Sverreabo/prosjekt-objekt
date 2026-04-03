package prosjekt;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.io.File;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

import prosjekt.ical.CalEvent;
import prosjekt.ical.DateHandler;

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
    private CalEvent selectedEvent;

    @FXML
    private void initialize() {
        // Laster inn default kalender fra fil
        appHandler = new AppHandler();
    }

    @Override
    protected void onStageReady() {
        // onStageReady kalles av AbstractController når den er klar.
        // Dette er nødvendig for å bruke this.setWindowTitle

        this.resetUI();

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

    private void resetUI() {
        this.setSelectedEvent(null);
        detailsSaveChangesButton.setDisable(true);

        this.setWindowTitle(appHandler.getFilename().isPresent() ? appHandler.getFilename().get() : "ICS-editor");
        this.renderCalendarListView();
    }

    @FXML
    private void handleNewEvent() {
        
        Dialog<ButtonType> dialog = new Dialog<>();
        
        dialog.setTitle("Ny hendelse");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        TextField textField = new TextField();
        DateTimePicker startTimePicker = new DateTimePicker();
        DateTimePicker endTimePicker = new DateTimePicker();
        ChoiceBox<String> timeZoneChoice = new ChoiceBox<String>(FXCollections.observableArrayList(
            IntStream.rangeClosed(-12, 12)
            .boxed()
            .map((hour) -> (ZoneOffset.ofHours(hour).toString()))
            .toList()
        ));
        
        timeZoneChoice.setValue(DateHandler.getDefaultOffsetString());
        
        List<Label> labels = List.of(
            new Label("Navn:"),
            new Label("Starttid:"),
            new Label("Slutttid:"),
            new Label("Tidssone:")
        );
        labels.forEach(label -> label.setStyle("-fx-padding: 10px"));

        VBox vBox = new VBox(
            new HBox(labels.get(0), textField),
            new HBox(labels.get(1), startTimePicker),
            new HBox(labels.get(2), endTimePicker),
            new HBox(labels.get(3), timeZoneChoice)
        );
        
        dialog.getDialogPane().setContent(vBox);

        Optional<ButtonType> result = dialog.showAndWait();
        
        if (!result.isPresent() || result.get() != ButtonType.OK) {
            return;
        }

        try {
            appHandler.addEvent(
                textField.getText(),
                startTimePicker.getDateTimeValue(),
                endTimePicker.getDateTimeValue(),
                ZoneOffset.of(timeZoneChoice.getValue())
            );
            this.renderCalendarListView();

        } catch (AppException e) {
            FXUtility.alertBox("Ugyldige data", e.getMessage());
        }

    }

    @FXML
    private void handleDelete() {
        
        List<Integer> selectedIndices = this.listView.getSelectionModel().getSelectedIndices();

        boolean proceed = FXUtility.confirmDialog(
            "Bekreft sletting", 
            "Du er i ferd med å slette " + selectedIndices.size() + " hendelse(r)",
            "Dette kan ikke gjøres om"
        );
        if (!proceed) return;

        appHandler.removeAllIndices(selectedIndices);

        this.renderCalendarListView();

    }

    @FXML
    private void handleDetailsSaveChanges() {
        List<Node> detailsChildren = detailsVBox.getChildren();
        
        try {
        
            for (Node node : detailsChildren) {

                if (!(node instanceof HBox)) continue;

                HBox hbox = (HBox)node;
                Node first = hbox.getChildren().getFirst();
                Node last = hbox.getChildren().getLast();
                if (!(first instanceof Label) || !(last instanceof TextField)) {
                    throw new IllegalStateException("Fant ikke Label og TextField inni HBox slik som forventet!");
                }

                Label label = (Label)first;
                TextField textField = (TextField)last;

                String key = label.getText();

                String newValue = textField.getText();
                String currentValue = this.selectedEvent.get(key);

                if (newValue.equals(currentValue)) continue;

                // Denne kaster AppException ved ugyldige data
                this.appHandler.setPropertyForEvent(this.selectedEvent, key, newValue);
            }

            this.renderCalendarListView(listView.getSelectionModel().getSelectedIndex());
            this.detailsSaveChangesButton.setDisable(true);
            
        } catch (AppException e) {
            FXUtility.alertBox("Ugyldige data", e.getMessage());
        }
    }

    @FXML
    private void handleSave() {
        try {
            appHandler.save();
            FXUtility.infoBox("Fil lagret", 
                "Fil lagret til '" + appHandler.getFilename().get() + "'");

        } catch (AppException e) {
            FXUtility.alertBox("Feil ved lagring", e.getMessage());
        }
    }

    @FXML
    private void handleSaveAs() {
        Optional<File> file = FXUtility.saveFileDialog(this.getStage());

        if (file.isEmpty()) return;

        String filename = file.get().getAbsolutePath();
        try {
            appHandler.saveAs(filename);

            this.resetUI();
            
            FXUtility.infoBox("Fil lagret", 
                "Fil lagret til '" + appHandler.getFilename().get() + "'");

        } catch (AppException e) {
            FXUtility.alertBox("Feil ved fillagring", e.getMessage());
        }
    }

    @FXML
    private void handleOpenFile() {
        Optional<File> file = FXUtility.openFileDialog(this.getStage());
        
        if (file.isEmpty()) return;

        String filename = file.get().getAbsolutePath();
        try {
            appHandler.openFile(filename);
            this.resetUI();

        } catch (AppException e) {
            FXUtility.alertBox("Feil ved filåpning", e.getMessage());
        }
    }

    @FXML
    private void handleNewCalendar() {
        boolean proceed = FXUtility.confirmDialog("Ny kalender", "Lage en ny tom kalender?", "Ulagrede data vil bli mistet");
        if (!proceed) return;

        appHandler.emptyCalendar();
        this.resetUI();
    }

    @FXML
    private void handleAbout() {
        FXUtility.infoBox("ICS-editor", appHandler.getDescription());
    }

    private void renderCalendarListView() {
        // Tegner hele listview på nytt
        ObservableList<String> list = listView.getItems();
        list.clear();

        for (CalEvent event : appHandler) {
            list.add(event.toString());
        }
    }

    private void renderCalendarListView(int n) {
        // Tegner kun indeks n på nytt
        CalEvent event = appHandler.getEvent(n);
        listView.getItems().set(n, event.toString());
    }

    private void setSelectedEvent(CalEvent event) {
        // Noen knapptilstander følger tilstanden til this.selectedEvent
        // null er gyldig og betyr at ingen event er valgt
        this.selectedEvent = event;
        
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
