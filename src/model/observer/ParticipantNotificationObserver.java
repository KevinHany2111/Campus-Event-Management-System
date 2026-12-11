package model.observer;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import model.entity.Event;
import model.entity.Notification;
import model.entity.Person;
import model.service.PersonModel;

// Concrete observer that creates a notification for each user and saves it to Accounts.json
public class ParticipantNotificationObserver implements EventObserver {

    private PersonModel personModel;

    public ParticipantNotificationObserver(PersonModel personModel) {
        this.personModel = personModel;
    }

    @Override
    public void update(Event event, List<Person> recipients, String message) {
        if (recipients == null || recipients.isEmpty() || message == null || message.trim().isEmpty()) {
            return;
        }

        String cleanMessage = message.trim();

        // Add the event title to the message if it is not already mentioned
        if (event != null && event.getTitle() != null && !cleanMessage.contains(event.getTitle())) {
            cleanMessage = "[" + event.getTitle() + "] " + cleanMessage;
        }

        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        boolean anyNotified = false;

        // Add the notification in order of receipt for each recipient
        for (Person recipient : recipients) {
            if (recipient == null) {
                continue;
            }

            Notification notification = new Notification(cleanMessage, timestamp);
            Person storedPerson = (personModel != null) ? personModel.findById(recipient.getId()) : null;

            if (storedPerson != null) {
                storedPerson.addNotification(notification);
                if (storedPerson != recipient) {
                    recipient.addNotification(notification);
                }
            } else {
                recipient.addNotification(notification);
            }

            anyNotified = true;
        }

        // Save updated notifications to Accounts.json
        if (anyNotified && personModel != null) {
            personModel.saveChanges();
        }
    }
}
