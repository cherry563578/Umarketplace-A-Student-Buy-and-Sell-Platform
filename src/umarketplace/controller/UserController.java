package umarketplace.controller;

import java.awt.Component;
import java.awt.Cursor;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import javax.swing.JComponent;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import umarketplace.model.Items;
import umarketplace.model.ItemsFileStore;
import umarketplace.model.NotificationStore;
import umarketplace.model.User;
import umarketplace.model.UsersFileStore;
import umarketplace.util.ExecutionTimer;
import umarketplace.view.NotificationView;
import umarketplace.view.UserView;

public class UserController {

    private final UserView userView;
    private final ItemsFileStore store;
    private final UsersFileStore userStore;
    private final User currentUser;
    private final NotificationStore notificationStore;
    private final Runnable onReturnHome;
    private final Runnable onListingsChanged;

    private final AddItems addItemsAction;
    private final EditItems editItemsAction;
    private final DeleteItems deleteItemsAction;

    public UserController(UserView userView, ItemsFileStore store, Runnable onReturnHome) {
        this(userView, store, null, null, new NotificationStore("data/notifications.txt"), onReturnHome, null);
    }

    public UserController(UserView userView,
                          ItemsFileStore store,
                          Runnable onReturnHome,
                          Runnable onListingsChanged) {
        this(userView, store, null, null, new NotificationStore("data/notifications.txt"), onReturnHome, onListingsChanged);
    }

    public UserController(UserView userView,
                          ItemsFileStore store,
                          UsersFileStore userStore,
                          User currentUser,
                          NotificationStore notificationStore,
                          Runnable onReturnHome,
                          Runnable onListingsChanged) {
        this.userView = userView;
        this.store = store;
        this.userStore = userStore;
        this.currentUser = currentUser;
        this.notificationStore = (notificationStore != null)
            ? notificationStore
            : new NotificationStore("data/notifications.txt");
        this.onReturnHome = onReturnHome;
        this.onListingsChanged = onListingsChanged;

        this.addItemsAction    = new AddItems(userView, store, this.notificationStore, currentUser, this::handleListingsMutated);
        this.editItemsAction   = new EditItems(userView, store, this.notificationStore, currentUser, this::handleListingsMutated);
        this.deleteItemsAction = new DeleteItems(userView, store, this.notificationStore, currentUser, this::handleListingsMutated);

        populateUserFields();
        attachListeners();
        refreshListings();
    }

    private void populateUserFields() {
        if (currentUser == null) return;
        userView.studentIdField.setText(currentUser.getStudentId());
        userView.studentNameField.setText(currentUser.getFullName());
        userView.departmentField.setText(currentUser.getDepartment());
        userView.courseField.setText(currentUser.getCourse());
        userView.emailField.setText(currentUser.getEmail());
        userView.phoneField.setText(currentUser.getPhone());
        userView.facebookField.setText(currentUser.getFacebookName());
    }

