package model.entity;

import model.state.AvailableState;
import model.state.CancelledState;
import model.state.EventState;
import model.state.FinishedState;
import model.state.FullyBookedState;

// domain entity and State Pattern context
// represents an event and manages its data seats and current state
// the event delegates statedependent operations to its current state instead of implementing all behaviours itself
public class Event {

    // static counter shared between all Event objects
    // used to generate unique IDs for newly created events
    private static int idCounter = 0;

    // final means these values can only be assigned once during object initialization
    // the event ID cannot be changed after creation
    private final int id;

    // other event details can be updated after creation, so they are not final
    private String title;
    private String date;
    private String location;

    // the total number of seats in the event
    private int capacity;

    // stores how many seats are currently available
    // this value changes whenever a participant registers or releases a seat
    private int availableSeats;

    // indicates whether participants can join a waiting list when all seats are booked
    // final because this option is fixed once the event is created
    private final boolean hasWaitingList;

    // stores the current event status such as AVAILABLE or FULLY_BOOKED
    // just an enumeration value stores state name not the full state object
    // info about the event just a simple view
    private EventStatus status;

    // reference to the current state object
    // the state object determines which operations are allowed and how they behave
    // controls the event's behaviour based on its current state
    // the one that controls the state of the event and delegates operations to the current state object
    private EventState currentState;

    // constructor used to create a new event with its initial information
    public Event(int id, String title, String date, String location,
                 int capacity, boolean hasWaitingList) {

        // a brand new event has no registrations, so availableSeats starts equal to capacity
        // this(...) calls the constructor below so the validation is written only once
        this(id, title, date, location, capacity, capacity, hasWaitingList);
    }

    // constructor used when loading an event from JSON, where availableSeats was saved
    public Event(int id, String title, String date, String location,
                 int capacity, int availableSeats, boolean hasWaitingList) {

        // validate the capacity to make sure the event has at least one seat
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be greater than zero.");
        }

        // make sure the saved available seats value is between 0 and the capacity
        if (availableSeats < 0 || availableSeats > capacity) {
            throw new IllegalArgumentException("Available seats must be between 0 and capacity.");
        }

        // initialize the event attributes using the values received from the constructor
        this.id = id;
        this.title = title;
        this.date = date;
        this.location = location;
        this.capacity = capacity;

        // initially all seats are available because no participants have registered yet
        // when loading from JSON, this keeps the saved number of available seats
        this.availableSeats = availableSeats;

        // store whether the event supports a waiting list
        this.hasWaitingList = hasWaitingList;

        // every new event starts in AvailableState
        // setState also updates the status field based on the new state
        setState(new AvailableState());
    }

    // generates the next available ID for a new event
    public static int nextId() {

        // increment the shared counter first then return its new value
        // the ++ before the variable means pre-increment
        return ++idCounter;
    }

    // updates the ID counter based on the largest ID loaded from storage
    public static void updateIdCounter(int maxId) {

        // Math.max returns the larger value between the current counter and maxId
        // this prevents generating an ID that already belongs to an existing event
        idCounter = Math.max(idCounter, maxId);
    }

    // ---- Operations delegated to the current state ----

    // handles a participant's request to reserve a seat
    public boolean requestSeat() {

        // delegate the registration operation to the current state
        // the result depends on the current state
        // true means a seat was confirmed false means the participant should be waitlisted
        return currentState.onRegister(this);
    }

    // handles releasing a previously reserved seat
    public void releaseSeat(boolean promotedFromWaitlist) {

        // delegate the operation to the current state
        // pass this event object so the state can update its available seats or change its state
        currentState.onSeatReleased(this, promotedFromWaitlist);
    }

    // handles updating the event information
    public void updateDetails(String title, String date, String location) {

        // delegate the update operation to the current state
        // the current state decides whether updating the event is allowed
        currentState.onUpdate(this, title, date, location);
    }

    // handles cancelling the event
    public void cancel() {

        // delegate the cancellation operation to the current state
        // the state decides whether cancellation is allowed and may change the current state
        currentState.onCancel(this);
    }

    // handles finishing the event
    public void finish() {

        // delegate the finishing operation to the current state
        currentState.onFinish(this);
    }

    // ---- State management ----

    // changes the current state of the event
    public void setState(EventState state) {

        // replace the old state object with the new state object
        this.currentState = state;

        // synchronize the status field with the new state's status
        // getStatus is implemented by each concrete state class
        this.status = state.getStatus();
    }

    // returns the current state object
    public EventState getState() {
        return currentState;
    }

    // rebuilds the state object from the status field
    // used after loading event data from JSON because the state object itself is not stored directly
    public void syncStateFromStatus() {

        // check the saved status and create the corresponding state object
        switch (status) {

            // if the saved status is AVAILABLE, restore AvailableState
            case AVAILABLE:
                currentState = new AvailableState();
                break;

            // if the saved status is FULLY_BOOKED, restore FullyBookedState
            case FULLY_BOOKED:
                currentState = new FullyBookedState();
                break;

            // if the saved status is FINISHED, restore FinishedState
            case FINISHED:
                currentState = new FinishedState();
                break;

            // if the saved status is CANCELLED, restore CancelledState
            case CANCELLED:
                currentState = new CancelledState();
                break;
        }
    }

    // ---- Seats counter ----

    // decreases the number of available seats when a participant successfully registers
    public void decrementAvailableSeats() {

        // make sure there is at least one available seat before decreasing the counter
        if (availableSeats == 0) {
            throw new IllegalStateException("No seats are available.");
        }

        // decrease the available seats count by one
        availableSeats--;
    }

    // increases the number of available seats when a seat is released
    public void incrementAvailableSeats() {

        // make sure the available seats count does not exceed the total capacity
        if (availableSeats == capacity) {
            throw new IllegalStateException("All seats are already free.");
        }

        // increase the available seats count by one
        availableSeats++;
    }

    // ---- Getters and setters ----

    // returns the event ID
    public int getId() {
        return id;
    }

    // returns the event title
    public String getTitle() {
        return title;
    }

    // updates the event title
    public void setTitle(String title) {
        this.title = title;
    }

    // returns the event date
    public String getDate() {
        return date;
    }

    // updates the event date
    public void setDate(String date) {
        this.date = date;
    }

    // returns the event location
    public String getLocation() {
        return location;
    }

    // updates the event location
    public void setLocation(String location) {
        this.location = location;
    }

    // returns the total event capacity
    public int getCapacity() {
        return capacity;
    }

    // returns the current number of available seats
    public int getAvailableSeats() {
        return availableSeats;
    }

    // returns whether the event supports a waiting list
    public boolean hasWaitingList() {
        return hasWaitingList;
    }

    // returns the current event status
    public EventStatus getStatus() {
        return status;
    }

    // updates the event status
    public void setStatus(EventStatus status) {

        // update the status field first
        this.status = status;

        // rebuild the corresponding state object to keep both status and currentState synchronized
        syncStateFromStatus();
    }
}