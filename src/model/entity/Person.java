package model.entity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Base class for every user account.
 *
 * It is abstract because nobody is "just a Person": every account must be
 * one of the three concrete subclasses.
 *
 * It keeps the fields every user shares (id, name, email, password, role)
 * and the user's notifications, in the exact order they were received.
 */
public abstract class Person {
    private static int idCounter = 0;

    private final int id;
    private String name;
    private String email;
    private final String password;
    private final Role role;

    // ArrayList keeps insertion order, so notifications stay chronological
    private final List<Notification> notifications = new ArrayList<>();

    public Person(int id, String name, String email, String password, Role role) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = role;
    }

    /**
     * Used when a brand-new account is created at sign up.
     */
    public static int nextId() {
        idCounter++;
        return idCounter;
    }

    /**
     * Called after loading Accounts.json with the biggest id found in the file,
     * so the next new account does not reuse an id that already exists.
     */
    public static void updateIdCounter(int maxId) {
        idCounter = maxId;
    }
    // Getters: AccountJsonHandler uses them to read the object's values
    // and write them to the JSON file
    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    /** Needed by AccountJsonHandler to write the password into Accounts.json. */
    public String getPassword() {
        return password;
    }

    /** Returns true if the given password matches this account's password. */
    public boolean checkPassword(String password) {
        return this.password.equals(password);
    }

    public Role getRole() {
        return role;
    }

    /** Adds a notification at the END of the list, so the order of receipt is kept. */
    public void addNotification(Notification notification) {
        notifications.add(notification);
    }

    /**
     * Returns the notifications oldest first.
     * The list is read-only (Encapsulation): new ones must go through addNotification().
     */
    public List<Notification> getNotifications() {
        return Collections.unmodifiableList(notifications);
        //If tried to modify it java throws UnsupportedOperationException
    }

    @Override
    public String toString() {
        return name + " <" + email + "> (" + role + ")";
    }
}
