package umarketplace.view;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.GraphicsEnvironment;
import java.awt.Image;
import java.io.File;
import java.io.InputStream;
import java.net.URL;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.plaf.basic.BasicButtonUI;
import umarketplace.model.Items;

public class ItemView extends JFrame {

    private static final long serialVersionUID = 1L;

    private static final Color CRIMSON = Color.decode("#af2532");
    private final Items listing;

    public JButton homeButton;
    public JButton notifButton;
    public JButton profileButton;
    public JButton helpButton;
    public JButton backButton;

    public JLabel imageLabel;
    public JLabel titleLabel;
    public JLabel categoryStatusLabel;
    public JLabel priceLabel;
    public JLabel conditionHeadingLabel;
    public JLabel conditionValueLabel;
    public JLabel descriptionHeadingLabel;
    public JLabel descriptionValueLabel;

    public JLabel sellerHeadingLabel;
    public JLabel facebookLabel;
    public JLabel facebookValueLabel;
    public JLabel emailHeadingLabel;
    public JLabel emailValueLabel;
    public JLabel contactLabel;
    public JLabel contactValueLabel;

    private final Font regularFont;
    private final Font boldFont;

    public ItemView() {
        this(null);
    }

    public ItemView(Items listing) {
        this.listing = listing;

        this.regularFont = loadCustomFont("fonts/HelveticaNowDisplay-Regular.ttf", Font.PLAIN, 15f);
        this.boldFont = loadCustomFont("fonts/HelveticaNowDisplay-Bold.ttf", Font.PLAIN, 16f);

        setTitle("UMarketplace - Listing Details");
        setSize(1280, 720);
        setResizable(false);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        BackgroundPanel bgPanel = new BackgroundPanel("backgrounds/ListingDetails.jpg");
        bgPanel.setLayout(null);
        setContentPane(bgPanel);

        // --- TOP NAV BUTTONS ---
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

        backButton = createTransparentButton();
        backButton.setBounds(614, 563, 52, 52);
        bgPanel.add(backButton);

        // --- ITEM IMAGE ---
        imageLabel = new JLabel();
        imageLabel.setBounds(77, 245, 300, 283);
        imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        imageLabel.setVerticalAlignment(SwingConstants.CENTER);
        bgPanel.add(imageLabel);

        // --- LEFT COLUMN: ITEM DETAILS ---
        titleLabel = new JLabel();
        titleLabel.setFont(boldFont.deriveFont(Font.PLAIN, 30f));
        titleLabel.setForeground(CRIMSON);
        titleLabel.setBounds(400, 268, 370, 36);
        bgPanel.add(titleLabel);

        categoryStatusLabel = new JLabel();
        categoryStatusLabel.setFont(regularFont.deriveFont(Font.PLAIN, 18f));
        categoryStatusLabel.setForeground(Color.decode("#737373"));
        categoryStatusLabel.setBounds(400, 310, 370, 24);
        bgPanel.add(categoryStatusLabel);

        priceLabel = new JLabel();
        priceLabel.setFont(boldFont.deriveFont(Font.PLAIN, 30f));
        priceLabel.setForeground(CRIMSON);
        priceLabel.setBounds(400, 340, 370, 34);
        bgPanel.add(priceLabel);

        conditionHeadingLabel = new JLabel("Condition");
        conditionHeadingLabel.setFont(boldFont.deriveFont(Font.PLAIN, 18f));
        conditionHeadingLabel.setForeground(CRIMSON);
        conditionHeadingLabel.setBounds(400, 382, 115, 24);
        bgPanel.add(conditionHeadingLabel);

        conditionValueLabel = new JLabel();
        conditionValueLabel.setFont(regularFont.deriveFont(Font.PLAIN, 18f));
        conditionValueLabel.setForeground(CRIMSON);
        conditionValueLabel.setBounds(530, 382, 247, 24);
        bgPanel.add(conditionValueLabel);

        descriptionHeadingLabel = new JLabel("Description");
        descriptionHeadingLabel.setFont(boldFont.deriveFont(Font.PLAIN, 18f));
        descriptionHeadingLabel.setForeground(CRIMSON);
        descriptionHeadingLabel.setBounds(400, 420, 115, 24);
        bgPanel.add(descriptionHeadingLabel);

        descriptionValueLabel = new JLabel();
        descriptionValueLabel.setFont(regularFont.deriveFont(Font.PLAIN, 18f));
        descriptionValueLabel.setForeground(CRIMSON);
        descriptionValueLabel.setVerticalAlignment(SwingConstants.TOP);
        descriptionValueLabel.setBounds(530, 420, 250, 110);
        bgPanel.add(descriptionValueLabel);

        // --- RIGHT COLUMN: SELLER INFORMATION ---
        sellerHeadingLabel = new JLabel("Seller Information");
        sellerHeadingLabel.setFont(boldFont.deriveFont(Font.PLAIN, 30f));
        sellerHeadingLabel.setForeground(CRIMSON);
        sellerHeadingLabel.setBounds(845, 270, 280, 34);
        bgPanel.add(sellerHeadingLabel);

        facebookLabel = new JLabel("Facebook name:");
        facebookLabel.setFont(boldFont.deriveFont(Font.PLAIN, 18f));
        facebookLabel.setForeground(CRIMSON);
        facebookLabel.setBounds(818, 336, 150, 24);
        bgPanel.add(facebookLabel);

        facebookValueLabel = new JLabel();
        facebookValueLabel.setFont(regularFont.deriveFont(Font.PLAIN, 18f));
        facebookValueLabel.setForeground(CRIMSON);
        facebookValueLabel.setBounds(959, 336, 243, 24);
        bgPanel.add(facebookValueLabel);

        emailHeadingLabel = new JLabel("Student email:");
        emailHeadingLabel.setFont(boldFont.deriveFont(Font.PLAIN, 18f));
        emailHeadingLabel.setForeground(CRIMSON);
        emailHeadingLabel.setBounds(818, 372, 390, 22);
        bgPanel.add(emailHeadingLabel);

        emailValueLabel = new JLabel();
        emailValueLabel.setFont(regularFont.deriveFont(Font.PLAIN, 18f));
        emailValueLabel.setForeground(CRIMSON);
        emailValueLabel.setBounds(818, 394, 390, 24);
        bgPanel.add(emailValueLabel);

        contactLabel = new JLabel("Contact Number:");
        contactLabel.setFont(boldFont.deriveFont(Font.PLAIN, 18f));
        contactLabel.setForeground(CRIMSON);
        contactLabel.setBounds(818, 430, 155, 24);
        bgPanel.add(contactLabel);

        contactValueLabel = new JLabel();
        contactValueLabel.setFont(regularFont.deriveFont(Font.PLAIN, 18f));
        contactValueLabel.setForeground(CRIMSON);
        contactValueLabel.setBounds(963, 430, 238, 24);
        bgPanel.add(contactValueLabel);

        bindListing(listing);
    }

