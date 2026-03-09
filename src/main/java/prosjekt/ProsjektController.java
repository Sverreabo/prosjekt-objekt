package prosjekt;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import prosjekt.ical.CalEvent;
import prosjekt.ical.CalReader;
import prosjekt.ical.Calendar;

import java.io.FileNotFoundException;

import javafx.event.ActionEvent;

public class ProsjektController {
    @FXML
    private ListView<String> listview;

    @FXML
    private void initialize() {
        listview.getItems().add("Abc    123");
        listview.getItems().add("A\nbc");
        listview.getItems().add("Abc");
        
        try {
			Calendar calendar = CalReader.readFile("example.ics");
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
    public void buttonClick() {
        listview.getItems().add("Abc");
    }
}
