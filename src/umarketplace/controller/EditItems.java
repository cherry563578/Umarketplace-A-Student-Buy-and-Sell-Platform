package umarketplace.controller;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.filechooser.FileSystemView;
import umarketplace.model.Items;
import umarketplace.model.ItemsFileStore;
import umarketplace.model.NotificationStore;
import umarketplace.view.UserView;
import umarketplace.model.User;

public class EditItems {

    private static final String[] CATEGORIES = {
        "Books",
        "Uniforms",
        "School Supplies",
        "Electronics",
        "Others"
    };

    private static final String[] STATUSES = {
        "AVAILABLE",
        "RESERVED",
        "SOLD"
    };

    private final UserView userView;
    private final ItemsFileStore store;
    private final NotificationStore notificationStore;
    private final User currentUser;
    private final Runnable onItemsChanged;

    public EditItems(UserView userView,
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
        Items selected = userView.getSelectedListing();
        if (selected == null) {
            JOptionPane.showMessageDialog(
                userView,
                "Please select an item listing first.",
                "Edit Listing",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        JTextField titleField = new JTextField(selected.getTitle(), 22);
        JComboBox<String> categoryBox = new JComboBox<>(CATEGORIES);
        if (selected.getCategory() != null) {
            categoryBox.setSelectedItem(selected.getCategory());
        }

        JComboBox<String> statusBox = new JComboBox<>(STATUSES);
        if (selected.getStatus() != null) {
            statusBox.setSelectedItem(selected.getStatus().trim().toUpperCase());
        }

        String initialPrice = (selected.getPrice() % 1 == 0)
            ? String.valueOf((long) selected.getPrice())
            : String.valueOf(selected.getPrice());
        JTextField priceField = new JTextField(initialPrice, 22);
        JTextField conditionField = new JTextField(selected.getCondition(), 22);

        JTextArea descriptionArea = new JTextArea(selected.getDescription(), 5, 24);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        JScrollPane descriptionScroll = new JScrollPane(
            descriptionArea,
            JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
            JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );
        descriptionScroll.setPreferredSize(new Dimension(280, 110));

        String currentPhoto = selected.getImagePath() != null ? selected.getImagePath() : "";
        JTextField photoPathField = new JTextField(currentPhoto, 16);
        photoPathField.setEditable(false);

        JButton browseButton = new JButton("Photo...");
        browseButton.addActionListener(e -> openPhotoChooser(photoPathField));

        JButton clearPhotoButton = new JButton("Clear");
        clearPhotoButton.addActionListener(e -> photoPathField.setText(""));

        JPanel photoPanel = new JPanel(new BorderLayout(4, 0));
        photoPanel.add(photoPathField, BorderLayout.CENTER);
        JPanel photoButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        photoButtons.add(browseButton);
        photoButtons.add(clearPhotoButton);
        photoPanel.add(photoButtons, BorderLayout.EAST);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        int row = 0;
        addFormRow(panel, gbc, row++, "Item Title:", titleField, GridBagConstraints.HORIZONTAL, 1.0);
        addFormRow(panel, gbc, row++, "Category:", categoryBox, GridBagConstraints.HORIZONTAL, 1.0);
        addFormRow(panel, gbc, row++, "Status:", statusBox, GridBagConstraints.HORIZONTAL, 1.0);
        addFormRow(panel, gbc, row++, "Price (PHP):", priceField, GridBagConstraints.HORIZONTAL, 1.0);
        addFormRow(panel, gbc, row++, "Condition:", conditionField, GridBagConstraints.HORIZONTAL, 1.0);
        addFormRow(panel, gbc, row++, "Description:", descriptionScroll, GridBagConstraints.BOTH, 1.0);
        addFormRow(panel, gbc, row++, "Photo (Optional):", photoPanel, GridBagConstraints.HORIZONTAL, 1.0);

        while (true) {
            int option = JOptionPane.showConfirmDialog(
                userView,
                panel,
                "Edit Item Listing",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
            );

            if (option != JOptionPane.OK_OPTION) {
                return;
            }

            String title = titleField.getText().trim();
            if (title.isEmpty()) {
                JOptionPane.showMessageDialog(
                    userView,
                    "Please enter an item title.",
                    "Validation Error",
                    JOptionPane.WARNING_MESSAGE
                );
                continue;
            }

            double price;
            try {
                price = Double.parseDouble(priceField.getText().trim().replace(",", ""));
                if (price < 0) {
                    throw new NumberFormatException("Negative price");
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(
                    userView,
                    "Please enter a valid non-negative number for price.",
                    "Validation Error",
                    JOptionPane.WARNING_MESSAGE
                );
                continue;
            }

            String category = (String) categoryBox.getSelectedItem();
            String status = ((String) statusBox.getSelectedItem()).trim().toUpperCase();
            String condition = conditionField.getText().trim().isEmpty() ? "N/A" : conditionField.getText().trim();
            String description = descriptionArea.getText().trim();
            String rawImage = photoPathField.getText().trim();
            String persistedImage = rawImage.equals(currentPhoto)
                ? rawImage
                : persistSelectedPhoto(rawImage);

            String itemLabel = (selected.getTitle() != null && !selected.getTitle().trim().isEmpty())
                ? selected.getTitle().trim().toLowerCase(Locale.ROOT)
                : title.toLowerCase(Locale.ROOT);

            boolean titleChanged = !safeEquals(selected.getTitle(), title);
            boolean categoryChanged = !safeEquals(selected.getCategory(), category);
            boolean statusChanged = !safeEquals(selected.getStatus(), status);
            boolean priceChanged = Double.compare(selected.getPrice(), price) != 0;
            boolean conditionChanged = !safeEquals(selected.getCondition(), condition);
            boolean descriptionChanged = !safeEquals(selected.getDescription(), description);
            boolean photoChanged = !safeEquals(selected.getImagePath(), persistedImage);

            selected.setTitle(title);
            selected.setCategory(category);
            selected.setStatus(status);
            selected.setPrice(price);
            selected.setCondition(condition);
            selected.setDescription(description);
            selected.setImagePath(persistedImage);

            // update HashMaps, Sets, and save to file
            store.refreshItem(selected);
            
            String ownerEmail = (currentUser != null && !currentUser.getEmail().trim().isEmpty())
            	    ? currentUser.getEmail().trim().toLowerCase(Locale.ROOT)
            	    : (selected.getSellerStudentEmail() == null ? "" : selected.getSellerStudentEmail().trim().toLowerCase(Locale.ROOT));
            
            if (notificationStore != null) {
                if (titleChanged) {
                    notificationStore.addNotification(ownerEmail, "Item [" + category + "] " + itemLabel + " title successfully updated to " + title);
                }
                if (categoryChanged) {
                    notificationStore.addNotification(ownerEmail, "Item [" + category + "] " + itemLabel + " category successfully updated to " + category);
                }
                if (statusChanged) {
                    notificationStore.addNotification(ownerEmail, "Item [" + category + "] " + itemLabel + " status successfully updated to " + status);
                }
                if (priceChanged) {
                    notificationStore.addNotification(ownerEmail, "Item [" + category + "] " + itemLabel + " price successfully updated to " + price);
                }
                if (conditionChanged) {
                    notificationStore.addNotification(ownerEmail, "Item [" + category + "] " + itemLabel + " condition successfully updated");
                }
                if (descriptionChanged) {
                    notificationStore.addNotification(ownerEmail, "Item [" + category + "] " + itemLabel + " description successfully updated");
                }
                if (photoChanged) {
                    notificationStore.addNotification(ownerEmail, "Item [" + category + "] " + itemLabel + " photo successfully updated");
                }
            }

            if (onItemsChanged != null) {
                onItemsChanged.run();
            }
            return;
        }
    }

    private boolean safeEquals(String a, String b) {
        String left = (a == null) ? "" : a.trim();
        String right = (b == null) ? "" : b.trim();
        return left.equals(right);
    }

    private void openPhotoChooser(JTextField photoPathField) {
        File downloadsDir = resolveDownloadsDirectory();
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Select Item Photo");
        chooser.setAcceptAllFileFilterUsed(false);
        chooser.setFileFilter(new FileNameExtensionFilter(
            "Images (JPG, PNG)", "jpg", "jpeg", "png"
        ));
        if (downloadsDir != null && downloadsDir.exists() && downloadsDir.isDirectory()) {
            chooser.setCurrentDirectory(downloadsDir);
        }
        int result = chooser.showOpenDialog(userView);
        if (result == JFileChooser.APPROVE_OPTION && chooser.getSelectedFile() != null) {
            File selected = chooser.getSelectedFile();
            if (!isJpgOrPng(selected)) {
                JOptionPane.showMessageDialog(
                    userView,
                    "Please select a JPG or PNG image file.",
                    "Invalid File Type",
                    JOptionPane.WARNING_MESSAGE
                );
                return;
            }
            photoPathField.setText(selected.getAbsolutePath());
        }
    }

    private boolean isJpgOrPng(File file) {
        String name = file.getName().toLowerCase(Locale.ROOT);
        return name.endsWith(".jpg") || name.endsWith(".jpeg") || name.endsWith(".png");
    }

    private File resolveDownloadsDirectory() {
        String userHome = System.getProperty("user.home");
        if (userHome != null && !userHome.trim().isEmpty()) {
            File directDownloads = new File(userHome.trim(), "Downloads");
            if (directDownloads.exists() && directDownloads.isDirectory()) {
                return directDownloads;
            }
            File oneDriveDownloads = new File(userHome.trim() + File.separator + "OneDrive", "Downloads");
            if (oneDriveDownloads.exists() && oneDriveDownloads.isDirectory()) {
                return oneDriveDownloads;
            }
        }
        File defaultHome = FileSystemView.getFileSystemView().getHomeDirectory();
        if (defaultHome != null) {
            File homeDownloads = new File(defaultHome, "Downloads");
            if (homeDownloads.exists() && homeDownloads.isDirectory()) {
                return homeDownloads;
            }
        }
        return null;
    }

    private void addFormRow(JPanel panel, GridBagConstraints gbc, int row, String labelText,
                            Component field, int fill, double weightY) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.0;
        gbc.weighty = weightY;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = (fill == GridBagConstraints.BOTH) ? GridBagConstraints.NORTHWEST : GridBagConstraints.WEST;
        panel.add(new JLabel(labelText), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.fill = fill;
        panel.add(field, gbc);
    }

    private String persistSelectedPhoto(String rawPath) {
        if (rawPath == null || rawPath.trim().isEmpty()) {
            return "";
        }
        String trimmed = rawPath.trim();
        Path source = Paths.get(trimmed);
        if (!Files.exists(source)) {
            return trimmed;
        }
        try {
            Path imagesDir = Paths.get("data", "images");
            Files.createDirectories(imagesDir);
            String fileName = System.currentTimeMillis() + "_" + source.getFileName().toString();
            Path destination = imagesDir.resolve(fileName);
            Files.copy(source, destination, StandardCopyOption.REPLACE_EXISTING);
            return destination.toString().replace('\\', '/');
        } catch (IOException ex) {
            return trimmed;
        }
    }
}