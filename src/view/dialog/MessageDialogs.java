package view.dialog;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.layout.Region;
import javafx.stage.Window;
import view.JavaFxView;

/** The two simple dialogs: an error, and a yes/no question before something is undone. */
public final class MessageDialogs {

    private MessageDialogs() {
    }

    public static void showError(Window owner, String error) {
        Alert alert = new Alert(Alert.AlertType.ERROR, error, ButtonType.OK);
        prepare(alert, owner, "That didn't work");
        alert.showAndWait();
    }

    /** Returns true only if the user pressed the button labelled confirmText. */
    public static boolean confirm(Window owner, String question, String details,
                                  String confirmText, String keepText) {
        ButtonType confirm = new ButtonType(confirmText, ButtonBar.ButtonData.OK_DONE);
        ButtonType keep = new ButtonType(keepText, ButtonBar.ButtonData.CANCEL_CLOSE);

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, details, keep, confirm);
        prepare(alert, owner, question);
        alert.getDialogPane().lookupButton(confirm).getStyleClass().add("danger");
        return alert.showAndWait().orElse(keep) == confirm;
    }

    private static void prepare(Alert alert, Window owner, String header) {
        alert.initOwner(owner);
        alert.setTitle("Campus Events");
        alert.setHeaderText(header);
        alert.setGraphic(null);
        alert.getDialogPane().getStylesheets().add(JavaFxView.stylesheet());
        alert.getDialogPane().setPrefWidth(420);
        // without this a long message is cut off with "..."
        alert.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);
    }
}