    public void bindListing(Items item) {
        if (item == null) {
            imageLabel.setIcon(null);
            titleLabel.setText("");
            categoryStatusLabel.setText("");
            priceLabel.setText("");
            conditionValueLabel.setText("");
            descriptionValueLabel.setText("");
            facebookValueLabel.setText("");
            emailValueLabel.setText("");
            contactValueLabel.setText("");
            return;
        }

        imageLabel.setIcon(loadScaledIcon(item.getImagePath(), imageLabel.getWidth(), imageLabel.getHeight()));

        String title = safeText(item.getTitle(), "N/A");
        String category = safeText(item.getCategory(), "N/A");
        String status = safeText(item.getStatus(), "N/A");
        String condition = safeText(item.getCondition(), "N/A");
        String description = safeText(item.getDescription(), "N/A");
        String fbName = safeText(item.getSellerFacebookName(), "N/A");
        String email = safeText(item.getSellerStudentEmail(), "N/A");
        String contact = safeText(item.getSellerContactNumber(), "N/A");

        titleLabel.setText(title);
        categoryStatusLabel.setText(category + "  \u2022  " + status);
        priceLabel.setText(String.format("PHP %,.0f", item.getPrice()));
        conditionValueLabel.setText(condition);

        String fontFamily = regularFont.getFamily().replace("'", "");
        descriptionValueLabel.setText(
            "<html><div style='width:190px; overflow-wrap:anywhere; word-break:break-word; font-family:\""
            + fontFamily + "\",SansSerif;'>"
            + escapeHtml(description)
            + "</div></html>"
        );

        facebookValueLabel.setText(fbName);
        emailValueLabel.setText(email);
        contactValueLabel.setText(contact);
    }

    private String safeText(String value, String fallback) {
        return (value == null || value.trim().isEmpty()) ? fallback : value.trim();
    }

    private String escapeHtml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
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

    public Items getListing() {
        return listing;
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

    private Font loadCustomFont(String path, int style, float size) {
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
                return loaded.deriveFont(style, size);
            }
        } catch (Exception ex) {
        }
        return new Font("SansSerif", style, Math.round(size));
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