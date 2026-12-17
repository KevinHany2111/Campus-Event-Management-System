package model.facade;

import java.util.ArrayList;
import java.util.List;

import model.entity.Notification;

import model.entity.Event;
import model.entity.EventStatus;
import model.entity.Person;
import model.entity.Role;
import model.observer.EventObserver;
import model.observer.ParticipantNotificationObserver;
import model.persistence.AccountJsonHandler;
import model.persistence.EventJsonHandler;
import model.persistence.RegistrationJsonHandler;
import model.service.EventModel;
import model.service.PersonModel;
import model.service.RegistrationModel;
import model.strategy.RegistrationStrategy;
import model.strategy.StaffRegistrationStrategy;
import model.strategy.StudentRegistrationStrategy;

/**
 * Facade pattern: the single entry point the Controller uses to reach the model layer.
 *
 * The controller only calls the high-level operations here (signUp, registerForEvent, cancelEvent...).
 * The facade coordinates PersonModel, EventModel and RegistrationModel behind the scenes,
 * so the controller never has to know about the models, the JSON files, the strategies
 * or the observers.
 *
 * Responsibilities of this class:
 *  - wiring the three models and attaching the notification observer
 *  - choosing the registration strategy (Student / Staff) from the participant's role
 *  - enforcing that manager-only operations are called by an Event Manager
 *  - saving Events.json after operations that change an event's seats or status
 */
public class CampusEventFacade
{
    // the three models of the subsystem that this facade coordinates
    private PersonModel personModel;
    private EventModel eventModel;
    private RegistrationModel registrationModel;

    // default locations of the three JSON files (used only by the no-arg constructor)
    private static final String ACCOUNTS_FILE      = "data/Accounts.json";
    private static final String EVENTS_FILE        = "data/Events.json";
    private static final String REGISTRATIONS_FILE = "data/Registrations.json";

    // main constructor: receives ready-made models, so tests can pass their own
    // the observer is attached last, after the fields are assigned,
    // because the observer needs personModel to be non-null
    public CampusEventFacade(PersonModel personModel, EventModel eventModel, RegistrationModel registrationModel)
    {
        this.personModel = personModel;
        this.eventModel = eventModel;
        this.registrationModel = registrationModel;

        initializeObservers();
    }

    // default constructor: builds the standard setup (JSON handlers + models)
    // then delegates to the main constructor so the observer is wired exactly once
    public CampusEventFacade()
    {
        this(
            new PersonModel(new AccountJsonHandler(ACCOUNTS_FILE)),
            new EventModel(new EventJsonHandler(EVENTS_FILE)),
            new RegistrationModel(new RegistrationJsonHandler(REGISTRATIONS_FILE))
        );
    }

    // ------------------------------------------------------------
    // private helpers
    // ------------------------------------------------------------

    // Strategy pattern: picks the registration policy that matches the participant's role
    // Student -> max 3 active registrations, Staff -> max 10 and different waiting list priority
    // this is the only place that checks the role, so RegistrationModel never has to
    private RegistrationStrategy resolveStrategy(Role role)
    {
        if(role == Role.STUDENT)
        {
            return new StudentRegistrationStrategy();
        }
        else if(role == Role.STAFFMEMBER)
        {
            return new StaffRegistrationStrategy();
        }

        // event managers (or a null role) do not register under a policy
        throw new IllegalArgumentException("Invalid Role Registration");
    }

    // Observer pattern: connects the notification observer to both subjects
    // one observer is shared, it receives the list of recipients each time something happens
    // without this the models would announce changes to nobody and no notification would be saved
    private void initializeObservers()
    {
        EventObserver observer = new ParticipantNotificationObserver(personModel);

        eventModel.attach(observer);          // event updated / cancelled
        registrationModel.attach(observer);   // registered / waitlisted / unregistered / promoted
    }

    // guard for manager-only operations: does nothing if the caller is an Event Manager,
    // otherwise throws, so it must be the first line of every manager method
    private void ensureManagerRole(Person caller)
    {
        if(caller == null || caller.getRole() != Role.EVENTMANAGER)
        {
            throw new IllegalArgumentException("Only an Event Manager can perform this action.");
        }
    }

    // ------------------------------------------------------------
    // accounts and browsing (any user)
    // ------------------------------------------------------------

    // creates a new account, the model rejects duplicate emails and creates the right
    // Person type (Student / StaffMember / EventManager) from the role
    // extraInfo is the faculty id for a student or the title for a staff member
    public Person signUp(String name, String email, String password, Role role, String extraInfo)
    {
        return personModel.createAccount(name, email, password, role, extraInfo);
    }

    // checks the credentials and returns the matching account
    public Person login(String email, String password)
    {
        return personModel.authenticate(email, password);
    }

    // returns every event so the view can list them with their available seats
    public List<Event> getAllEvents()
    {
        return eventModel.getAllEvents();
    }

    // ------------------------------------------------------------
    // student / staff operations
    // ------------------------------------------------------------

