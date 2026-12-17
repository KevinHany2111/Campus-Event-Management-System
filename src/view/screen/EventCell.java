package view.screen;

import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.Locale;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import model.entity.Event;
import view.util.ViewText;

/** One row of the event list: calendar leaf, title, place, seats and status. */
class EventCell extends ListCell<Event> {

    private final Label month = new Label();
    private final Label day = new Label();
    private final Label title = new Label();
    private final Label place = new Label();
    private final Label seats = new Label();
    private final Label status = new Label();
    private final HBox row;

    EventCell() {
        month.getStyleClass().add("leaf-month");
        month.setMaxWidth(Double.MAX_VALUE);
        day.getStyleClass().add("leaf-day");
        VBox leaf = new VBox(month, day);
        leaf.getStyleClass().add("leaf");
        leaf.setAlignment(Pos.TOP_CENTER);
        leaf.setMinWidth(Region.USE_PREF_SIZE);

        title.getStyleClass().add("row-title");
        place.getStyleClass().add("muted");
        seats.getStyleClass().add("muted");
        VBox text = new VBox(2, title, place, seats);
        text.setMinWidth(0);
        HBox.setHgrow(text, Priority.ALWAYS);

        status.setMinWidth(Region.USE_PREF_SIZE);
        row = new HBox(14, leaf, text, status);
        row.setAlignment(Pos.CENTER_LEFT);

        // makes long titles shorten with "..." instead of scrolling the list sideways
        setPrefWidth(0);
    }

    @Override
    protected void updateItem(Event event, boolean empty) {
        super.updateItem(event, empty);
        if (empty || event == null) {
            setGraphic(null);
            return;
        }

        LocalDate date = ViewText.parseDate(event.getDate());
        month.setText(date == null ? "Date" : date.getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH));
        day.setText(date == null ? "?" : String.valueOf(date.getDayOfMonth()));

        title.setText(event.getTitle());
        place.setText(event.getLocation());
        seats.setText(ViewText.seats(event));
        status.setText(ViewText.status(event.getStatus()));
        status.getStyleClass().setAll("label", "chip", ViewText.statusStyle(event.getStatus()));
        setGraphic(row);
    }
}
