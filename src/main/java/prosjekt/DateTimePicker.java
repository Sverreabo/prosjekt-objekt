package prosjekt;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.layout.HBox;
import javafx.util.StringConverter;

// OBS: KI-generert kode
// prompt: 'Javafx how to pick time AND date'
// modell: Claude Sonnet 4.6
public class DateTimePicker extends HBox {

    private final DatePicker datePicker = new DatePicker(LocalDate.now());
    private final Spinner<Integer> hourSpinner = new Spinner<>(0, 23,
            LocalTime.now().getHour());
    private final Spinner<Integer> minuteSpinner = new Spinner<>(0, 59,
            LocalTime.now().getMinute());
    private final ObjectProperty<LocalDateTime> dateTimeValue = new SimpleObjectProperty<>();

    public DateTimePicker() {
        hourSpinner.setEditable(true);
        minuteSpinner.setEditable(true);
        hourSpinner.setPrefWidth(65);
        minuteSpinner.setPrefWidth(65);

        // Apply two-digit formatting
        hourSpinner.getValueFactory().setConverter(twoDigitConverter(0, 23));
        minuteSpinner.getValueFactory().setConverter(twoDigitConverter(0, 59));

        datePicker.valueProperty().addListener(e -> updateValue());
        hourSpinner.valueProperty().addListener(e -> updateValue());
        minuteSpinner.valueProperty().addListener(e -> updateValue());

        updateValue();
        setSpacing(5);
        getChildren().addAll(datePicker,
                new Label("  "), hourSpinner,
                new Label(":"), minuteSpinner);
    }

    private void updateValue() {
        LocalDate date = datePicker.getValue();
        if (date != null) {
            dateTimeValue.set(LocalDateTime.of(date,
                    LocalTime.of(hourSpinner.getValue(), minuteSpinner.getValue())));
        }
    }

    public LocalDateTime getDateTimeValue() {
        return dateTimeValue.get();
    }

    public ObjectProperty<LocalDateTime> dateTimeValueProperty() {
        return dateTimeValue;
    }

    private static StringConverter<Integer> twoDigitConverter(int min, int max) {
        return new StringConverter<>() {
            @Override
            public String toString(Integer value) {
                return String.format("%02d", value);
            }

            @Override
            public Integer fromString(String text) {
                try {
                    int value = Integer.parseInt(text.trim());
                    return Math.clamp(value, min, max); // Silently clamps to valid range
                } catch (NumberFormatException e) {
                    return min; // Falls back to min on non-numeric input
                }
            }
        };
    }

}
