package model.strategy;

import java.util.List;
import model.entity.Event;
import model.entity.Person;
import model.entity.Registration;
import model.entity.Role;
import model.service.PersonModel;

// Student policy: max 3 active registrations and normal FIFO waiting list order
public class StudentRegistrationStrategy implements RegistrationStrategy {

    private static final int MAX_ACTIVE_REGISTRATIONS = 3;

    public StudentRegistrationStrategy() {
    }

    @Override
    public void validateEligibility(Person participant, Event event, List<Registration> activeRegistrations) {
        if (participant == null || event == null) {
            throw new IllegalArgumentException("Participant and event cannot be null.");
        }

        if (participant.getRole() != Role.STUDENT) {
            throw new IllegalArgumentException("Student registration policy can only be used for students.");
        }

        int activeCount = 0;
        if (activeRegistrations != null) {
            for (Registration reg : activeRegistrations) {
                if (reg != null && !reg.isWaitlisted()) {
                    activeCount++;
                }
            }
        }

        if (activeCount >= MAX_ACTIVE_REGISTRATIONS) {
            throw new IllegalStateException("Students cannot have more than " + MAX_ACTIVE_REGISTRATIONS + " active event registrations.");
        }
    }

    @Override
    public void insertIntoWaitlist(Registration waitlistEntry, List<Registration> allRegistrations, PersonModel personModel) {
        if (waitlistEntry == null || allRegistrations == null) {
            throw new IllegalArgumentException("Waitlist entry and registrations list cannot be null.");
        }

        // Students are added at the end of the waiting list (standard FIFO)
        waitlistEntry.setWaitlisted(true);
        allRegistrations.add(waitlistEntry);
    }
}
