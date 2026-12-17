package view.dialog;

import javafx.event.ActionEvent;
import javafx.scene.Node;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Window;
import view.JavaFxView;

/**
 * Base for the form dialogs: title, fields, an inline error line and two buttons.
 * The dialog stays open until the fields are valid or the user closes it.
 *
 * T is the type that holds the submitted values.
 */
abstract class FormDialog<T> extends Dialog<T> {

    private final VBox fields = new VBox(6);
    private final Label errorLabel = new Label();

    FormDialog(Window owner, String title, String intro, String submitText) {
        initOwner(owner);
        setTitle("Campus Events");
        setHeaderText(title);

        Label introLabel = new Label(intro);
        introLabel.getStyleClass().add("muted");
        introLabel.setWrapText(true);
        introLabel.setMinHeight(Region.USE_PREF_SIZE);

        errorLabel.getStyleClass().add("form-error");
        errorLabel.setWrapText(true);
        errorLabel.setMinHeight(Region.USE_PREF_SIZE);
        hideError();

        ButtonType submit = new ButtonType(submitText, ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(ButtonType.CANCEL, submit);
        getDialogPane().getStylesheets().add(JavaFxView.stylesheet());
        getDialogPane().setContent(new VBox(14, introLabel, fields, errorLabel));
        getDialogPane().setPrefWidth(460);

        // consuming the click keeps the dialog open, so the typed values are not lost
        getDialogPane().lookupButton(submit).addEventFilter(ActionEvent.ACTION, click -> {
            String error = validate();
            if (error != null) {
                showError(error);
                click.consume();
            }
        });
        setResultConverter(button -> button == submit ? readValues() : null);
    }

    /** Returns what is wrong with the fields, or null when they are valid. */
    abstract String validate();

    /** Called only after validate() returned null. */
    abstract T readValues();

    void addField(String label, Node input) {
        Label fieldLabel = new Label(label);
        fieldLabel.getStyleClass().add("field-label");
        fieldLabel.setLabelFor(input);
        if (input instanceof Region region) {
            region.setMaxWidth(Double.MAX_VALUE);
        }
        fields.getChildren().addAll(fieldLabel, input);
    }

    void addPlain(Node node) {
        fields.getChildren().add(node);
    }

    private void showError(String error) {
        errorLabel.setText(error);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
        getDialogPane().getScene().getWindow().sizeToScene();
    }

    private void hideError() {
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
    }

    /** Reads a whole number above zero, or returns -1 when the text is not one. */
    static int readPositiveInt(String text) {
        try {
            int number = Integer.parseInt(text.trim());
            return number > 0 ? number : -1;
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
