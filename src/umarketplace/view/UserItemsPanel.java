package umarketplace.view;

import java.awt.*;
import java.awt.event.AWTEventListener;
import java.awt.event.HierarchyEvent;
import java.awt.event.HierarchyListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.InputStream;
import java.net.URL;
import javax.swing.*;
import umarketplace.model.Items;

public class UserItemsPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    public static final int ROW_WIDTH = 408;
    public static final int ROW_HEIGHT = 80;
    public static final int THUMB_SIZE = 72;
    public static final int DIVIDER_THICKNESS = 1;

    private static final Color COLOR_CRIMSON = Color.decode("#af2532");
    private static final Color COLOR_AVAILABLE = new Color(46, 125, 50);
    private static final Color COLOR_RESERVED = new Color(230, 74, 25);
    private static final Color ROW_BG = new Color(246, 246, 246);
    private static final Color ROW_HOVER_BG = new Color(236, 236, 236);
    private static final Color ROW_SELECTED_BG = new Color(225, 225, 225);
    private static final Color ROW_DIVIDER = new Color(0, 0, 0, 0);

    public final JLabel thumbLabel;
    public final JLabel titleLabel;
    public final JLabel statusLabel;

    private Items boundListing;
    private boolean selected = false;
    private boolean hovered = false;
    private Runnable onSelectCallback;
    private AWTEventListener outsideClickListener;

    private final Font regularFont;
    private final Font boldFont;
    private final ImageIcon defaultThumbnail;

    public UserItemsPanel() {
        this.regularFont = loadCustomFont("fonts/HelveticaNowDisplay-Regular.ttf", Font.PLAIN, 20);
        this.boldFont = loadCustomFont("fonts/HelveticaNowDisplay-Bold.ttf", Font.PLAIN, 20);
        this.defaultThumbnail = loadScaledDefaultThumbnail("backgrounds/noImg.png", THUMB_SIZE, THUMB_SIZE);

        setLayout(null);
        setSize(ROW_WIDTH, ROW_HEIGHT);
        setPreferredSize(new Dimension(ROW_WIDTH, ROW_HEIGHT));
        setOpaque(true);
        setBackground(ROW_BG);
        setCursor(new Cursor(Cursor.HAND_CURSOR));

        int thumbX = 4;
        int thumbY = (ROW_HEIGHT - THUMB_SIZE) / 2;
        thumbLabel = new JLabel();
        thumbLabel.setBounds(thumbX, thumbY, THUMB_SIZE, THUMB_SIZE);
        thumbLabel.setOpaque(false);
        thumbLabel.setHorizontalAlignment(SwingConstants.CENTER);
        thumbLabel.setVerticalAlignment(SwingConstants.CENTER);
        add(thumbLabel);

        int textX = thumbX + THUMB_SIZE + 12;
        int textW = ROW_WIDTH - textX - 12;

        titleLabel = new JLabel();
        titleLabel.setBounds(textX, 22, textW, 20);
        titleLabel.setFont(boldFont.deriveFont(Font.PLAIN, 18f));
        titleLabel.setForeground(COLOR_CRIMSON);
        add(titleLabel);

        statusLabel = new JLabel();
        statusLabel.setBounds(textX, 42, textW, 18);
        statusLabel.setFont(regularFont.deriveFont(Font.PLAIN, 14f));
        statusLabel.setForeground(COLOR_CRIMSON);
        add(statusLabel);

        MouseAdapter interactionHandler = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (onSelectCallback != null) {
                    onSelectCallback.run();
                }
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                if (boundListing != null && isVisible() && !hovered) {
                    hovered = true;
                    updateAppearance();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                Point panelPoint = SwingUtilities.convertPoint(
                    e.getComponent(),
                    e.getPoint(),
                    UserItemsPanel.this
                );
                if (!contains(panelPoint)) {
                    hovered = false;
                    updateAppearance();
                }
            }
        };

        addMouseListener(interactionHandler);
        thumbLabel.addMouseListener(interactionHandler);
        titleLabel.addMouseListener(interactionHandler);
        statusLabel.addMouseListener(interactionHandler);

        installOutsideClickListener();
        updateAppearance();
    }

    public UserItemsPanel(Font baseFont) {
        this();
    }

    private void installOutsideClickListener() {
        outsideClickListener = event -> {
            if (!(event instanceof MouseEvent)) {
                return;
            }
            MouseEvent mouseEvent = (MouseEvent) event;
            if (mouseEvent.getID() != MouseEvent.MOUSE_PRESSED) {
                return;
            }
            if (!selected && !hovered) {
                return;
            }
            if (!isShowing()) {
                selected = false;
                hovered = false;
                updateAppearance();
                return;
            }
            Component sourceComp = mouseEvent.getComponent();
            if (sourceComp == null) {
                return;
            }
            Point panelPoint = SwingUtilities.convertPoint(
                sourceComp,
                mouseEvent.getPoint(),
                UserItemsPanel.this
            );
            if (!contains(panelPoint)) {
                selected = false;
                hovered = false;
                updateAppearance();
            }
        };

        addHierarchyListener(new HierarchyListener() {
            @Override
            public void hierarchyChanged(HierarchyEvent e) {
                if ((e.getChangeFlags() & HierarchyEvent.DISPLAYABILITY_CHANGED) != 0) {
                    if (isDisplayable()) {
                        Toolkit.getDefaultToolkit().addAWTEventListener(
                            outsideClickListener,
                            AWTEvent.MOUSE_EVENT_MASK
                        );
                    } else {
                        Toolkit.getDefaultToolkit().removeAWTEventListener(outsideClickListener);
                        selected = false;
                        hovered = false;
                        updateAppearance();
                    }
                }
            }
        });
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

    private ImageIcon loadScaledDefaultThumbnail(String path, int w, int h) {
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

    public void onSelect(Runnable callback) {
        this.onSelectCallback = callback;
    }

    public Items getBoundListing() {
        return boundListing;
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
        updateAppearance();
    }

    public boolean isSelected() {
        return selected;
    }

    public void bindListing(Items listing, ImageIcon scaledThumb) {
        this.boundListing = listing;
        this.hovered = false;
        if (listing == null) {
            thumbLabel.setIcon(null);
            thumbLabel.setText("");
            titleLabel.setText("");
            statusLabel.setText("");
            updateAppearance();
            return;
        }

        titleLabel.setText(listing.getTitle() != null ? listing.getTitle().trim().toUpperCase() : "");

        String statusText = (listing.getStatus() != null && !listing.getStatus().trim().isEmpty())
            ? listing.getStatus().trim().toUpperCase()
            : "AVAILABLE";

        Color statusColor;
        if ("AVAILABLE".equalsIgnoreCase(statusText)) {
            statusColor = COLOR_AVAILABLE;
        } else if ("RESERVED".equalsIgnoreCase(statusText)) {
            statusColor = COLOR_RESERVED;
        } else {
            statusColor = COLOR_CRIMSON;
        }
        statusLabel.setForeground(statusColor);

        Font f = regularFont.deriveFont(Font.PLAIN, 14f);
        statusLabel.setFont(f);
        String fontFamily = (f != null) ? f.getFamily().replace("'", "").replace("\"", "") : "SansSerif";
        String hexColor = String.format("#%06x", statusColor.getRGB() & 0xFFFFFF);

        statusLabel.setText(
            "<html><span style='font-family:\"Segoe UI Symbol\",SansSerif; color:" + hexColor + ";'>&#9432;</span> "
            + "<b style='font-family:\"" + fontFamily + "\",SansSerif; color:" + hexColor + ";'>"
            + escapeHtml(statusText)
            + "</b></html>"
        );

        thumbLabel.setText("");
        if (scaledThumb != null) {
            thumbLabel.setIcon(scaledThumb);
        } else {
            thumbLabel.setIcon(defaultThumbnail);
        }

        updateAppearance();
    }

    private String escapeHtml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private void updateAppearance() {
        if (selected) {
            setBackground(ROW_SELECTED_BG);
            setBorder(BorderFactory.createMatteBorder(2, 2, 2, 2, ROW_SELECTED_BG));
        } else if (hovered) {
            setBackground(ROW_HOVER_BG);
            setBorder(BorderFactory.createMatteBorder(0, 0, DIVIDER_THICKNESS, 0, ROW_DIVIDER));
        } else {
            setBackground(ROW_BG);
            setBorder(BorderFactory.createMatteBorder(0, 0, DIVIDER_THICKNESS, 0, ROW_DIVIDER));
        }
        repaint();
    }
}