    private void attachListeners() {
        Component contentPane = userView.getContentPane();
        if (contentPane instanceof JComponent) {
            ((JComponent) contentPane).setFocusable(true);
        }

        contentPane.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                Component clicked = e.getComponent();
                if (!(clicked instanceof JTextField) && contentPane instanceof JComponent) {
                    contentPane.requestFocusInWindow();
                }
            }
        });

        JTextField[] profileFields = {
            userView.studentIdField,
            userView.studentNameField,
            userView.departmentField,
            userView.courseField,
            userView.emailField,
            userView.phoneField,
            userView.facebookField
        };

        for (int i = 0; i < profileFields.length; i++) {
            final int currentIndex = i;
            final int nextIndex = i + 1;
            final int prevIndex = i - 1;

            profileFields[i].addActionListener(e -> {
                if (nextIndex < profileFields.length) {
                    profileFields[nextIndex].requestFocusInWindow();
                } else {
                    handleSaveChanges();
                }
            });

            profileFields[i].addKeyListener(new KeyAdapter() {
                @Override
                public void keyPressed(KeyEvent e) {
                    if (e.getKeyCode() == KeyEvent.VK_DOWN && nextIndex < profileFields.length) {
                        e.consume();
                        profileFields[nextIndex].requestFocusInWindow();
                    } else if (e.getKeyCode() == KeyEvent.VK_UP && prevIndex >= 0) {
                        e.consume();
                        profileFields[prevIndex].requestFocusInWindow();
                    } else if (e.getKeyCode() == KeyEvent.VK_UP || e.getKeyCode() == KeyEvent.VK_DOWN) {
                        if (currentIndex == 0 && e.getKeyCode() == KeyEvent.VK_UP) {
                            e.consume();
                        } else if (currentIndex == profileFields.length - 1 && e.getKeyCode() == KeyEvent.VK_DOWN) {
                            e.consume();
                        }
                    }
                }
            });
        }

        userView.homeButton.addActionListener(e -> returnToHomepage());
        userView.notifButton.addActionListener(e -> openNotificationView());

        userView.helpButton.addActionListener(e ->
            JOptionPane.showMessageDialog(
                userView,
                "Update your profile details and click Save Changes, or use +, Edit, and Delete on Item Listings.",
                "Help",
                JOptionPane.INFORMATION_MESSAGE
            )
        );

        userView.saveChangesButton.addActionListener(e -> handleSaveChanges());

        userView.addListingButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                handleAddListing();
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                userView.addListingButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                userView.addListingButton.setCursor(Cursor.getDefaultCursor());
            }
        });

        userView.editListingButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                handleEditListing();
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                userView.editListingButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                userView.editListingButton.setCursor(Cursor.getDefaultCursor());
            }
        });

        userView.deleteListingButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                handleDeleteListing();
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                userView.deleteListingButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                userView.deleteListingButton.setCursor(Cursor.getDefaultCursor());
            }
        });
    }

    private void openNotificationView() {
        notificationStore.load();
        NotificationView notifView = new NotificationView();
        new NotificationController(
            notifView,
            notificationStore,
            currentUser,
            this::returnToHomepage,
            () -> {
                refreshListings();
                userView.setVisible(true);
                userView.toFront();
            }
        );
        userView.setVisible(false);
        notifView.setVisible(true);
    }

    private void returnToHomepage() {
        userView.dispose();
        if (onReturnHome != null) {
            onReturnHome.run();
        }
    }

    private void handleSaveChanges() {
        String studentId   = safeValue(userView.studentIdField.getText());
        String studentName = safeValue(userView.studentNameField.getText());
        String department  = safeValue(userView.departmentField.getText());
        String course      = safeValue(userView.courseField.getText());
        String email       = safeValue(userView.emailField.getText());
        String phone       = safeValue(userView.phoneField.getText());
        String facebook    = safeValue(userView.facebookField.getText());

        if (currentUser != null && userStore != null) {
            String oldId       = currentUser.getStudentId();
            String oldName     = currentUser.getFullName();
            String oldDept     = currentUser.getDepartment();
            String oldCourse   = currentUser.getCourse();
            String oldEmail    = currentUser.getEmail();
            String oldPhone    = currentUser.getPhone();
            String oldFacebook = currentUser.getFacebookName();

            User snapshot = new User(
                oldId, oldName, oldDept, oldCourse, oldEmail, oldPhone, oldFacebook, currentUser.getPassword()
            );

            String newId       = "N/A".equals(studentId) ? "" : studentId;
            String newName     = "N/A".equals(studentName) ? "" : studentName;
            String newDept     = "N/A".equals(department) ? "" : department;
            String newCourse   = "N/A".equals(course) ? "" : course;
            String newEmail    = (!"N/A".equals(email) && User.isValidUmindanaoEmail(email))
                ? email.trim().toLowerCase() : oldEmail;
            String newPhone    = "N/A".equals(phone) ? "" : phone;
            String newFacebook = "N/A".equals(facebook) ? "" : facebook;

            currentUser.setStudentId(newId);
            currentUser.setFullName(newName);
            currentUser.setDepartment(newDept);
            currentUser.setCourse(newCourse);
            currentUser.setEmail(newEmail);
            currentUser.setPhone(newPhone);
            currentUser.setFacebookName(newFacebook);

            userStore.updateUser(snapshot, currentUser);

            String notifOwner = newEmail.isEmpty() ? oldEmail : newEmail;
            if (!oldId.equals(newId)) {
                notificationStore.addNotification(notifOwner, "Profile Student ID updated to " + safeValue(newId));
            }
            if (!oldName.equals(newName)) {
                notificationStore.addNotification(notifOwner, "Profile name updated to " + safeValue(newName));
            }
            if (!oldDept.equals(newDept)) {
                notificationStore.addNotification(notifOwner, "Profile department updated to " + safeValue(newDept));
            }
            if (!oldCourse.equals(newCourse)) {
                notificationStore.addNotification(notifOwner, "Profile course updated to " + safeValue(newCourse));
            }
            if (!oldEmail.equalsIgnoreCase(newEmail)) {
                notificationStore.addNotification(notifOwner, "Profile email updated to " + safeValue(newEmail));
            }
            if (!oldPhone.equals(newPhone)) {
                notificationStore.addNotification(notifOwner, "Profile phone number updated to " + safeValue(newPhone));
            }
            if (!oldFacebook.equals(newFacebook)) {
                notificationStore.addNotification(notifOwner, "Profile Facebook account updated to " + safeValue(newFacebook));
            }
        }

        JOptionPane.showMessageDialog(
            userView,
            "Profile updated:\n"
                + "Student ID: " + studentId + "\n"
                + "Student Name: " + studentName + "\n"
                + "Department: " + department + "\n"
                + "Course: " + course + "\n"
                + "Email: " + email + "\n"
                + "Phone Number: " + phone + "\n"
                + "Facebook account: " + facebook,
            "Save Changes",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void handleAddListing()    { addItemsAction.execute(); }
    private void handleEditListing()   { editItemsAction.execute(); }
    private void handleDeleteListing() { deleteItemsAction.execute(); }

    private void handleListingsMutated() {
        refreshListings();
        if (onListingsChanged != null) {
            onListingsChanged.run();
        }
    }

    private int statusPriority(Items item) {
        if (item == null || item.getStatus() == null || item.getStatus().trim().isEmpty()) {
            return 1;
        }
        String normalized = item.getStatus().trim().toUpperCase();
        if ("RESERVED".equals(normalized))  return 0;
        if ("AVAILABLE".equals(normalized)) return 1;
        if ("SOLD".equals(normalized))      return 2;
        return 3;
    }

    private List<Items> getOwnedListings() {
        List<Items> all = store.all();
        if (currentUser == null || currentUser.getEmail().isEmpty()) {
            return new ArrayList<>(all);
        }
        String ownerEmail = currentUser.getEmail().trim().toLowerCase();
        List<Items> owned = new ArrayList<>();
        for (Items item : all) {
            if (item != null && item.getSellerStudentEmail() != null
                && item.getSellerStudentEmail().trim().equalsIgnoreCase(ownerEmail)) {
                owned.add(item);
            }
        }
        return owned;
    }

    private void refreshListings() {
        List<Items> owned = getOwnedListings();
        // MERGE SORT on user's listings
        long sortStart = System.nanoTime();
        umarketplace.util.Algorithms.mergeSort(owned, Comparator.comparingInt(this::statusPriority));
        long sortNanos = System.nanoTime() - sortStart;
        userView.renderUserListings(owned);
        // invokeLater lets the profile window appear before the pop-up does
        SwingUtilities.invokeLater(() -> ExecutionTimer.show(userView, "Merge Sort",
            "Sorted <b>" + owned.size() + "</b> listings by status.", sortNanos));
    }

    private String safeValue(String value) {
        return (value == null || value.trim().isEmpty()) ? "N/A" : value.trim();
    }
}