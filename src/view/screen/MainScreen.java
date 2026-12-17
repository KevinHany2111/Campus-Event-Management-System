package view.screen;

import java.util.List;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Window;
import model.entity.Event;
import model.entity.Notification;
import model.entity.Person;
import model.entity.Role;
import view.IViewListener;
import view.util.ViewText;

/** The screen after log in: a bar with navigation on top, and the current page below it. */
public class MainScreen extends BorderPane {

    private final Button eventsButton = new Button("Events");
    private final Button notificationsButton = new Button("Notifications");

    private final EventsPage eventsPage;
    private final ParticipantsPage participantsPage;
    private final NotificationsPage notificationsPage = new NotificationsPage();

    public MainScreen(Window window, Person user, IViewListener listener) {
        eventsPage = new EventsPage(window, user.getRole(), listener);
        participantsPage = new ParticipantsPage(window, listener);

        setTop(buildBar(user, listener));
        openPage(eventsPage, eventsButton);
    }

    public void showEvents(List<Event> events) {
        eventsPage.setEvents(events);
        openPage(eventsPage, eventsButton);
    }

    public void showParticipants(int eventId, List<Person> participants) {
        Event event = eventsPage.findEvent(eventId);
        if (event == null) {
            throw new IllegalArgumentException(
                    "Event " + eventId + " was not in the last displayEvents() list.");
        }
        participantsPage.show(event, participants);
        openPage(participantsPage, eventsButton);
    }

    public void showNotifications(List<Notification> notifications) {
        notificationsPage.show(notifications);
        openPage(notificationsPage, notificationsButton);
    }

    private Node buildBar(Person user, IViewListener listener) {
        Label appName = new Label("Campus Events");
        appName.getStyleClass().add("app-name");

        // the page changes when the Controller answers with a display...() call
        eventsButton.setOnAction(e -> listener.onViewEvents());
        notificationsButton.setOnAction(e -> listener.onViewNotifications());

        HBox navigation = new HBox(4, eventsButton);
        // only students and staff receive notifications
        if (user.getRole() != Role.EVENTMANAGER) {
            navigation.getChildren().add(notificationsButton);
        }
        navigation.setAlignment(Pos.CENTER_LEFT);

        Region space = new Region();
        HBox.setHgrow(space, Priority.ALWAYS);

        // a manager needs the user ID to register someone, so every user can see their own
        Label name = new Label(user.getName());
        name.getStyleClass().add("user-name");
        Label details = new Label(ViewText.role(user.getRole()) + ", ID " + user.getId());
        details.getStyleClass().add("user-details");
        VBox userBox = new VBox(name, details);
        userBox.setAlignment(Pos.CENTER_RIGHT);

        Button logout = new Button("Log out");
        logout.setOnAction(e -> listener.onLogout());

        HBox bar = new HBox(20, appName, navigation, space, userBox, logout);
        bar.getStyleClass().add("top-bar");
        bar.setAlignment(Pos.CENTER_LEFT);
        return bar;
    }

    private void openPage(Node page, Button button) {
        setCenter(page);
        eventsButton.getStyleClass().remove("current");
        notificationsButton.getStyleClass().remove("current");
        button.getStyleClass().add("current");
    }
}
