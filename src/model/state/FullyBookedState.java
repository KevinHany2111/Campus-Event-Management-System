package model.state;

import model.entity.Event;
import model.entity.EventStatus;

// represents the state where all seats of an event are booked
// registration is no longer confirmed directly because participants may join the waiting list if it is enabled
public class FullyBookedState implements EventState {

    // handles new registration attempts when the event is fully booked
    @Override
    public boolean onRegister(Event event) {

        // check if the event has a waiting list or not
        if (!event.hasWaitingList()) {

            // if there is no waiting list, reject the registration because there is no available seat
            throw new IllegalStateException(
                    "Registration rejected: the event is fully booked and has no waiting list.");
        }

        // return false to indicate that no seat was confirmed
        // false tells the calling code that the participant should be added to the waiting list instead
        return false;
    }

    // handles releasing a seat when a registered participant cancels their registration
    @Override
    public void onSeatReleased(Event event, boolean promotedFromWaitlist) {

        // check if another participant from the waiting list will take the released seat
        if (!promotedFromWaitlist) {

            // if nobody was promoted from the waiting list, the seat becomes available again
            event.incrementAvailableSeats();

            // change the event state back to AvailableState because at least one seat is now available
            event.setState(new AvailableState());
        }
    }

    // handles updating the event information while it is fully booked
    @Override
    public void onUpdate(Event event, String title, String date, String location) {

        // update the event title with the new value
        event.setTitle(title);

        // update the event date with the new value
        event.setDate(date);

        // update the event location with the new value
        event.setLocation(location);
    }

    // handles cancelling an event while it is fully booked
    @Override
    public void onCancel(Event event) {

        // change the current state to CancelledState
        event.setState(new CancelledState());
    }

    // handles finishing an event while it is fully booked
    @Override
    public void onFinish(Event event) {

        // change the current state to FinishedState
        event.setState(new FinishedState());
    }

    // returns the status that represents this state
    @Override
    public EventStatus getStatus() {

        // return FULLY_BOOKED to indicate that all seats are currently occupied
        return EventStatus.FULLY_BOOKED;
    }
}

