package model.persistence;

import model.entity.Registration;
import org.json.JSONObject;

/**
 * Reads and writes Registrations.json (who is registered for which event?)
 *
 * One registration in the file looks like this:
 * {
 *     "eventId": 1,
 *     "participantId": 2,
 *     "waitlisted": false,
 *     "timestamp": "2026-12-08 10:15:00"
 * }
 *
 * The ORDER of the array matters: the waiting list is first-come-first-served,
 * so the first waitlisted entry for an event is the next one promoted.
 * A JSON array keeps its order, and loadAll()/saveAll() go through it from
 * start to end, so the order is kept automatically.
 *
 * No postLoad() override: registrations have no id counter or state to fix.
 */
public class RegistrationJsonHandler extends JsonHandler<Registration> {

    public RegistrationJsonHandler(String filePath) {
        super(filePath);
    }

    @Override
    protected Registration parseItem(JSONObject jsonObj) {
        return new Registration(
                jsonObj.getInt("eventId"),
                jsonObj.getInt("participantId"),
                jsonObj.getBoolean("waitlisted"),
                jsonObj.getString("timestamp"));
    }

    @Override
    protected JSONObject serializeItem(Registration registration) {
        JSONObject obj = new JSONObject();
        obj.put("eventId", registration.getEventId());
        obj.put("participantId", registration.getParticipantId());
        obj.put("waitlisted", registration.isWaitlisted());
        obj.put("timestamp", registration.getTimestamp());
        return obj;
    }
}
