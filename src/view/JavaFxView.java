package view;

import java.util.List;
import javafx.animation.PauseTransition;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.util.Duration;
import model.entity.Event;
import model.entity.Notification;
import model.entity.Person;
import view.dialog.MessageDialogs;
import view.screen.AuthScreen;
import view.screen.MainScreen;

/**
 * The JavaFX implementation of IEventView.
 *
 * It owns the window and swaps between two screens: AuthScreen (log in / sign up)
 * and MainScreen (everything after log in).
 */
public class JavaFxView implements IEventView {

    private static final Duration MESSAGE_TIME = Duration.seconds(5);

    private final Stage stage;

    // the message label sits on top of the current screen, so it survives a screen change
    private final StackPane root = new StackPane();
    private final StackPane screenHolder = new StackPane();
    private final Label messageLabel = new Label();
    private final PauseTransition messageTimer = new PauseTransition(MESSAGE_TIME);

    private IViewListener listener;

    // only the screen that is currently open is non-null
    private AuthScreen authScreen;
    private MainScreen mainScreen;

    /** stage is the window JavaFX passes to Application.start(). */
    public JavaFxView(Stage stage) {
        this.stage = stage;

        messageLabel.getStyleClass().add("toast");
        messageLabel.setWrapText(true);
        messageLabel.setMaxWidth(560);
        messageLabel.setMinHeight(Region.USE_PREF_SIZE);
        messageLabel.setVisible(false);
        messageLabel.setMouseTransparent(true);
        StackPane.setAlignment(messageLabel, Pos.BOTTOM_CENTER);
        messageTimer.setOnFinished(e -> messageLabel.setVisible(false));

        root.getChildren().addAll(screenHolder, messageLabel);

        Scene scene = new Scene(root, 1120, 720);
        scene.getStylesheets().add(stylesheet());
        stage.setTitle("Campus Events");
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.setScene(scene);
    }

    /** The stylesheet shared by the window and the dialogs. */
    public static String stylesheet() {
        return JavaFxView.class.getResource("styles.css").toExternalForm();
    }

    @Override
    public void setListener(IViewListener listener) {
        this.listener = listener;
    }

    @Override
    public void showAuthScreen() {
        requireListener();
        mainScreen = null;
        authScreen = new AuthScreen(listener);
        open(authScreen);
    }

    @Override
    public void showMainScreen(Person user) {
        requireListener();
        authScreen = null;
        mainScreen = new MainScreen(stage, user, listener);
        open(mainScreen);
    }

    @Override
    public void displayEvents(List<Event> events) {
        requireMainScreen().showEvents(events);
    }

    @Override
    public void displayParticipants(int eventId, List<Person> participants) {
        requireMainScreen().showParticipants(eventId, participants);
    }

    @Override
    public void displayNotifications(List<Notification> notifications) {
        requireMainScreen().showNotifications(notifications);
    }

    @Override
    public void showMessage(String message) {
        messageLabel.setText(message);
        messageLabel.setVisible(true);
        messageTimer.playFromStart();
    }

    @Override
    public void showError(String error) {
        // an old success message next to a new error would be confusing
        messageLabel.setVisible(false);

        // on the log in screen the error belongs next to the form, elsewhere it needs a dialog
        if (authScreen != null) {
            authScreen.showError(error);
        } else {
            MessageDialogs.showError(stage, error);
        }
    }

    private void open(Parent screen) {
        screenHolder.getChildren().setAll(screen);
        if (!stage.isShowing()) {
            stage.show();
        }
    }

    private void requireListener() {
        if (listener == null) {
            throw new IllegalStateException("Call setListener() before showing a screen.");
        }
    }

    private MainScreen requireMainScreen() {
        if (mainScreen == null) {
            throw new IllegalStateException("Call showMainScreen() before displaying data.");
        }
        return mainScreen;
    }
}
