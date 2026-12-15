package model.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import model.entity.EventManager;
import model.entity.Person;
import model.entity.Role;
import model.entity.StaffMember;
import model.entity.Student;
import model.persistence.JsonHandler;

/**
 * MVC Model for user accounts: sign up, log in and look up users.
 *
 * It keeps all accounts in memory (the "accounts" list) and uses a
 * JsonHandler<Person> to load them from / save them to Accounts.json.
 * It only knows the abstract JsonHandler type, so the storage could be
 * swapped without changing this class.
 *
 * Errors (duplicate email, wrong password, empty fields) are reported with
 * IllegalArgumentException; the Controller catches it and tells the View to show the message.
 */
public class PersonModel {

    private final JsonHandler<Person> jsonHandler;
    private final List<Person> accounts;

    public PersonModel(JsonHandler<Person> jsonHandler) {
        this.jsonHandler = jsonHandler;
        // Load every saved account when the program starts.
        this.accounts = new ArrayList<>(jsonHandler.loadAll());
    }

    /**
     * Sign up. Creates the right kind of account and saves it.
     *
     * param extraInfo: facultyId for a STUDENT, job title for a STAFFMEMBER,
     *                  ignored for an EVENTMANAGER
     * throws IllegalArgumentException if a field is empty or the email is already used
     */
    public Person createAccount(String name, String email, String password, Role role, String extraInfo) {
        if (isBlank(name) || isBlank(email) || isBlank(password) || role == null) {
            throw new IllegalArgumentException("Name, email, password and role are all required.");
        }
        email = email.trim();
        if (findByEmail(email) != null) {
            throw new IllegalArgumentException("An account with email " + email + " already exists.");
        }

        int id = Person.nextId();
        String extra = (extraInfo == null) ? "" : extraInfo.trim();

        Person person;
        switch (role) {
            case STUDENT:
                person = new Student(id, name.trim(), email, password, extra);
                break;
            case STAFFMEMBER:
                person = new StaffMember(id, name.trim(), email, password, extra);
                break;
            default: // EVENTMANAGER
                person = new EventManager(id, name.trim(), email, password);
                break;
        }

        accounts.add(person);
        saveChanges();
        return person;
    }

    /**
     * Log in. Returns the matching account.
     *
     * throws IllegalArgumentException if the email or password is wrong
     */
    public Person authenticate(String email, String password) {
        Person person = findByEmail(email);
        if (person == null || !person.checkPassword(password)) {
            // Same message for both cases, so we do not reveal which emails exist.
            throw new IllegalArgumentException("Invalid email or password.");
        }
        return person;
    }

    /** Returns the account with this id, or null if there is none. */
    public Person findById(int userId) {
        for (Person p : accounts) {
            if (p.getId() == userId) {
                return p;
            }
        }
        return null;
    }

    /** Returns the account with this email (case does not matter), or null if there is none. */
    public Person findByEmail(String email) {
        if (email == null) {
            return null;
        }
        for (Person p : accounts) {
            if (p.getEmail().equalsIgnoreCase(email.trim())) {
                return p;
            }
        }
        return null;
    }

    /** All accounts, read-only. */
    public List<Person> getAllAccounts() {
        return Collections.unmodifiableList(accounts);
    }

    /**
     * Writes all accounts to Accounts.json.
     * Also called by the notification observer after it adds a notification.
     */
    public void saveChanges() {
        jsonHandler.saveAll(accounts);
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
