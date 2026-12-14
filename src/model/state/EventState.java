package model.state;

import model.entity.Event;
import model.entity.EventStatus;

// state pattern: operation's behaviour depends on the event's current status
// each state is a class that implements this interface and defines how the event behaves in that specific state
public interface EventState {

    // handles participant registration
    // returns true if a seat was confirmed, false if the participant must be waitlisted
    boolean onRegister(Event event);

    // handles releasing a seat when a participant cancels their registration
    // promotedFromWaitlist indicates whether a waitlisted participant will take the released seat
    void onSeatReleased(Event event, boolean promotedFromWaitlist);

    // handles updating the event information
    // receives the event object and the new values that will replace the current information
    void onUpdate(Event event, String title, String date, String location);

    // handles cancelling the event
    // the implementation depends on the current state of the event
    void onCancel(Event event);

    // handles finishing the event
    // the implementation depends on the current state of the event
    void onFinish(Event event);

    // returns the EventStatus that represents the current state
    EventStatus getStatus();
}


