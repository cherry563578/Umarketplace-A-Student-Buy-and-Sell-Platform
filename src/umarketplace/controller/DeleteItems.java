package umarketplace.controller;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Window;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import umarketplace.model.Items;
import umarketplace.model.ItemsFileStore;
import umarketplace.model.NotificationStore;
import umarketplace.view.UserView;
import umarketplace.model.User;

public class DeleteItems {

    private final UserView userView;
    private final ItemsFileStore store;
    private final NotificationStore notificationStore;
    private final User currentUser;
    private final Runnable onItemsChanged;

    public DeleteItems(UserView userView,
            		ItemsFileStore store,
            		NotificationStore notificationStore,
            		User currentUser,
            		Runnable onItemsChanged) {
    		this.userView = userView;
    		this.store = store;
    		this.notificationStore = notificationStore;
    		this.currentUser = currentUser;
    		this.onItemsChanged = onItemsChanged;
    }

    public void execute() {
        String[] options = {
            "Selected Item",
            "ALL Items",
            "All SOLD Items",
            "All RESERVED Items",
            "Cancel"
        };

        int choice = promptVerticalChoice(options);

        if (choice < 0 || choice == 4) {
            return;
        }

        if (choice == 0) {
            deleteSelectedItem();
        } else if (choice == 1) {
            deleteAllItems();
        } else if (choice == 2) {
            deleteByStatus("SOLD");
        } else if (choice == 3) {
            deleteByStatus("RESERVED");
        }
    }

    private int promptVerticalChoice(String[] options) {
        Window owner = SwingUtilities.getWindowAncestor(userView);
        JDialog dialog = new JDialog(owner, "Delete Item Listings", JDialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel rootPanel = new JPanel();
        rootPanel.setLayout(new BoxLayout(rootPanel, BoxLayout.Y_AXIS));
        rootPanel.setBorder(BorderFactory.createEmptyBorder(18, 10, 18, 10));

        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        headerPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        Icon warningIcon = UIManager.getIcon("OptionPane.warningIcon");
        if (warningIcon != null) {
            headerPanel.add(new JLabel(warningIcon));
        }
        headerPanel.add(new JLabel("Choose which item listing(s) to delete:"));

        rootPanel.add(headerPanel);
        rootPanel.add(Box.createVerticalStrut(10));

        final int[] chosenIndex = { -1 };

        for (int i = 0; i < options.length; i++) {
            final int index = i;
            JButton button = new JButton(options[i]);
            button.setAlignmentX(Component. CENTER_ALIGNMENT);
            int naturalHeight = button.getPreferredSize().height;
            button.setMaximumSize(new Dimension(200, naturalHeight));
            button.addActionListener(e -> {
                chosenIndex[0] = index;
                dialog.dispose();
            });
            rootPanel.add(button);
            if (i < options.length - 1) {
                rootPanel.add(Box.createVerticalStrut(6));
            }
        }

        dialog.setContentPane(rootPanel);
        dialog.pack();
        dialog.setLocationRelativeTo(userView);
        dialog.setVisible(true);

        return chosenIndex[0];
    }

    private String activeOwnerEmail() {
        return (currentUser != null && currentUser.getEmail() != null)
            ? currentUser.getEmail().trim().toLowerCase()
            : "";
    }

    private boolean belongsToCurrentUser(Items item) {
        String owner = activeOwnerEmail();
        if (owner.isEmpty()) return true;
        return item != null
            && item.getSellerStudentEmail() != null
            && item.getSellerStudentEmail().trim().equalsIgnoreCase(owner);
    }
    
    private void deleteSelectedItem() {
        Items selected = userView.getSelectedListing();
        if (selected == null) {
            JOptionPane.showMessageDialog(
                userView,
                "Please select an item listing first.",
                "Delete Item",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        String title = safeValue(selected.getTitle());
        String category = safeValue(selected.getCategory());

        int confirm = JOptionPane.showConfirmDialog(
            userView,
            "Delete \"" + title + "\"?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );

        if (confirm == JOptionPane.YES_OPTION && store.remove(selected)) {
            if (notificationStore != null) {
                notificationStore.addNotification(
                    activeOwnerEmail(),
                    "Item [" + category + "] " + title + " successfully deleted"
                );
            }
            if (onItemsChanged != null) {
                onItemsChanged.run();
            }
        }
    }

    private void deleteAllItems() {
        List<Items> ownedItems = new ArrayList<>();
        for (Items item : store.all()) {
            if (belongsToCurrentUser(item)) {
                ownedItems.add(item);
            }
        }

        if (ownedItems.isEmpty()) {
            JOptionPane.showMessageDialog(
                userView,
                "There are no item listings to delete.",
                "Delete All Items",
                JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        int count = ownedItems.size();
        int confirm = JOptionPane.showConfirmDialog(
            userView,
            "Delete ALL " + count + " of your item listing(s)?",
            "Confirm Mass Delete",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );

        if (confirm == JOptionPane.YES_OPTION) {
            store.removeAll(ownedItems);
            if (notificationStore != null) {
                notificationStore.addNotification(
                    activeOwnerEmail(),
                    "All " + count + " item(s) successfully deleted"
                );
            }
            if (onItemsChanged != null) {
                onItemsChanged.run();
            }
        }
    }

    private void deleteByStatus(String targetStatus) {
        List<Items> matching = new ArrayList<>();
        for (Items item : store.all()) {
            if (item != null
                && belongsToCurrentUser(item)
                && item.getStatus() != null
                && targetStatus.equalsIgnoreCase(item.getStatus().trim())) {
                matching.add(item);
            }
        }

        if (matching.isEmpty()) {
            JOptionPane.showMessageDialog(
                userView,
                "No " + targetStatus + " items found to delete.",
                "Delete " + targetStatus + " Items",
                JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
            userView,
            "Delete all " + matching.size() + " " + targetStatus + " item listing(s)?",
            "Confirm Delete " + targetStatus + " Items",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );

        if (confirm == JOptionPane.YES_OPTION) {
            store.removeAll(matching);
            if (notificationStore != null) {
                notificationStore.addNotification(
                    activeOwnerEmail(),
                    "All " + matching.size() + " " + targetStatus + " item(s) successfully deleted"
                );
            }
            if (onItemsChanged != null) {
                onItemsChanged.run();
            }
        }
    }

    private String safeValue(String value) {
        return (value == null || value.trim().isEmpty()) ? "N/A" : value.trim();
    }
}