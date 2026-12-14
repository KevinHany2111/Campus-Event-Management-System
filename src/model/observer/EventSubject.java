package model.observer;

import java.util.List;
import model.entity.Event;
import model.entity.Person;

// Subject interface for classes that send notifications to attached observers
public interface EventSubject {

    void attach(EventObserver observer);

    void detach(EventObserver observer);

    void notifyObservers(Event event, List<Person> recipients, String message);
}
