package model.service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import model.entity.Event;
import model.entity.EventStatus;
import model.entity.Person;
import model.entity.Registration;
import model.entity.Role;
import model.observer.EventObserver;
import model.observer.EventSubject;
import model.persistence.JsonHandler;
import model.strategy.RegistrationStrategy;

// Manages event registrations, waiting lists, automatic seat promotions, and notifications
public class RegistrationModel implements EventSubject {

    private JsonHandler<Registration> jsonHandler;
    private List<Registration> registrations;
    private RegistrationStrategy strategy;
    private List<EventObserver> observers;

    public RegistrationModel(JsonHandler<Registration> jsonHandler) {
        this.jsonHandler = jsonHandler;
        this.observers = new ArrayList<>();

        List<Registration> loaded = (jsonHandler != null) ? jsonHandler.loadAll() : null;
        if (loaded != null) {
            this.registrations = new ArrayList<>(loaded);
        } else {
            this.registrations = new ArrayList<>();
        }
    }

    public void setStrategy(RegistrationStrategy strategy) {
        this.strategy = strategy;
    }

    public boolean register(Person participant, Event event, PersonModel personModel, String customMessage) {
        if (participant == null || event == null) {
            throw new IllegalArgumentException("Participant and event cannot be null.");
        }

        if (participant.getRole() == Role.EVENTMANAGER) {
            throw new IllegalArgumentException("Event managers cannot register as event participants.");
        }

        if (this.strategy == null) {
            throw new IllegalStateException("Registration strategy must be set before registering.");
        }

        // Reject duplicate registration or duplicate waiting list entry
        if (isAlreadyRegisteredOrWaitlisted(event.getId(), participant.getId())) {
            throw new IllegalStateException("Participant '" + participant.getName()
                    + "' is already registered or on the waiting list for event '" + event.getTitle() + "'.");
        }

        // Run role-based eligibility rules before changing event seats
        List<Registration> activeRegs = getActiveRegistrationsByUser(participant.getId());
        strategy.validateEligibility(participant, event, activeRegs);

        // Ask the event state for a seat (returns true if confirmed, false if sent to waiting list)
        boolean confirmed = event.requestSeat();
        if (!confirmed && !event.hasWaitingList()) {
            throw new IllegalStateException("Event '" + event.getTitle() + "' is full and has no waiting list.");
        }

        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        if (confirmed) {
            Registration newReg = new Registration(event.getId(), participant.getId(), false, timestamp);
            registrations.add(newReg);
        } else {
            Registration waitlistEntry = new Registration(event.getId(), participant.getId(), true, timestamp);
            strategy.insertIntoWaitlist(waitlistEntry, registrations, personModel);
        }

        saveChanges();

        // Build notification message and notify the participant
        String message;
        if (customMessage != null && !customMessage.trim().isEmpty()) {
            if (confirmed) {
                message = "Confirmed registration for '" + event.getTitle() + "': " + customMessage.trim();
            } else {
                message = "Added to waiting list for '" + event.getTitle() + "': " + customMessage.trim();
            }
        } else {
            if (confirmed) {
                message = "You are registered for event '" + event.getTitle()
                        + "' on " + event.getDate() + " at " + event.getLocation() + ".";
            } else {
                message = "Event '" + event.getTitle() + "' is full. You have been added to the waiting list.";
            }
        }

        notifyObservers(event, Collections.singletonList(participant), message);
        return confirmed;
    }

