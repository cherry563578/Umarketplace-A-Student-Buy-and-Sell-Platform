package umarketplace.controller;

import java.util.List;
import javax.swing.JOptionPane;
import umarketplace.model.Notification;
import umarketplace.model.NotificationStore;
import umarketplace.model.User;
import umarketplace.view.NotificationView;

public class NotificationController {

    private final NotificationView view;
    private final NotificationStore store;
    private final User currentUser;
    private final Runnable onReturnHome;
    private final Runnable onOpenProfile;

    public NotificationController(NotificationView view,
                                 NotificationStore store,
                                 Runnable onReturnHome,
                                 Runnable onOpenProfile) {
        this(view, store, null, onReturnHome, onOpenProfile);
    }

    public NotificationController(NotificationView view,
                                 NotificationStore store,
                                 User currentUser,
                                 Runnable onReturnHome,
                                 Runnable onOpenProfile) {
        this.view = view;
        this.store = store;
        this.currentUser = currentUser;
        this.onReturnHome = onReturnHome;
        this.onOpenProfile = onOpenProfile;

        attachListeners();
        refreshAndMarkRead();
    }

    private String activeEmail() {
        return (currentUser != null && currentUser.getEmail() != null)
            ? currentUser.getEmail().trim().toLowerCase()
            : "";
    }

    private void attachListeners() {
        view.homeButton.addActionListener(e -> {
            view.dispose();
            if (onReturnHome != null) {
                onReturnHome.run();
            }
        });

        view.notifButton.addActionListener(e -> refreshAndMarkRead());

        view.profileButton.addActionListener(e -> {
            view.dispose();
            if (onOpenProfile != null) {
                onOpenProfile.run();
            }
        });

        view.helpButton.addActionListener(e ->
            JOptionPane.showMessageDialog(
                view,
                "Notifications record your profile edits and item actions in Philippine Time (PHT).",
                "Help",
                JOptionPane.INFORMATION_MESSAGE
            )
        );
    }

    public void refreshAndMarkRead() {
        String email = activeEmail();
        List<Notification> entries = email.isEmpty() ? store.getAll() : store.getForUser(email);
        view.renderNotifications(entries, System.currentTimeMillis());
        if (email.isEmpty()) {
            store.markAllAsRead();
        } else {
            store.markAllAsRead(email);
        }
    }
}