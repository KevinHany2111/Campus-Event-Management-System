package view.screen;

import java.util.List;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import model.entity.Notification;

/** The user's notifications, in the order they were received. */
class NotificationsPage extends VBox {

    private final ListView<Notification> listView = new ListView<>();

    NotificationsPage() {
        super(16);
        getStyleClass().add("page");

        Label title = new Label("Notifications");
        title.getStyleClass().add("page-title");
        Label order = new Label("Oldest first");
        order.getStyleClass().add("muted");

        Label empty = new Label("You have no notifications yet.");
        empty.getStyleClass().add("muted");
        listView.setPlaceholder(empty);
        listView.setCellFactory(list -> new NotificationCell());
        VBox.setVgrow(listView, Priority.ALWAYS);

        getChildren().addAll(new VBox(2, title, order), listView);
    }

    void show(List<Notification> notifications) {
        listView.getItems().setAll(notifications);
        // the newest one is at the bottom, so bring it into view
        if (!notifications.isEmpty()) {
            listView.scrollTo(notifications.size() - 1);
        }
    }

    private static class NotificationCell extends ListCell<Notification> {

        private final Label time = new Label();
        private final Label message = new Label();
        private final HBox row = new HBox(24, time, message);

        NotificationCell() {
            time.getStyleClass().add("muted");
            time.setMinWidth(150);
            message.setWrapText(true);
            message.setMinHeight(Region.USE_PREF_SIZE);
            HBox.setHgrow(message, Priority.ALWAYS);
            // wraps long messages instead of scrolling the list sideways
            setPrefWidth(0);
        }

        @Override
        protected void updateItem(Notification notification, boolean empty) {
            super.updateItem(notification, empty);
            if (empty || notification == null) {
                setGraphic(null);
                return;
            }
            time.setText(notification.getTimestamp());
            message.setText(notification.getMessage());
            setGraphic(row);
        }
    }
}
