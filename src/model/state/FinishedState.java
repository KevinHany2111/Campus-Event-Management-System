package model.state;

import model.entity.EventStatus;

// represents an event that has already finished
// inherits all rejected operations from ClosedState
public class FinishedState extends ClosedState {

    // returns the status of this state
    @Override
    public EventStatus getStatus() {
        return EventStatus.FINISHED;
    }

    // provides the description used in exception messages
    @Override
    protected String describe() {
        return "finished";
    }
}

