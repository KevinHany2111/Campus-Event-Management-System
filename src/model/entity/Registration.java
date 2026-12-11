package model.entity;

// Links a participant to an event (either confirmed or on the waiting list)
public class Registration {

    private int eventId;
    private int participantId;
    private boolean waitlisted;
    private String timestamp;

    public Registration(int eventId, int participantId, boolean waitlisted, String timestamp) {
        this.eventId = eventId;
        this.participantId = participantId;
        this.waitlisted = waitlisted;
        this.timestamp = (timestamp != null) ? timestamp : "";
    }

    public int getEventId() {
        return eventId;
    }

    public int getParticipantId() {
        return participantId;
    }

    public boolean isWaitlisted() {
        return waitlisted;
    }

    public void setWaitlisted(boolean waitlisted) {
        this.waitlisted = waitlisted;
    }

    public String getTimestamp() {
        return timestamp;
    }
}
