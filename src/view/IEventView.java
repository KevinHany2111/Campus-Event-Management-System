package view;

import java.util.List;
import model.entity.Event;
import model.entity.Notification;
import model.entity.Person;

/**
 * MVC: what the Controller can ask the View to do.
 *
 * The GUI is event-driven, so nothing here waits for input or returns what the user typed.
 * The Controller registers itself once with setListener(), and the View calls it back
 * through IViewListener whenever the user clicks something.
 *
 * All methods must be called on the JavaFX application thread. Listener callbacks already
 * run on that thread, so a Controller that only reacts to callbacks is always safe.
 */
public interface IEventView {

    /** Registers the object that handles user actions. Call this before showing any screen. */
    void setListener(IViewListener listener);

    /** Opens the window (if needed) on a cleared log in / sign up screen. Also used after log out. */
    void showAuthScreen();

    /**
     * Opens the main screen for the logged-in user. The menus and buttons depend on the user's role.
     * Follow it with displayEvents(...) to fill the first page.
     */
    void showMainScreen(Person user);

    /**
     * Shows the events page with these events. Call it again after any change to refresh it:
     * the search text, the filter and the selected event are kept.
     */
    void displayEvents(List<Event> events);

    /** Shows the participants page of one event. The event must be in the last displayEvents(...) list. */
    void displayParticipants(int eventId, List<Person> participants);

    /** Shows the notifications page, in the order given (oldest first). */
    void displayNotifications(List<Notification> notifications);

    /** Shows a short success message that disappears by itself. */
    void showMessage(String message);

    /** Shows why an action was rejected. */
    void showError(String error);
}
