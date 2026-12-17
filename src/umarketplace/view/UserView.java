package umarketplace.view;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.io.File;
import java.io.InputStream;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.plaf.basic.BasicButtonUI;
import umarketplace.model.Items;

public class UserView extends JFrame {

    private static final long serialVersionUID = 1L;
    public static final int VISIBLE_ROWS = 4;
    private static final int ROW_GAP_Y = 4;
    private static final int SCROLL_VIEWPORT_HEIGHT =
        (VISIBLE_ROWS * UserItemsPanel.ROW_HEIGHT) + ((VISIBLE_ROWS - 1) * ROW_GAP_Y);
    private static final Color PROFILE_TEXT_COLOR = Color.decode("#737373");

    public JButton homeButton;
    public JButton notifButton;
    public JButton profileButton;
    public JButton helpButton;

    public JTextField studentIdField;
    public JTextField studentNameField;
    public JTextField departmentField;
    public JTextField courseField;
    public JTextField emailField;
    public JTextField phoneField;
    public JTextField facebookField;

    public JButton saveChangesButton;
    public JButton addListingButton;
    public JButton editListingButton;
    public JButton deleteListingButton;

    public final List<UserItemsPanel> listingRows = new ArrayList<>();
    private final JPanel listingsListPanel;
    private final JScrollPane listingsScrollPane;
    private Items selectedListing;

    private final Font customBaseFont;

    private Font loadCustomFont(String path) {
        try {
            Font loaded = null;
            File file = new File(path);
            if (file.exists()) {
                loaded = Font.createFont(Font.TRUETYPE_FONT, file);
            } else {
                String normalized = path.startsWith("/") ? path : "/" + path;
                URL url = getClass().getResource(normalized);
                if (url != null) {
                    try (InputStream is = url.openStream()) {
                        loaded = Font.createFont(Font.TRUETYPE_FONT, is);
                    }
                }
            }
            if (loaded != null) {
                GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(loaded);
                return loaded;
            }
        } catch (Exception ex) {
        }
        return null;
    }

    private Font resolveUiFont(int style, float size) {
        if (customBaseFont != null) {
            return customBaseFont.deriveFont(style, size);
        }
        Font base = UIManager.getFont("Label.font");
        if (base != null) {
            return base.deriveFont(style, size);
        }
        return new Font("SansSerif", style, Math.round(size));
    }

    public UserView() {
        this.customBaseFont = loadCustomFont("fonts/HelveticaNowDisplay-Regular.ttf");

        setTitle("UMarketplace - User Profile");
        setSize(1280, 720);
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        BackgroundPanel bgPanel = new BackgroundPanel("backgrounds/UMarketplaceProfile.jpg");
        bgPanel.setLayout(null);
        setContentPane(bgPanel);

        homeButton = createTransparentButton();
        homeButton.setBounds(560, 50, 46, 44);
        bgPanel.add(homeButton);

        notifButton = createTransparentButton();
        notifButton.setBounds(630, 50, 58, 44);
        bgPanel.add(notifButton);

        profileButton = createTransparentButton();
        profileButton.setBounds(695, 50, 65, 44);
        bgPanel.add(profileButton);

        helpButton = createTransparentButton();
        helpButton.setBounds(1168, 40, 70, 54);
        bgPanel.add(helpButton);

        JPanel profileCard = new JPanel(null);
        profileCard.setBounds(40, 140, 740, 434);
        profileCard.setOpaque(false);
        bgPanel.add(profileCard);

        studentIdField = createProfileField(profileCard, 68);
        studentNameField = createProfileField(profileCard, 113);
        departmentField = createProfileField(profileCard, 157);
        courseField = createProfileField(profileCard, 203);
        emailField = createProfileField(profileCard, 248);
        phoneField = createProfileField(profileCard, 293);
        facebookField = createProfileField(profileCard, 339);

        saveChangesButton = createTransparentButton();
        saveChangesButton.setBounds(195, 559, 398, 50);
        bgPanel.add(saveChangesButton);

        JPanel listingsCard = new JPanel(null);
        listingsCard.setBounds(812, 140, 428, 508);
        listingsCard.setOpaque(false);
        bgPanel.add(listingsCard);

        addListingButton = createTransparentButton();
        addListingButton.setBounds(1044, 155, 42, 42);
        bgPanel.add(addListingButton);
        bgPanel.setComponentZOrder(addListingButton, 0);

        editListingButton = createTransparentButton();
        editListingButton.setBounds(1104, 155, 42, 42);
        bgPanel.add(editListingButton);
        bgPanel.setComponentZOrder(editListingButton, 0);

        deleteListingButton = createTransparentButton();
        deleteListingButton.setBounds(1164, 155, 42, 42);
        bgPanel.add(deleteListingButton);
        bgPanel.setComponentZOrder(deleteListingButton, 0);

        listingsListPanel = new JPanel(null);
        listingsListPanel.setOpaque(false);

        listingsScrollPane = new JScrollPane(
            listingsListPanel,
            ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER,
            ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER
        );
        listingsScrollPane.setBounds(0, 74, 428, SCROLL_VIEWPORT_HEIGHT);
        listingsScrollPane.setBorder(BorderFactory.createEmptyBorder());
        listingsScrollPane.setOpaque(false);
        listingsScrollPane.getViewport().setOpaque(false);
        listingsScrollPane.getVerticalScrollBar().setUnitIncrement(16);
        listingsScrollPane.getVerticalScrollBar().setBlockIncrement(UserItemsPanel.ROW_HEIGHT + ROW_GAP_Y);
        listingsCard.add(listingsScrollPane);

        configureArrowKeyScrolling();
    }

