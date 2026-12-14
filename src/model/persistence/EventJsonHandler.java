package model.persistence;

import java.util.List;
import model.entity.Event;
import model.entity.EventStatus;
import org.json.JSONObject;

/**
 * Reads and writes Events.json (all campus events).
 * One event in the file looks like this:
 * {
 *     "id": 1,
 *     "title": "AI Workshop",
 *     "date": "2026-12-20",
 *     "location": "Hall A",
 *     "capacity": 30,
 *     "availableSeats": 28,
 *     "registrationStatus": "AVAILABLE",
 *     "hasWaitingList": true
 * }
 */
public class EventJsonHandler extends JsonHandler<Event> {

    public EventJsonHandler(String filePath) {
        super(filePath);
    }

    @Override
    protected Event parseItem(JSONObject jsonObj) {
        int capacity = jsonObj.getInt("capacity");

        // Loading constructor: gives the saved availableSeats straight to Event,
        // which checks that 0 <= availableSeats <= capacity.
        // If the key is missing, every seat counts as free.
        Event event = new Event(
                jsonObj.getInt("id"),
                jsonObj.getString("title"),
                jsonObj.getString("date"),
                jsonObj.getString("location"),
                capacity,
                jsonObj.optInt("availableSeats", capacity),
                jsonObj.getBoolean("hasWaitingList"));

        // "AVAILABLE" (text) -> EventStatus.AVAILABLE (enum value)
        event.setStatus(EventStatus.valueOf(jsonObj.getString("registrationStatus")));
        return event;
    }

    @Override
    protected JSONObject serializeItem(Event event) {
        JSONObject obj = new JSONObject();
        obj.put("id", event.getId());
        obj.put("title", event.getTitle());
        obj.put("date", event.getDate());
        obj.put("location", event.getLocation());
        obj.put("capacity", event.getCapacity());
        obj.put("availableSeats", event.getAvailableSeats());
        obj.put("registrationStatus", event.getStatus().name());
        obj.put("hasWaitingList", event.hasWaitingList());
        return obj;
    }

    /**
     * HOOK: after loading,
     *  1. give each event the State object that matches its saved status
     *     (the State object itself is not stored in the file), and
     *  2. move the event id counter past the biggest saved id.
     */
    @Override
    protected void postLoad(List<Event> items) {
        int maxId = 0;
        for (Event e : items) {
            e.syncStateFromStatus();
            if (e.getId() > maxId) {
                maxId = e.getId();
            }
        }
        Event.updateIdCounter(maxId);
    }
}