    public Person unregister(Person participant, Event event, PersonModel personModel, String customMessage) {
        if (participant == null || event == null) {
            throw new IllegalArgumentException("Participant and event cannot be null.");
        }

        // Find the existing registration record for this user and event
        Registration existing = null;
        for (Registration reg : registrations) {
            if (reg.getEventId() == event.getId() && reg.getParticipantId() == participant.getId()) {
                existing = reg;
                break;
            }
        }

        if (existing == null) {
            throw new IllegalStateException("Participant '" + participant.getName()
                    + "' is not registered or on the waiting list for event '" + event.getTitle() + "'.");
        }

        if (event.getStatus() == EventStatus.FINISHED || event.getStatus() == EventStatus.CANCELLED) {
            throw new IllegalStateException("Cannot unregister from an event that is " + event.getStatus() + ".");
        }

        // Case 1: The user was only on the waiting list (no confirmed seat is freed)
        if (existing.isWaitlisted()) {
            registrations.remove(existing);
            saveChanges();

            String leaveWaitlistMsg;
            if (customMessage != null && !customMessage.trim().isEmpty()) {
                leaveWaitlistMsg = "Removed from waiting list for '" + event.getTitle() + "': " + customMessage.trim();
            } else {
                leaveWaitlistMsg = "You have left the waiting list for event '" + event.getTitle() + "'.";
            }

            notifyObservers(event, Collections.singletonList(participant), leaveWaitlistMsg);
            return null;
        }

        // Case 2: The user had a confirmed seat -> check if someone is waiting to be promoted
        Registration nextWaitlisted = null;
        for (Registration reg : registrations) {
            if (reg.getEventId() == event.getId() && reg.isWaitlisted()) {
                nextWaitlisted = reg;
                break;
            }
        }

        boolean promotedFromWaitlist = (nextWaitlisted != null);

        // Update the event seat count / state first before modifying the registrations list
        event.releaseSeat(promotedFromWaitlist);

        registrations.remove(existing);

        Person promotedPerson = null;
        if (nextWaitlisted != null) {
            nextWaitlisted.setWaitlisted(false);
            if (personModel != null) {
                promotedPerson = personModel.findById(nextWaitlisted.getParticipantId());
            }
        }

        saveChanges();

        // Notify the user who unregistered
        String unregMsg;
        if (customMessage != null && !customMessage.trim().isEmpty()) {
            unregMsg = "Unregistered from '" + event.getTitle() + "': " + customMessage.trim();
        } else {
            unregMsg = "You have unregistered from event '" + event.getTitle() + "'.";
        }
        notifyObservers(event, Collections.singletonList(participant), unregMsg);

        // Notify the promoted user if someone was moved up from the waiting list
        if (promotedPerson != null) {
            String promoMsg = "A seat became available for event '" + event.getTitle()
                    + "'. You have been automatically registered from the waiting list.";
            notifyObservers(event, Collections.singletonList(promotedPerson), promoMsg);
        }

        return promotedPerson;
    }

    public boolean isAlreadyRegisteredOrWaitlisted(int eventId, int participantId) {
        for (Registration reg : registrations) {
            if (reg.getEventId() == eventId && reg.getParticipantId() == participantId) {
                return true;
            }
        }
        return false;
    }

    public List<Person> getConfirmedParticipants(int eventId, PersonModel personModel) {
        List<Person> result = new ArrayList<>();
        if (personModel == null) {
            return result;
        }

        for (Registration reg : registrations) {
            if (reg.getEventId() == eventId && !reg.isWaitlisted()) {
                Person person = personModel.findById(reg.getParticipantId());
                if (person != null) {
                    result.add(person);
                }
            }
        }
        return result;
    }

    public List<Person> getWaitlistedParticipants(int eventId, PersonModel personModel) {
        List<Person> result = new ArrayList<>();
        if (personModel == null) {
            return result;
        }

        for (Registration reg : registrations) {
            if (reg.getEventId() == eventId && reg.isWaitlisted()) {
                Person person = personModel.findById(reg.getParticipantId());
                if (person != null) {
                    result.add(person);
                }
            }
        }
        return result;
    }

    public List<Registration> getActiveRegistrationsByUser(int participantId) {
        List<Registration> result = new ArrayList<>();
        for (Registration reg : registrations) {
            if (reg.getParticipantId() == participantId && !reg.isWaitlisted()) {
                result.add(reg);
            }
        }
        return result;
    }

    public void saveChanges() {
        if (jsonHandler != null) {
            jsonHandler.saveAll(registrations);
        }
    }

    @Override
    public void attach(EventObserver observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    @Override
    public void detach(EventObserver observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers(Event event, List<Person> recipients, String message) {
        List<EventObserver> currentObservers = new ArrayList<>(observers);
        for (EventObserver observer : currentObservers) {
            observer.update(event, recipients, message);
        }
    }
}
