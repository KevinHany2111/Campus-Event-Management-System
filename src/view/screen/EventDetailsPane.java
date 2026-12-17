package view.screen;

import javafx.geometry.Pos;
import javafx.geometry.VPos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Window;
import model.entity.Event;
import model.entity.EventStatus;
import model.entity.Role;
import view.IViewListener;
import view.dialog.EventFormDialog;
import view.dialog.MessageDialogs;
import view.util.ViewText;

/**
 * The selected event, drawn as an admission ticket, with the actions the user's role allows.
 *
 * The buttons are not disabled for full, finished or cancelled events: the model owns those
 * rules, and it answers a wrong request with a message that explains the reason.
 */
class EventDetailsPane extends StackPane {

    private final Window window;
    private final Role role;
    private final IViewListener listener;

    EventDetailsPane(Window window, Role role, IViewListener listener) {
        this.window = window;
        this.role = role;
        this.listener = listener;
        getStyleClass().add("details-side");
        setMinWidth(0);
    }

    /** event is null when nothing is selected. */
    void show(Event event) {
        if (event == null) {
            getChildren().clear();
            return;
        }

        VBox ticket = new VBox(buildHead(event), buildBody(event));
        ticket.getStyleClass().add("ticket");
        ticket.setMaxWidth(560);
        ticket.setMaxHeight(Region.USE_PREF_SIZE);

        StackPane holder = new StackPane(ticket);
        holder.setAlignment(Pos.TOP_CENTER);
        ScrollPane scroll = new ScrollPane(holder);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        getChildren().setAll(scroll);
    }

    private Node buildHead(Event event) {
        Label status = new Label(ViewText.status(event.getStatus()));
        status.getStyleClass().add("ticket-status");
        Label title = new Label(event.getTitle());
        title.getStyleClass().add("ticket-title");
        title.setWrapText(true);
        title.setMinHeight(Region.USE_PREF_SIZE);

        VBox head = new VBox(6, status, title);
        head.getStyleClass().addAll("ticket-head", ViewText.statusStyle(event.getStatus()));
        return head;
    }

    private Node buildBody(Event event) {
        GridPane facts = new GridPane();
        facts.setHgap(24);
        facts.setVgap(10);
        addFact(facts, 0, "Date", ViewText.longDate(event.getDate()));
        addFact(facts, 1, "Location", event.getLocation());
        addFact(facts, 2, "Waiting list", event.hasWaitingList() ? "Yes, when full" : "No");
        addFact(facts, 3, "Event ID", String.valueOf(event.getId()));

        Label seats = new Label(String.valueOf(event.getAvailableSeats()));
        seats.getStyleClass().add("seat-number");
        Label seatsText = new Label("of " + event.getCapacity() + " seats available");
        seatsText.getStyleClass().add("muted");
        ProgressBar taken = new ProgressBar(ViewText.takenShare(event));
        taken.setMaxWidth(Double.MAX_VALUE);
        taken.setAccessibleText(ViewText.seats(event));
        VBox seatBox = new VBox(4, seats, seatsText, taken);

        // the perforated line of the ticket
        Region tear = new Region();
        tear.getStyleClass().add("ticket-tear");

        FlowPane actions = new FlowPane(10, 10);
        if (role == Role.EVENTMANAGER) {
            addManagerActions(actions, event);
        } else {
            addParticipantActions(actions, event);
        }

        VBox body = new VBox(20, facts, seatBox, tear, actions);
        body.getStyleClass().add("ticket-body");
        return body;
    }

    private void addFact(GridPane grid, int row, String name, String value) {
        Label nameLabel = new Label(name);
        nameLabel.getStyleClass().add("muted");
        nameLabel.setMinWidth(Region.USE_PREF_SIZE);
        Label valueLabel = new Label(value);
        valueLabel.setWrapText(true);
        valueLabel.setMinHeight(Region.USE_PREF_SIZE);
        GridPane.setValignment(nameLabel, VPos.TOP);
        grid.addRow(row, nameLabel, valueLabel);
    }

    private void addParticipantActions(FlowPane actions, Event event) {
        boolean waitingOnly = event.getStatus() == EventStatus.FULLY_BOOKED && event.hasWaitingList();

        Button register = new Button(waitingOnly ? "Join waiting list" : "Register");
        register.getStyleClass().add("primary");
        register.setOnAction(e -> listener.onRegister(event.getId()));

        Button unregister = new Button("Unregister");
        unregister.setOnAction(e -> {
            if (MessageDialogs.confirm(window, "Unregister from " + event.getTitle() + "?",
                    "You give up your seat or your place on the waiting list. "
                    + "If people are waiting, your seat goes to the first of them.",
                    "Unregister", "Keep my place")) {
                listener.onUnregister(event.getId());
            }
        });
        actions.getChildren().addAll(register, unregister);
    }

    private void addManagerActions(FlowPane actions, Event event) {
        Button participants = new Button("Participants");
        participants.getStyleClass().add("primary");
        participants.setOnAction(e -> listener.onViewParticipants(event.getId()));

        Button edit = new Button("Edit");
        edit.setOnAction(e -> new EventFormDialog(window, event).showAndWait().ifPresent(
                form -> listener.onUpdateEvent(event.getId(), form.title(), form.date(),
                        form.location(), form.status())));

        Button cancel = new Button("Cancel event");
        cancel.getStyleClass().add("danger-text");
        cancel.setOnAction(e -> {
            if (MessageDialogs.confirm(window, "Cancel " + event.getTitle() + "?",
                    "Everyone registered or waiting is notified. A cancelled event cannot be reopened.",
                    "Cancel event", "Keep event")) {
                listener.onCancelEvent(event.getId());
            }
        });
        actions.getChildren().addAll(participants, edit, cancel);
    }
}
