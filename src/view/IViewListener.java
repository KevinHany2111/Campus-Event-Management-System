package view;

import model.entity.EventStatus;
import model.entity.Role;

/**
 * MVC: what the View reports to the Controller. The Controller implements this interface.
 *
 * Each method is one user action. The View only collects the input: it never calls the
 * facade and never decides whether an action is allowed.
 */
public interface IViewListener {

    // ---- Account ----

    /** extraInfo is the faculty ID for a student, the job title for staff, and empty for a manager. */
    void onSignUp(String name, String email, String password, Role role, String extraInfo);

    void onLogin(String email, String password);

    void onLogout();

    // ---- Navigation: the Controller answers with the matching display...() call ----

    void onViewEvents();

    void onViewNotifications();

    void onViewParticipants(int eventId);

    // ---- Student / staff ----

    void onRegister(int eventId);

    void onUnregister(int eventId);

    // ---- Event manager ----

    void onAddEvent(String title, String date, String location, int capacity, boolean hasWaitingList);

    /** newStatus is null when the manager keeps the current status. */
    void onUpdateEvent(int eventId, String title, String date, String location, EventStatus newStatus);

    void onCancelEvent(int eventId);

    /** message is empty when the manager did not write one. */
    void onManagerRegister(int eventId, int targetUserId, String message);

    /** message is empty when the manager did not write one. */
    void onManagerUnregister(int eventId, int targetUserId, String message);
}
