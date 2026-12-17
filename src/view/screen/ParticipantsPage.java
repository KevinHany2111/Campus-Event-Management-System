package view.screen;

import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Window;
import model.entity.Event;
import model.entity.Person;
import view.IViewListener;
import view.dialog.ParticipantDialog;
import view.util.ViewText;

/** For managers: the registered participants of one event, with search and manual changes. */
class ParticipantsPage extends VBox {

    private final ObservableList<Person> people = FXCollections.observableArrayList();
    private final FilteredList<Person> visiblePeople = new FilteredList<>(people);

    private final Label title = new Label();
    private final Label summary = new Label();
    private final TextField searchField = new TextField();
    private final TableView<Person> table = new TableView<>();
    private final Label emptyLabel = new Label();

    private Event event;

    ParticipantsPage(Window window, IViewListener listener) {
        super(16);
        getStyleClass().add("page");

        Button back = new Button("Back to events");
        back.setOnAction(e -> listener.onViewEvents());

        title.getStyleClass().add("page-title");
        title.setWrapText(true);
        title.setMinHeight(Region.USE_PREF_SIZE);
        summary.getStyleClass().add("muted");

        searchField.setPromptText("Search by name, email, role or ID");
        searchField.setPrefWidth(320);
        searchField.textProperty().addListener((obs, old, text) -> applySearch());

        Button register = new Button("Register a user");
        register.getStyleClass().add("primary");
        register.setOnAction(e -> ParticipantDialog.toRegister(window, event).showAndWait().ifPresent(
                form -> listener.onManagerRegister(event.getId(), form.userId(), form.message())));

        // also works without a selected row, for someone on the waiting list
        Button unregister = new Button("Unregister a user");
        unregister.setOnAction(e -> {
            Person selected = table.getSelectionModel().getSelectedItem();
            ParticipantDialog.toUnregister(window, event, selected).showAndWait().ifPresent(
                    form -> listener.onManagerUnregister(event.getId(), form.userId(), form.message()));
        });

        Region space = new Region();
        HBox.setHgrow(space, Priority.ALWAYS);
        HBox tools = new HBox(10, searchField, space, unregister, register);
        tools.setAlignment(Pos.CENTER_LEFT);

        buildTable();
        getChildren().addAll(back, new VBox(2, title, summary), tools, table);
    }

    void show(Event event, List<Person> participants) {
        // a search typed for one event makes no sense for another
        if (this.event == null || this.event.getId() != event.getId()) {
            searchField.clear();
        }
        this.event = event;

        title.setText(event.getTitle());
        summary.setText(participants.size() + " registered, " + ViewText.seats(event)
                + ", " + ViewText.status(event.getStatus()).toLowerCase(Locale.ROOT));
        people.setAll(participants);
        table.getSelectionModel().clearSelection();
        updateEmptyText();
    }

    private void buildTable() {
        table.getColumns().add(column("ID", 70, Person::getId));
        table.getColumns().add(column("Name", 240, Person::getName));
        table.getColumns().add(column("Email", 280, Person::getEmail));
        table.getColumns().add(column("Role", 140, person -> ViewText.role(person.getRole())));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        SortedList<Person> sorted = new SortedList<>(visiblePeople);
        sorted.comparatorProperty().bind(table.comparatorProperty());
        table.setItems(sorted);

        emptyLabel.getStyleClass().add("muted");
        table.setPlaceholder(emptyLabel);
        VBox.setVgrow(table, Priority.ALWAYS);
    }

    private static <V> TableColumn<Person, V> column(String name, double width, Function<Person, V> value) {
        TableColumn<Person, V> column = new TableColumn<>(name);
        column.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(value.apply(cell.getValue())));
        column.setPrefWidth(width);
        return column;
    }

    private void applySearch() {
        String search = searchField.getText().trim().toLowerCase(Locale.ROOT);
        visiblePeople.setPredicate(person -> search.isEmpty()
                || person.getName().toLowerCase(Locale.ROOT).contains(search)
                || person.getEmail().toLowerCase(Locale.ROOT).contains(search)
                || ViewText.role(person.getRole()).toLowerCase(Locale.ROOT).contains(search)
                || String.valueOf(person.getId()).equals(search));
        updateEmptyText();
    }

    private void updateEmptyText() {
        emptyLabel.setText(people.isEmpty()
                ? "Nobody is registered for this event yet."
                : "No participants match your search.");
    }
}
