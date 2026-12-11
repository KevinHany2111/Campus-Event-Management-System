package model.strategy;

import java.util.List;
import model.entity.Event;
import model.entity.Person;
import model.entity.Registration;
import model.service.PersonModel;

// Strategy interface for role-based registration rules and waiting list placement
public interface RegistrationStrategy {

    void validateEligibility(Person participant, Event event, List<Registration> activeRegistrations);

    void insertIntoWaitlist(Registration waitlistEntry, List<Registration> allRegistrations, PersonModel personModel);
}
