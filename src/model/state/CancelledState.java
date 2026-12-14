package model.state;

import model.entity.EventStatus;

// represents an event that has been cancelled
// inherits all rejected operations from ClosedState
public class CancelledState extends ClosedState {

    // returns the status of this state
    @Override
    public EventStatus getStatus() {
        return EventStatus.CANCELLED;
    }

    // provides the description used in exception messages
    @Override
    protected String describe() {
        return "cancelled";
    }
}

