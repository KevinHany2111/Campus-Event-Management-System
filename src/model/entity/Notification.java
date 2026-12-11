package model.entity;

// Represents a single in-app notification sent to a user
public class Notification {

    private String message;
    private String timestamp;

    public Notification(String message, String timestamp) {
        this.message = (message != null) ? message : "";
        this.timestamp = (timestamp != null) ? timestamp : "";
    }

    public String getMessage() {
        return message;
    }

    public String getTimestamp() {
        return timestamp;
    }

    @Override
    public String toString() {
        return "[" + timestamp + "] " + message;
    }
}
