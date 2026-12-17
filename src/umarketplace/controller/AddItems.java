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

public class AddItems {

    private static final String[] CATEGORIES = {
        "Books",
        "Uniforms",
        "School Supplies",
        "Electronics",
        "Others"
    };

    private final User currentUser;
    private final UserView userView;
    private final ItemsFileStore store;
    private final NotificationStore notificationStore;
    private final Runnable onItemsChanged;

    public AddItems(UserView userView,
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
        JTextField titleField = new JTextField("", 22);
        JComboBox<String> categoryBox = new JComboBox<>(CATEGORIES);
        JTextField statusField = new JTextField("AVAILABLE", 22);
        statusField.setEditable(false);
        JTextField priceField = new JTextField("", 22);
        JTextField conditionField = new JTextField("", 22);

        JTextArea descriptionArea = new JTextArea("", 5, 24);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        JScrollPane descriptionScroll = new JScrollPane(
            descriptionArea,
            JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
            JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );
        descriptionScroll.setPreferredSize(new Dimension(280, 110));

        JTextField photoPathField = new JTextField("", 16);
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
        addFormRow(panel, gbc, row++, "Status:", statusField, GridBagConstraints.HORIZONTAL, 1.0);
        addFormRow(panel, gbc, row++, "Price (PHP):", priceField, GridBagConstraints.HORIZONTAL, 1.0);
        addFormRow(panel, gbc, row++, "Condition:", conditionField, GridBagConstraints.HORIZONTAL, 1.0);
        addFormRow(panel, gbc, row++, "Description:", descriptionScroll, GridBagConstraints.BOTH, 1.0);
        addFormRow(panel, gbc, row++, "Photo (Optional):", photoPanel, GridBagConstraints.HORIZONTAL, 1.0);

        while (true) {
            int option = JOptionPane.showConfirmDialog(
                userView,
                panel,
                "Add Item Listing",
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
            String condition = conditionField.getText().trim().isEmpty() ? "N/A" : conditionField.getText().trim();
            String description = descriptionArea.getText().trim();
            String persistedImage = persistSelectedPhoto(photoPathField.getText().trim());

            String sellerFb = (currentUser != null && !currentUser.getFacebookName().isEmpty())
            	    ? currentUser.getFacebookName()
            	    : defaultIfBlank(userView.facebookField.getText(), "N/A");
            	String sellerEmail = (currentUser != null && !currentUser.getEmail().isEmpty())
            	    ? currentUser.getEmail()
            	    : defaultIfBlank(userView.emailField.getText(), "N/A");
            	String sellerPhone = (currentUser != null && !currentUser.getPhone().isEmpty())
            	    ? currentUser.getPhone()
            	    : defaultIfBlank(userView.phoneField.getText(), "N/A");

            Items created = new Items(
                generateNextItemId(),
                category,
                title,
                "AVAILABLE",
                price,
                persistedImage,
                sellerFb,
                sellerEmail,
                sellerPhone,
                condition,
                description
            );

            // Add to store (updates Dynamic Array, HashMap, and Set)
            if (!store.add(created)) {
                JOptionPane.showMessageDialog(
                    userView,
                    "An item with this ID already exists. Please try again.",
                    "Duplicate ID Error",
                    JOptionPane.ERROR_MESSAGE
                );
                continue;
            }

            if (notificationStore != null) {
                notificationStore.addNotification(
                    sellerEmail,
                    "Item [" + category + "] " + title + " successfully added"
                );
            }
            if (onItemsChanged != null) {
                onItemsChanged.run();
            }
            return;
        }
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

    // Updated ID Generation: Uses the HashSet in ItemsFileStore for O(1) checking
    private String generateNextItemId() {
        int n = 1;
        while (store.existsId(String.format("L%03d", n))) {
            n++;
        }
        return String.format("L%03d", n);
    }

    private String defaultIfBlank(String candidate, String fallback) {
        if (candidate == null || candidate.trim().isEmpty()) {
            return fallback;
        }
        return candidate.trim();
    }
}