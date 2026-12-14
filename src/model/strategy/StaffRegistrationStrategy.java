package model.strategy;

import java.util.List;
import model.entity.Event;
import model.entity.Person;
import model.entity.Registration;
import model.entity.Role;
import model.service.PersonModel;

// Staff policy: max 10 active registrations and priority ahead of students on the waiting list
public class StaffRegistrationStrategy implements RegistrationStrategy {

    private static final int MAX_ACTIVE_REGISTRATIONS = 10;

    public StaffRegistrationStrategy() {
    }

    @Override
    public void validateEligibility(Person participant, Event event, List<Registration> activeRegistrations) {
        if (participant == null || event == null) {
            throw new IllegalArgumentException("Participant and event cannot be null.");
        }

        if (participant.getRole() != Role.STAFFMEMBER) {
            throw new IllegalArgumentException("Staff registration policy can only be used for staff members.");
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
            throw new IllegalStateException("Staff members cannot have more than " + MAX_ACTIVE_REGISTRATIONS + " active event registrations.");
        }
    }

    @Override
    public void insertIntoWaitlist(Registration waitlistEntry, List<Registration> allRegistrations, PersonModel personModel) {
        if (waitlistEntry == null || allRegistrations == null) {
            throw new IllegalArgumentException("Waitlist entry and registrations list cannot be null.");
        }

        waitlistEntry.setWaitlisted(true);

        // Place the staff member right before the first waitlisted student for the same event
        for (int i = 0; i < allRegistrations.size(); i++) {
            Registration reg = allRegistrations.get(i);
            if (reg != null && reg.getEventId() == waitlistEntry.getEventId() && reg.isWaitlisted()) {
                Person existingUser = (personModel != null) ? personModel.findById(reg.getParticipantId()) : null;
                if (existingUser != null && existingUser.getRole() == Role.STUDENT) {
                    allRegistrations.add(i, waitlistEntry);
                    return;
                }
            }
        }

        // If there are no waitlisted students for this event, add at the end
        allRegistrations.add(waitlistEntry);
    }
}
