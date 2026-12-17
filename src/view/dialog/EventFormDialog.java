package view.dialog;

import java.time.LocalDate;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.stage.Window;
import javafx.util.StringConverter;
import model.entity.Event;
import model.entity.EventStatus;
import view.util.ViewText;

/** The event form. With no event it creates one, with an event it edits that event. */
public class EventFormDialog extends FormDialog<EventFormDialog.Values> {

    /** capacity and hasWaitingList are only used for a new event, status only for an edit. */
    public record Values(String title, String date, String location,
                         int capacity, boolean hasWaitingList, EventStatus status) {
    }

    private final Event event;

    private final TextField titleField = new TextField();
    private final DatePicker datePicker = new DatePicker();
    private final TextField locationField = new TextField();
    private final TextField capacityField = new TextField();
    private final CheckBox waitingListBox = new CheckBox("Keep a waiting list when the event is full");
    private final ComboBox<EventStatus> statusBox = new ComboBox<>();

    /** event is null to create a new event. */
    public EventFormDialog(Window owner, Event event) {
        super(owner,
                event == null ? "New event" : "Edit event",
                event == null
                        ? "Students and staff can register as soon as you create it."
                        : "Participants and people on the waiting list are notified of the change. "
                        + "Capacity and the waiting list setting are fixed once an event is created.",
                event == null ? "Create event" : "Save changes");
        this.event = event;

        datePicker.setEditable(false);
        datePicker.setPromptText("Choose a date");
        datePicker.setConverter(new ReadableDate());

        addField("Title", titleField);
        addField("Date", datePicker);
        addField("Location", locationField);

        if (event == null) {
            capacityField.setPromptText("Number of seats");
            addField("Capacity", capacityField);
            addPlain(waitingListBox);
        } else {
            fillFrom(event);
            addField("Status", statusBox);
        }
        setOnShown(e -> titleField.requestFocus());
    }

    private void fillFrom(Event event) {
        titleField.setText(event.getTitle());
        locationField.setText(event.getLocation());
        datePicker.setValue(ViewText.parseDate(event.getDate()));
        if (datePicker.getValue() == null) {
            datePicker.setPromptText(event.getDate());
        }

        // Available and Fully booked follow the seat count, so a manager cannot pick them
        statusBox.getItems().add(event.getStatus());
        for (EventStatus status : new EventStatus[]{EventStatus.FINISHED, EventStatus.CANCELLED}) {
            if (status != event.getStatus()) {
                statusBox.getItems().add(status);
            }
        }
        statusBox.setValue(event.getStatus());
        statusBox.setConverter(new StatusName());
    }

    @Override
    String validate() {
        if (titleField.getText().isBlank()) {
            return "Enter a title.";
        }
        if (event == null && datePicker.getValue() == null) {
            return "Choose a date.";
        }
        if (locationField.getText().isBlank()) {
            return "Enter a location.";
        }
        if (event == null && readPositiveInt(capacityField.getText()) < 0) {
            return "Capacity must be a whole number above zero.";
        }
        return null;
    }

    @Override
    Values readValues() {
        // the model keeps the current date when it receives an empty one
        LocalDate date = datePicker.getValue();
        String dateText = date == null ? "" : date.toString();

        if (event == null) {
            return new Values(titleField.getText().trim(), dateText, locationField.getText().trim(),
                    readPositiveInt(capacityField.getText()), waitingListBox.isSelected(), null);
        }

        // null tells the model to keep the current status
        EventStatus status = statusBox.getValue() == event.getStatus() ? null : statusBox.getValue();
        return new Values(titleField.getText().trim(), dateText, locationField.getText().trim(),
                event.getCapacity(), event.hasWaitingList(), status);
    }

    private static class ReadableDate extends StringConverter<LocalDate> {
        @Override
        public String toString(LocalDate date) {
            return date == null ? "" : ViewText.longDate(date.toString());
        }

        @Override
        public LocalDate fromString(String text) {
            // never used: the field is not editable, dates come from the calendar
            return null;
        }
    }

    private static class StatusName extends StringConverter<EventStatus> {
        @Override
        public String toString(EventStatus status) {
            return status == null ? "" : ViewText.status(status);
        }

        @Override
        public EventStatus fromString(String text) {
            // never used: the box is not editable
            return null;
        }
    }
}
