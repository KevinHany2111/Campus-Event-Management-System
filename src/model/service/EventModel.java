package model.service;

import java.util.ArrayList;
import java.util.List;

import model.entity.Event;
import model.entity.EventStatus;
import model.entity.Person;
import model.observer.EventObserver;
import model.observer.EventSubject;
import model.persistence.JsonHandler;

//event catalog; also a Subject that announces updates and cancellations
public class EventModel implements EventSubject {

    // handles saving and loading Event objects from JSON files "the data access layer"
    // final means the reference to the JsonHandler cannot be reassigned after initialization
    private final JsonHandler<Event> jsonHandler;

    // stores all events currently managed by the model
    private final List<Event> events;

    // stores all observers that are interested in receiving event notifications
    // initialized with an empty ArrayList
    private final List<EventObserver> observers = new ArrayList<>();

    // constructor used to initialize the EventModel
    public EventModel(JsonHandler<Event> jsonHandler) {

        // store the JsonHandler object received from outside
        this.jsonHandler = jsonHandler;

        // load all previously saved events from JSON
        // create a new ArrayList containing the loaded events so the model can manage them
        this.events = new ArrayList<>(jsonHandler.loadAll());
    }

    // creates a new event and adds it to the event catalog
    public Event createEvent(String title, String date, String location,
                             int capacity, boolean hasWaitingList) {

        // validate the required text fields before creating the event
        // isBlank checks for null values or strings containing only spaces
        if (isBlank(title) || isBlank(date) || isBlank(location)) {
            throw new IllegalArgumentException("Title, date or location is required.");
        }

        // make sure the event capacity is greater than zero
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be greater than zero.");
        }

        // create a new Event using the next available ID
        // trim removes unnecessary spaces from the beginning and end of each text field
        Event event = new Event(Event.nextId(), title.trim(), date.trim(),
                location.trim(), capacity, hasWaitingList);

        // add the newly created event to the model's events list
        events.add(event);

        // save the updated events list to JSON to preserve the new event
        saveChanges();

