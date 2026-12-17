package view.screen;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;
import model.entity.Role;
import view.IViewListener;
import view.util.ViewText;

/** Log in and sign up, switched with the two buttons above the form. */
public class AuthScreen extends HBox {

    private final IViewListener listener;

    private final ToggleButton loginTab = new ToggleButton("Log in");
    private final ToggleButton signUpTab = new ToggleButton("Sign up");
    private final VBox formHolder = new VBox();
    private final Label errorLabel = new Label();

    public AuthScreen(IViewListener listener) {
        this.listener = listener;

        Label title = new Label("Campus Events");
        title.getStyleClass().add("auth-title");

        ToggleGroup tabs = new ToggleGroup();
        loginTab.setToggleGroup(tabs);
        signUpTab.setToggleGroup(tabs);
        HBox tabRow = new HBox(loginTab, signUpTab);
        tabRow.getStyleClass().add("segments");
        HBox.setHgrow(loginTab, Priority.ALWAYS);
        HBox.setHgrow(signUpTab, Priority.ALWAYS);
        loginTab.setMaxWidth(Double.MAX_VALUE);
        signUpTab.setMaxWidth(Double.MAX_VALUE);

        errorLabel.getStyleClass().add("form-error");
        errorLabel.setWrapText(true);
        errorLabel.setMinHeight(Region.USE_PREF_SIZE);
        errorLabel.setMaxWidth(Double.MAX_VALUE);
        clearError();

        // each form is built once, so switching tabs does not lose what was typed
        Node loginForm = buildLoginForm();
        Node signUpForm = buildSignUpForm();
        tabs.selectedToggleProperty().addListener((obs, old, selected) -> {
            if (selected == null) {
                // clicking the active tab must not leave both tabs off
                old.setSelected(true);
                return;
            }
            clearError();
            formHolder.getChildren().setAll(selected == loginTab ? loginForm : signUpForm);
        });
        loginTab.setSelected(true);

        VBox panel = new VBox(18, title, tabRow, errorLabel, formHolder);
        panel.getStyleClass().add("auth-panel");
        panel.setAlignment(Pos.CENTER_LEFT);
        panel.setMinWidth(420);
        panel.setPrefWidth(420);

        CampusIllustration picture = new CampusIllustration();
        HBox.setHgrow(picture, Priority.ALWAYS);
        getChildren().addAll(picture, panel);
    }

    public void showError(String error) {
        errorLabel.setText(error);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }

    private void clearError() {
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
    }

    private Node buildLoginForm() {
        TextField emailField = new TextField();
        PasswordField passwordField = new PasswordField();

        Button submit = submitButton("Log in");
        submit.setOnAction(e -> {
            clearError();
            if (emailField.getText().isBlank() || passwordField.getText().isEmpty()) {
                showError("Enter your email and password.");
                return;
            }
            listener.onLogin(emailField.getText().trim(), passwordField.getText());
        });

        return form(label("Email", emailField), emailField,
                label("Password", passwordField), passwordField, submit);
    }

    private Node buildSignUpForm() {
        TextField nameField = new TextField();
        TextField emailField = new TextField();
        PasswordField passwordField = new PasswordField();
        TextField extraField = new TextField();
        Label extraLabel = label("Faculty ID", extraField);

        ComboBox<Role> roleBox = new ComboBox<>();
        roleBox.getItems().setAll(Role.values());
        roleBox.setConverter(new RoleName());
        roleBox.setMaxWidth(Double.MAX_VALUE);

        // students give a faculty ID, staff give a job title, managers give neither
        roleBox.valueProperty().addListener((obs, old, role) -> {
            boolean needsExtra = role != Role.EVENTMANAGER;
            extraLabel.setText(role == Role.STAFFMEMBER ? "Job title" : "Faculty ID");
            extraLabel.setVisible(needsExtra);
            extraLabel.setManaged(needsExtra);
            extraField.setVisible(needsExtra);
            extraField.setManaged(needsExtra);
            extraField.clear();
        });
        roleBox.setValue(Role.STUDENT);

        Button submit = submitButton("Create account");
        submit.setOnAction(e -> {
            clearError();
            Role role = roleBox.getValue();
            if (nameField.getText().isBlank() || emailField.getText().isBlank()
                    || passwordField.getText().isBlank()) {
                showError("Enter your name, email and password.");
            } else if (!emailField.getText().contains("@")) {
                showError("Enter a full email address, such as name@uni.edu.");
            } else if (role != Role.EVENTMANAGER && extraField.getText().isBlank()) {
                showError(role == Role.STAFFMEMBER ? "Enter your job title." : "Enter your faculty ID.");
            } else {
                listener.onSignUp(nameField.getText().trim(), emailField.getText().trim(),
                        passwordField.getText(), role, extraField.getText().trim());
            }
        });

        return form(label("Full name", nameField), nameField,
                label("Email", emailField), emailField,
                label("Password", passwordField), passwordField,
                label("I am a", roleBox), roleBox,
                extraLabel, extraField, submit);
    }

    private static VBox form(Node... children) {
        return new VBox(6, children);
    }

    private static Label label(String text, Node input) {
        Label label = new Label(text);
        label.getStyleClass().add("field-label");
        label.setLabelFor(input);
        return label;
    }

    private static Button submitButton(String text) {
        Button button = new Button(text);
        button.getStyleClass().add("primary");
        button.setMaxWidth(Double.MAX_VALUE);
        // pressing Enter in any field submits the form that is on screen
        button.setDefaultButton(true);
        VBox.setMargin(button, new Insets(14, 0, 0, 0));
        return button;
    }

    private static class RoleName extends StringConverter<Role> {
        @Override
        public String toString(Role role) {
            return role == null ? "" : ViewText.role(role);
        }

        @Override
        public Role fromString(String text) {
            // never used: the box is not editable
            return null;
        }
    }
}
