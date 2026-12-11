package model.observer;

import java.util.List;
import model.entity.Event;
import model.entity.Person;

// Observer interface that receives event and registration notifications
public interface EventObserver {

    void update(Event event, List<Person> recipients, String message);
}
