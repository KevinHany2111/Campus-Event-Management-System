package model.state;

import model.entity.Event;
import model.entity.EventStatus;

// represents the state where an event still has available seats
public class AvailableState implements EventState {

    // @Override means we are implementing a method already defined in the EventState interface
    // this method handles the registration process when the event is available
    @Override
    public boolean onRegister(Event event) {

        // decrease the number of available seats because one participant has registered
        event.decrementAvailableSeats();

        // check if all seats are now booked
        if (event.getAvailableSeats() == 0) {

            // change the current state to FullyBookedState because no more seats are available
            // this is how the State Pattern changes the event behavior depending on its current state
            event.setState(new FullyBookedState());
        }

        // return true to indicate that the registration was successful
        // seat given to the participant and they are not on the waitlist
        return true;
    }

    // handles what happens when a registered participant releases their seat
    // promotedFromWaitlist tells us whether another participant from the waitlist will take this seat
    @Override
    public void onSeatReleased(Event event, boolean promotedFromWaitlist) {

        // if a participant from the waitlist takes the freed seat the available seats count stays the same
        // otherwise the seat becomes available again so we increase the count
        // no waitlist promotion means the seat is now free for new registrations
        if (!promotedFromWaitlist) {
            event.incrementAvailableSeats();
        }
    }

    // handles updating the event information while it is still available
    @Override
    public void onUpdate(Event event, String title, String date, String location) {

        // update the event title with the new value
        event.setTitle(title);

        // update the event date with the new value
        event.setDate(date);

        // update the event location with the new value
        event.setLocation(location);
    }

    // handles cancelling an event while it is available
    @Override
    public void onCancel(Event event) {

        // change the event state to CancelledState
        event.setState(new CancelledState());
    }

    // handles finishing an event
    @Override
    public void onFinish(Event event) {

        // change the event state to FinishedState
        event.setState(new FinishedState());
    }

    // returns the current status of this state
    // curren state of the event
    @Override
    public EventStatus getStatus() {

        // this state represents an event that is still available for registration
        return EventStatus.AVAILABLE;
    }
}