    // registers the caller for an event and returns a message to show to the user
    // the seat counter is NOT changed here, the event's state does that inside register()
    // if the event is full and has a waiting list, the caller is waitlisted instead of rejected
    public String registerForEvent(Person caller, int eventId)
    {
        Event event = eventModel.findById(eventId);
        if(event == null)
        {
            throw new IllegalArgumentException("Event not found: " + eventId);
        }

        if(caller == null)
        {
            throw new IllegalArgumentException("User not found.");
        }

        // choose the policy by the caller's role, then let the model apply it
        // a null custom message makes the model send its default notification
        registrationModel.setStrategy(resolveStrategy(caller.getRole()));
        boolean confirmed = registrationModel.register(caller, event, personModel, null);

        // the registration model only saves Registrations.json
        // the seat count / status changed too, so Events.json must be saved here
        eventModel.saveChanges();

        // true = a seat was confirmed, false = the caller was put on the waiting list
        if(confirmed)
        {
            return "You are registered for '" + event.getTitle() + "'.";
        }
        return "Event is full. You were added to the waiting list for '" + event.getTitle() + "'.";
    }

    // removes the caller's registration (or waiting list entry) and returns a message
    // if the caller held a confirmed seat and someone was waiting, that person is promoted
    // automatically by the model, which also notifies them
    // no strategy is needed here because unregistering has no role-based rules
    public String unregisterFromEvent(Person caller, int eventId)
    {
        Event event = eventModel.findById(eventId);
        if(event == null)
        {
            throw new IllegalArgumentException("Event not found: " + eventId);
        }

        if(caller == null)
        {
            throw new IllegalArgumentException("User not found.");
        }

        // returns the promoted person, or null if nobody was promoted
        // (no one waiting, or the caller was only on the waiting list)
        Person promoted = registrationModel.unregister(caller, event, personModel, null);

        // the seat was released, so save the updated event
        eventModel.saveChanges();

        if(promoted != null)
        {
            return "You have unregistered from '" + event.getTitle() + "'. "
                    + promoted.getName() + " was promoted from the waiting list.";
        }
        return "You have unregistered from '" + event.getTitle() + "'.";
    }

    // returns the caller's notifications in the order they were received
    public List<Notification> getNotifications(Person caller)
    {
        if(caller == null)
        {
            throw new IllegalArgumentException("User not found.");
        }

        return caller.getNotifications();
    }

    // ------------------------------------------------------------
    // event manager operations (every one starts with ensureManagerRole)
    // ------------------------------------------------------------

    // returns the confirmed participants of an event
    // waitlisted people are not included, they are not registered yet
    public List<Person> getRegisteredParticipants(Person caller, int eventId)
    {
        ensureManagerRole(caller);

        // the registration model returns an empty list for an unknown id,
        // so the event is checked here to report a clear error instead
        if(eventModel.findById(eventId) == null)
        {
            throw new IllegalArgumentException("Event not found: " + eventId);
        }

        return registrationModel.getConfirmedParticipants(eventId, personModel);
    }

    // creates a new event and returns it, the caller needs the generated id to show it
    // the model validates the fields and saves Events.json
    public Event addEvent(Person caller, String title, String date, String location, int capacity, boolean hasWaitingList)
    {
        ensureManagerRole(caller);

        Event addedEvent = eventModel.createEvent(title, date, location, capacity, hasWaitingList);
        return addedEvent;
    }

    // updates an event's details and/or status
    // everyone affected (confirmed + waitlisted) is notified, the list is built before the update
    public void updateEvent(Person caller, int eventId, String title, String date, String location, EventStatus newStatus)
    {
        ensureManagerRole(caller);

        // a person is either confirmed or waitlisted, never both, so there are no duplicates
        List<Person> notifyList = new ArrayList<>(registrationModel.getConfirmedParticipants(eventId, personModel));
        notifyList.addAll(registrationModel.getWaitlistedParticipants(eventId, personModel));

        eventModel.updateEvent(eventId, title, date, location, newStatus, notifyList);
    }

    // cancels an event and notifies everyone affected (confirmed + waitlisted)
    public void cancelEvent(Person caller, int eventId)
    {
        ensureManagerRole(caller);

        List<Person> notifyList = new ArrayList<>(registrationModel.getConfirmedParticipants(eventId, personModel));
        notifyList.addAll(registrationModel.getWaitlistedParticipants(eventId, personModel));

        eventModel.cancelEvent(eventId, notifyList);
    }

    // the manager registers another user (target) for an event
    // the strategy follows the target's role, not the manager's
    // message is the manager's custom text, it is sent to the target in the notification
    public void managerRegisterParticipant(Person caller, int eventId, int targetUserId, String message)
    {
        ensureManagerRole(caller);

        Event event = eventModel.findById(eventId);
        if(event == null)
        {
            throw new IllegalArgumentException("Event not found: " + eventId);
        }

        Person target = personModel.findById(targetUserId);
        if(target == null)
        {
            throw new IllegalArgumentException("User not found: " + targetUserId);
        }

        registrationModel.setStrategy(resolveStrategy(target.getRole()));
        registrationModel.register(target, event, personModel, message);

        // save the changed seat count / status
        eventModel.saveChanges();
    }

    // the manager removes another user (target) from an event or its waiting list
    // the freed seat may promote the first waitlisted user, same as a normal unregister
    public void managerUnregisterParticipant(Person caller, int eventId, int targetUserId, String message)
    {
        ensureManagerRole(caller);

        Event event = eventModel.findById(eventId);
        if(event == null)
        {
            throw new IllegalArgumentException("Event not found: " + eventId);
        }

        Person target = personModel.findById(targetUserId);
        if(target == null)
        {
            throw new IllegalArgumentException("User not found: " + targetUserId);
        }

        registrationModel.unregister(target, event, personModel, message);

        // save the changed seat count / status
        eventModel.saveChanges();
    }
}