        // return the created event so the calling code can use it
        return event;
    }

    // a blank field or a null status means keep the current value
    // updates an existing event and optionally changes its status
    public void updateEvent(int eventId, String title, String date, String location,
                            EventStatus newStatus, List<Person> notifyUsers) {

        // find the event using its ID or throw an exception if it does not exist
        Event event = requireEvent(eventId);

        // if no new status was provided, keep the current status
        // otherwise use the new status received from the caller
        EventStatus status = newStatus == null ? event.getStatus() : newStatus;

        // check everything before changing anything
        // this prevents applying an invalid status change
        validateStatusChange(event, status);

        // update the event details
        // if a field is null or blank, keep its old value
        // otherwise trim the new value and use it
        event.updateDetails(
                isBlank(title) ? event.getTitle() : title.trim(),
                isBlank(date) ? event.getDate() : date.trim(),
                isBlank(location) ? event.getLocation() : location.trim());

        // if the requested status is CANCELLED, delegate cancellation to the Event
        if (status == EventStatus.CANCELLED) {
            event.cancel();

            // if the requested status is FINISHED, delegate finishing to the Event
        } else if (status == EventStatus.FINISHED) {
            event.finish();
        }

        // save all changes after updating the event
        saveChanges();

        // notify observers about the updated event
        // build a message containing the event's latest title, date, location and status
        notifyObservers(event, notifyUsers, "Event \"" + event.getTitle()
                + "\" was updated. Date: " + event.getDate()
                + ", location: " + event.getLocation()
                + ", status: " + event.getStatus() + ".");
    }

    // cancels an event using its ID
    public void cancelEvent(int eventId, List<Person> notifyUsers) {

        // find the event or throw an exception if the ID does not exist
        Event event = requireEvent(eventId);

        // delegate the cancellation operation to the Event's current state
        event.cancel();

        // save the updated event information
        saveChanges();

        // notify observers that the event has been cancelled
        notifyObservers(event, notifyUsers,
                "Event \"" + event.getTitle() + "\" has been cancelled.");
    }

    // searches for an event using its ID
    // returns null if no event with the given ID exists
    public Event findById(int eventId) {

        // loop through all events stored in the catalog
        for (Event event : events) {

            // compare the current event ID with the requested ID
            if (event.getId() == eventId) {

                // return the matching event immediately
                return event;
            }
        }

        // no matching event was found
        return null;
    }

    // returns all events managed by the model
    public List<Event> getAllEvents() {

        // return a new ArrayList instead of exposing the original internal list
        // this prevents external code from directly adding or removing events from the model's list
        return new ArrayList<>(events);
    }

    // matches the exact ID or part of the title, date or location
    public List<Event> searchEvents(String keyword) {

        // if the keyword is null or empty, return all events
        if (isBlank(keyword)) {
            return getAllEvents();
        }

        // remove unnecessary spaces and convert the keyword to lowercase
        // lowercase comparison makes the search case-insensitive
        String key = keyword.trim().toLowerCase();

        // create an empty list to store matching events
        List<Event> matches = new ArrayList<>();

        // loop through all events and check whether each one matches the keyword
        for (Event event : events) {

            // check whether the keyword matches the event ID exactly
            // or appears anywhere inside the title, date or location
            if (String.valueOf(event.getId()).equals(key)
                    || event.getTitle().toLowerCase().contains(key)
                    || event.getDate().toLowerCase().contains(key)
                    || event.getLocation().toLowerCase().contains(key)) {

                // add the event to the result list if any condition matches
                matches.add(event);
            }
        }

        // return all matching events
        return matches;
    }

    // saves the current events list using the JsonHandler
    public void saveChanges() {

        // delegate the saving process to JsonHandler
        jsonHandler.saveAll(events);
    }

    // ---- Observer Pattern ----

    // attaches a new observer to the subject
    @Override
    public void attach(EventObserver observer) {

        // make sure the observer is not null and has not already been registered
        // contains prevents adding the same observer more than once
        if (observer != null && !observers.contains(observer)) {

            // add the observer to the list
            observers.add(observer);
        }
    }

    // removes an observer from the subject
    @Override
    public void detach(EventObserver observer) {

        // remove the observer from the list if it exists
        observers.remove(observer);
    }

    // notifies all registered observers about an event update or cancellation
    @Override
    public void notifyObservers(Event event, List<Person> recipients, String message) {

        // if there are no recipients, there is no need to send notifications
        if (recipients == null || recipients.isEmpty()) {
            return;
        }

        // loop through all registered observers
        for (EventObserver observer : observers) {

            // call update on each observer
            // pass the event, intended recipients and notification message
            observer.update(event, recipients, message);
        }
    }

    // helper method used to find an event or reject an invalid ID
    private Event requireEvent(int eventId) {

        // search for the event using its ID
        Event event = findById(eventId);

        // if no event was found, throw an exception
        if (event == null) {
            throw new IllegalArgumentException("No event found with ID " + eventId + ".");
        }

        // return the event if it exists
        return event;
    }

    // available and fully booked statuses must agree with the actual seat count
    private void validateStatusChange(Event event, EventStatus status) {

        // if the event is already finished or cancelled, stop validation here
        // updateDetails() will delegate to the current state, which will reject the operation
        if (event.getStatus() == EventStatus.FINISHED
                || event.getStatus() == EventStatus.CANCELLED) {
            return;
        }

        // determine whether all seats are currently occupied
        boolean full = event.getAvailableSeats() == 0;

        // check if the requested status contradicts the actual number of available seats
        // AVAILABLE is invalid when there are no free seats
        // FULLY_BOOKED is invalid when at least one seat is still free
        if ((status == EventStatus.AVAILABLE && full)
                || (status == EventStatus.FULLY_BOOKED && !full)) {

            // reject the status change because it does not match the seat count
            throw new IllegalArgumentException(
                    "Status " + status + " does not match the number of available seats.");
        }
    }

    // helper method used to check whether a string is null, empty or contains only spaces
    private static boolean isBlank(String text) {

        // return true if the text is null or if removing surrounding spaces leaves an empty string
        return text == null || text.trim().isEmpty();
    }
}


