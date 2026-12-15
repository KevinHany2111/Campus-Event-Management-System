package model.persistence;

import java.util.List;
import model.entity.EventManager;
import model.entity.Notification;
import model.entity.Person;
import model.entity.Role;
import model.entity.StaffMember;
import model.entity.Student;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Reads and writes Accounts.json (all user accounts).
 *
 * One account in the file looks like this:
 * {
 *     "id": 1,
 *     "name": "Mona Ali",
 *     "email": "mona@uni.edu",
 *     "password": "1234",
 *     "role": "STUDENT",
 *     "facultyId": "2100123",          (only for STUDENT)
 *     "title": "Lecturer",             (only for STAFFMEMBER)
 *     "notifications": [ { "message": "...", "timestamp": "..." } ]
 * }
 *
 * The "role" value decides which subclass we create (polymorphic parsing).
 */
public class AccountJsonHandler extends JsonHandler<Person> {

    public AccountJsonHandler(String filePath) {
        super(filePath);
    }

    @Override
    protected Person parseItem(JSONObject jsonObj) {
        int id = jsonObj.getInt("id");
        String name = jsonObj.getString("name");
        String email = jsonObj.getString("email");
        String password = jsonObj.getString("password");
        // "STUDENT" (text) -> Role.STUDENT (enum value)
        Role role = Role.valueOf(jsonObj.getString("role"));

        // Build the right subclass for this role.
        Person person;
        switch (role) {
            case STUDENT:
                // optString returns "" instead of crashing if the key is missing.
                person = new Student(id, name, email, password, jsonObj.optString("facultyId", ""));
                break;
            case STAFFMEMBER:
                person = new StaffMember(id, name, email, password, jsonObj.optString("title", ""));
                break;
            default: // EVENTMANAGER
                person = new EventManager(id, name, email, password);
                break;
        }

        // Notifications are stored oldest first, so adding them in the same
        // order keeps the user's notification history chronological.
        JSONArray notes = jsonObj.optJSONArray("notifications");
        if (notes != null) {
            for (int i = 0; i < notes.length(); i++) {
                JSONObject n = notes.getJSONObject(i);
                person.addNotification(new Notification(n.getString("message"), n.getString("timestamp")));
            }
        }
        return person;
    }

    @Override
    protected JSONObject serializeItem(Person person) {
        JSONObject obj = new JSONObject();
        obj.put("id", person.getId());
        obj.put("name", person.getName());
        obj.put("email", person.getEmail());
        obj.put("password", person.getPassword());
        obj.put("role", person.getRole().name());   // Role.STUDENT -> "STUDENT"

        // Extra field that only some subclasses have
        if (person instanceof Student) {
            obj.put("facultyId", ((Student) person).getFacultyId());
        } else if (person instanceof StaffMember) {
            obj.put("title", ((StaffMember) person).getTitle());
        }

        JSONArray notes = new JSONArray();
        for (Notification n : person.getNotifications()) {
            JSONObject noteObj = new JSONObject();
            noteObj.put("message", n.getMessage());
            noteObj.put("timestamp", n.getTimestamp());
            notes.put(noteObj);
        }
        obj.put("notifications", notes);
        return obj;
    }

    /** HOOK: after loading, move the id counter past the biggest saved id. */
    @Override
    protected void postLoad(List<Person> items) {
        int maxId = 0;
        for (Person p : items) {
            if (p.getId() > maxId) {
                maxId = p.getId();
            }
        }
        Person.updateIdCounter(maxId);
    }
}
