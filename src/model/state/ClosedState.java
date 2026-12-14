
package model.state;

import model.entity.Event;

// shared behaviour for states where the event is closed (cancelled or finished)
// all operations that modify the event are rejected
// abstract class is used to avoid code duplication between CancelledState and FinishedState
public abstract class ClosedState implements EventState {

    // each child class must provide its own state description
    // this is used to generate the correct exception message
    protected abstract String describe();

    // registration is not allowed for closed events
    @Override
    public boolean onRegister(Event e) {
        throw reject("register for");
    }

    // participants cannot unregister from a closed event
    @Override
    public void onSeatReleased(Event e, boolean promoted) {
        throw reject("unregister from");
    }

    // event information cannot be updated after it is closed
    @Override
    public void onUpdate(Event e, String t, String d, String l) {
        throw reject("update");
    }

    // a closed event cannot be cancelled again
    @Override
    public void onCancel(Event e) {
        throw reject("cancel");
    }

    // a closed event cannot be finished again
    @Override
    public void onFinish(Event e) {
        throw reject("finish");
    }

    // shared helper method used by all child classes
    private IllegalStateException reject(String action) {

        // describe() is implemented by the child class
        // so each state gets its own correct error message
        return new IllegalStateException(
                "Cannot " + action + " a " + describe() + " event."
        );
    }
}


