package model.entity;

/** event manager account.
 The Facade checks the role before allowing manager operations (create/update/cancel events)
 */
public class EventManager extends Person {

    public EventManager(int id, String name, String email, String password) {
        super(id, name, email, password, Role.EVENTMANAGER);
    }
}