    private void configureArrowKeyScrolling() {
        int stepY = UserItemsPanel.ROW_HEIGHT + ROW_GAP_Y;
        InputMap inputMap = listingsScrollPane.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap actionMap = listingsScrollPane.getActionMap();

        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_UP, 0), "scrollListingsUp");
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, 0), "scrollListingsDown");

        actionMap.put("scrollListingsUp", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                if (isProfileTextFieldFocused()) {
                    return;
                }
                scrollVerticalBy(-stepY);
            }
        });

        actionMap.put("scrollListingsDown", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                if (isProfileTextFieldFocused()) {
                    return;
                }
                scrollVerticalBy(stepY);
            }
        });
    }

    private boolean isProfileTextFieldFocused() {
        Component focusOwner = KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusOwner();
        return focusOwner instanceof JTextField;
    }

    private void scrollVerticalBy(int deltaY) {
        JScrollBar vBar = listingsScrollPane.getVerticalScrollBar();
        int min = vBar.getMinimum();
        int max = Math.max(min, vBar.getMaximum() - vBar.getVisibleAmount());
        int next = Math.max(min, Math.min(max, vBar.getValue() + deltaY));
        vBar.setValue(next);
    }

    private JTextField createProfileField(JPanel parent, int yPos) {
        JTextField field = new JTextField();
        field.setBounds(210, yPos + 6, 484, 32);
        field.setFont(resolveUiFont(Font.PLAIN, 16f));
        field.setForeground(PROFILE_TEXT_COLOR);
        field.setOpaque(false);
        field.setBackground(new Color(0, 0, 0, 0));
        field.setCaretColor(PROFILE_TEXT_COLOR);
        field.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));
        parent.add(field);
        return field;
    }

    public void selectRow(int index) {
        if (index >= 0 && index < listingRows.size()) {
            UserItemsPanel clickedRow = listingRows.get(index);
            Items clickedListing = clickedRow.getBoundListing();
            if (clickedRow.isSelected() && clickedListing != null && clickedListing.equals(selectedListing)) {
                selectedListing = null;
                for (UserItemsPanel row : listingRows) {
                    row.setSelected(false);
                }
                return;
            }
        }

        selectedListing = null;
        for (int i = 0; i < listingRows.size(); i++) {
            UserItemsPanel row = listingRows.get(i);
            boolean isMatch = (i == index) && row.isVisible() && row.getBoundListing() != null;
            row.setSelected(isMatch);
            if (isMatch) {
                selectedListing = row.getBoundListing();
                listingsListPanel.scrollRectToVisible(row.getBounds());
            }
        }
    }

    public Items getSelectedListing() {
        return selectedListing;
    }

    public void renderUserListings(List<Items> items) {
        selectedListing = null;
        int count = (items != null) ? items.size() : 0;

        while (listingRows.size() < count) {
            final int idx = listingRows.size();
            UserItemsPanel row = new UserItemsPanel(customBaseFont);
            row.onSelect(() -> selectRow(idx));
            listingsListPanel.add(row);
            listingRows.add(row);
        }

        int stepY = UserItemsPanel.ROW_HEIGHT + ROW_GAP_Y;
        for (int i = 0; i < listingRows.size(); i++) {
            UserItemsPanel row = listingRows.get(i);
            row.setSelected(false);
            if (i < count) {
                Items item = items.get(i);
                row.setBounds(0, i * stepY, UserItemsPanel.ROW_WIDTH, UserItemsPanel.ROW_HEIGHT);
                ImageIcon icon = loadScaledIcon(
                    item.getImagePath(),
                    UserItemsPanel.THUMB_SIZE,
                    UserItemsPanel.THUMB_SIZE
                );
                row.bindListing(item, icon);
                row.setVisible(true);
            } else {
                row.bindListing(null, null);
                row.setVisible(false);
            }
        }

        int totalHeight = (count > 0) ? (count * stepY - ROW_GAP_Y) : 0;
        listingsListPanel.setPreferredSize(new Dimension(UserItemsPanel.ROW_WIDTH, totalHeight));
        listingsListPanel.revalidate();
        listingsListPanel.repaint();
        listingsScrollPane.revalidate();
        listingsScrollPane.repaint();
    }

    private ImageIcon loadScaledIcon(String path, int w, int h) {
        if (path == null || path.trim().isEmpty() || w <= 0 || h <= 0) {
            return null;
        }
        ImageIcon raw = new ImageIcon(path);
        if (raw.getIconWidth() <= 0) {
            String normalized = path.startsWith("/") ? path : "/" + path;
            URL url = getClass().getResource(normalized);
            if (url != null) {
                raw = new ImageIcon(url);
            }
        }
        if (raw.getIconWidth() <= 0) {
            return null;
        }
        Image scaled = raw.getImage().getScaledInstance(w, h, Image.SCALE_SMOOTH);
        return new ImageIcon(scaled);
    }

    private JButton createTransparentButton() {
        JButton button = new JButton();
        button.setUI(new BasicButtonUI());
        button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    class BackgroundPanel extends JPanel {
        private static final long serialVersionUID = 1L;
        private final Image backgroundImage;

        public BackgroundPanel(String imagePath) {
            ImageIcon raw = new ImageIcon(imagePath);
            if (raw.getIconWidth() <= 0) {
                String normalized = imagePath.startsWith("/") ? imagePath : "/" + imagePath;
                URL url = getClass().getResource(normalized);
                if (url != null) {
                    raw = new ImageIcon(url);
                }
            }
            backgroundImage = raw.getImage();
        }
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (backgroundImage != null) {
                g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
            }
        }
    }
}