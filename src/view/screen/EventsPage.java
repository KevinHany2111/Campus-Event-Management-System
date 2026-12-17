package view.screen;

import java.util.List;
import java.util.Locale;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Window;
import model.entity.Event;
import model.entity.EventStatus;
import model.entity.Role;
import view.IViewListener;
import view.dialog.EventFormDialog;
import view.util.ViewText;

/** The searchable list of events on the left, and the selected event on the right. */
class EventsPage extends HBox {

    private static final String ALL_STATUSES = "All statuses";

    private final Window window;
    private final IViewListener listener;

    private final ObservableList<Event> events = FXCollections.observableArrayList();
    private final FilteredList<Event> visibleEvents = new FilteredList<>(events);

    private final TextField searchField = new TextField();
    private final ComboBox<String> statusFilter = new ComboBox<>();
    private final ListView<Event> listView = new ListView<>(visibleEvents);
    private final Label emptyLabel = new Label();
    private final EventDetailsPane details;

    EventsPage(Window window, Role role, IViewListener listener) {
        this.window = window;
        this.listener = listener;
        this.details = new EventDetailsPane(window, role, listener);

        searchField.setPromptText("Search by title or ID");
        searchField.textProperty().addListener((obs, old, text) -> applyFilter());

        statusFilter.getItems().add(ALL_STATUSES);
        for (EventStatus status : EventStatus.values()) {
            statusFilter.getItems().add(ViewText.status(status));
        }
        statusFilter.setValue(ALL_STATUSES);
        statusFilter.setMinWidth(Region.USE_PREF_SIZE);
        statusFilter.valueProperty().addListener((obs, old, value) -> applyFilter());

        emptyLabel.getStyleClass().add("muted");
        emptyLabel.setWrapText(true);
        listView.setPlaceholder(emptyLabel);
        listView.setCellFactory(list -> new EventCell());
        listView.getSelectionModel().selectedItemProperty().addListener(
                (obs, old, selected) -> details.show(selected));
        VBox.setVgrow(listView, Priority.ALWAYS);

        HBox filters = new HBox(8, searchField, statusFilter);
        HBox.setHgrow(searchField, Priority.ALWAYS);

        VBox listSide = new VBox(14, buildHeader(role), filters, listView);
        listSide.getStyleClass().add("list-side");
        listSide.setMinWidth(430);
        listSide.setPrefWidth(480);

        HBox.setHgrow(details, Priority.ALWAYS);
        getChildren().addAll(listSide, details);
        updateEmptyText();
    }

    void setEvents(List<Event> newEvents) {
        Event selected = listView.getSelectionModel().getSelectedItem();

        events.setAll(newEvents);
        // the same Event objects come back with new values, and the list would not redraw them
        listView.refresh();

        // keep the same event open after a refresh
        Event toSelect = selected == null ? null : findEvent(selected.getId());
        select(toSelect);
        updateEmptyText();
    }

    /** Looks in all events, including the ones hidden by the search. Returns null if there is none. */
    Event findEvent(int eventId) {
        for (Event event : events) {
            if (event.getId() == eventId) {
                return event;
            }
        }
        return null;
    }

    private Node buildHeader(Role role) {
        Label title = new Label("Events");
        title.getStyleClass().add("page-title");
        Region space = new Region();
        HBox.setHgrow(space, Priority.ALWAYS);

        HBox header = new HBox(title, space);
        header.setAlignment(Pos.CENTER_LEFT);
        if (role == Role.EVENTMANAGER) {
            Button newEvent = new Button("New event");
            newEvent.getStyleClass().add("primary");
            newEvent.setOnAction(e -> new EventFormDialog(window, null).showAndWait().ifPresent(
                    form -> listener.onAddEvent(form.title(), form.date(), form.location(),
                            form.capacity(), form.hasWaitingList())));
            header.getChildren().add(newEvent);
        }
        return header;
    }

    private void applyFilter() {
        Event selected = listView.getSelectionModel().getSelectedItem();
        String search = searchField.getText().trim().toLowerCase(Locale.ROOT);
        String status = statusFilter.getValue();

        visibleEvents.setPredicate(event -> matches(event, search)
                && (status.equals(ALL_STATUSES) || status.equals(ViewText.status(event.getStatus()))));

        select(selected);
        updateEmptyText();
    }

    private static boolean matches(Event event, String search) {
        return search.isEmpty()
                || event.getTitle().toLowerCase(Locale.ROOT).contains(search)
                || String.valueOf(event.getId()).equals(search);
    }

    /** Selects this event, or the first visible one when it is null or hidden. */
    private void select(Event event) {
        if (event != null && visibleEvents.contains(event)) {
            listView.getSelectionModel().select(event);
        } else if (visibleEvents.isEmpty()) {
            listView.getSelectionModel().clearSelection();
        } else {
            listView.getSelectionModel().selectFirst();
        }
        // the selection may be the same object as before, with new values
        details.show(listView.getSelectionModel().getSelectedItem());
    }

    private void updateEmptyText() {
        emptyLabel.setText(events.isEmpty()
                ? "There are no events yet."
                : "No events match your search.");
    }
}
