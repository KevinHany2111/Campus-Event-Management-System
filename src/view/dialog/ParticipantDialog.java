package view.dialog;

import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Window;
import model.entity.Event;
import model.entity.Person;

/** Lets a manager register or unregister another user, with a message for that user. */
public class ParticipantDialog extends FormDialog<ParticipantDialog.Values> {

    public record Values(int userId, String message) {
    }

    private final TextField userIdField = new TextField();
    private final TextArea messageArea = new TextArea();

    private ParticipantDialog(Window owner, String title, String intro, String submitText, Person person) {
        super(owner, title, intro, submitText);

        userIdField.setPromptText("The number shown next to the user's name");
        messageArea.setPromptText("Optional");
        messageArea.setPrefRowCount(3);
        messageArea.setWrapText(true);

        addField("User ID", userIdField);
        addField("Message to the user", messageArea);

        if (person != null) {
            userIdField.setText(String.valueOf(person.getId()));
        }
        setOnShown(e -> (person == null ? userIdField : messageArea).requestFocus());
    }

    public static ParticipantDialog toRegister(Window owner, Event event) {
        return new ParticipantDialog(owner, "Register a user",
                "Adds a student or staff member to " + event.getTitle() + ".", "Register user", null);
    }

    /** person fills in the user ID, and can be null when nobody is selected. */
    public static ParticipantDialog toUnregister(Window owner, Event event, Person person) {
        return new ParticipantDialog(owner, "Unregister a user",
                "Removes the user from " + event.getTitle() + " or from its waiting list. "
                + "A freed seat goes to the first person waiting.", "Unregister user", person);
    }

    @Override
    String validate() {
        return readPositiveInt(userIdField.getText()) < 0 ? "Enter the user's ID number." : null;
    }

    @Override
    Values readValues() {
        return new Values(readPositiveInt(userIdField.getText()), messageArea.getText().trim());
    }
}
