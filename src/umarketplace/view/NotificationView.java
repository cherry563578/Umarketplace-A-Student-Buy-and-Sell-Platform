package umarketplace.view;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseWheelEvent;
import java.io.File;
import java.io.InputStream;
import java.net.URL;
import java.util.List;
import javax.swing.*;
import javax.swing.plaf.basic.BasicButtonUI;
import umarketplace.model.Notification;

public class NotificationView extends JFrame {

    private static final long serialVersionUID = 1L;
    private static final int ROW_HEIGHT = 56;
    private static final int SCROLL_STEP_Y = ROW_HEIGHT;

    private static final Color CRIMSON = Color.decode("#af2532");
    private static final Color SUBTITLE_COLOR = new Color(175, 58, 70);
    private static final Color UNREAD_BG = new Color(242, 242, 242);
    private static final Color READ_BG = new Color(255, 255, 255, 0);
    private static final Color ROW_BORDER = new Color(235, 235, 235);

    public final JButton homeButton;
    public final JButton notifButton;
    public final JButton profileButton;
    public final JButton helpButton;

    private final JPanel listContainer;
    private final JScrollPane scrollPane;
    private final Font regularFont;
    private final Font boldFont;

    public NotificationView() {
        this.regularFont = loadCustomFont("fonts/HelveticaNowDisplay-Regular.ttf", Font.PLAIN, 14f);
        this.boldFont = loadCustomFont("fonts/HelveticaNowDisplay-Bold.ttf", Font.BOLD, 16f);

        setTitle("UMarketplace - Notifications");
        setSize(1280, 720);
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        BackgroundPanel bgPanel = new BackgroundPanel("backgrounds/UMarketplaceNotification.jpg");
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

        listContainer = new JPanel();
        listContainer.setLayout(new BoxLayout(listContainer, BoxLayout.Y_AXIS));
        listContainer.setOpaque(false);

        scrollPane = new JScrollPane(
            listContainer,
            ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER,
            ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER
        );
        scrollPane.setBounds(281, 225, 704, 360);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.getViewport().setScrollMode(JViewport.SIMPLE_SCROLL_MODE);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.getVerticalScrollBar().setBlockIncrement(SCROLL_STEP_Y);
        bgPanel.add(scrollPane);

        configureScrolling();
    }

    private void configureScrolling() {
        scrollPane.addMouseWheelListener((MouseWheelEvent e) -> {
            int notches = e.getWheelRotation();
            if (notches != 0) {
                scrollVerticalBy(notches * SCROLL_STEP_Y);
            }
        });

        InputMap inputMap = scrollPane.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap actionMap = scrollPane.getActionMap();

        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_UP, 0), "scrollNotificationsUp");
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, 0), "scrollNotificationsDown");

        actionMap.put("scrollNotificationsUp", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                scrollVerticalBy(-SCROLL_STEP_Y);
            }
        });

        actionMap.put("scrollNotificationsDown", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                scrollVerticalBy(SCROLL_STEP_Y);
            }
        });
    }

    private void scrollVerticalBy(int deltaY) {
        JScrollBar vBar = scrollPane.getVerticalScrollBar();
        int min = vBar.getMinimum();
        int max = Math.max(min, vBar.getMaximum() - vBar.getVisibleAmount());
        int next = Math.max(min, Math.min(max, vBar.getValue() + deltaY));
        vBar.setValue(next);
        listContainer.repaint();
        scrollPane.getViewport().repaint();
    }

    public void renderNotifications(List<Notification> entries, long nowMillis) {
        listContainer.removeAll();

        int rowWidth = Math.max(100, scrollPane.getWidth());
        if (entries == null || entries.isEmpty()) {
            JPanel emptyRow = new JPanel(new BorderLayout());
            emptyRow.setOpaque(false);
            emptyRow.setMinimumSize(new Dimension(rowWidth, 64));
            emptyRow.setPreferredSize(new Dimension(rowWidth, 64));
            emptyRow.setMaximumSize(new Dimension(rowWidth, 64));
            emptyRow.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

            JLabel emptyLabel = new JLabel("No notifications yet.");
            emptyLabel.setFont(regularFont.deriveFont(Font.PLAIN, 15f));
            emptyLabel.setForeground(SUBTITLE_COLOR);
            emptyRow.add(emptyLabel, BorderLayout.CENTER);
            listContainer.add(emptyRow);

            listContainer.setPreferredSize(new Dimension(rowWidth, 64));
        } else {
            for (Notification entry : entries) {
                JPanel row = createNotificationRow(entry, nowMillis, rowWidth);
                listContainer.add(row);
            }
            int totalHeight = entries.size() * ROW_HEIGHT;
            listContainer.setPreferredSize(new Dimension(rowWidth, totalHeight));
        }

        scrollPane.getVerticalScrollBar().setValue(0);
        listContainer.revalidate();
        listContainer.repaint();
        scrollPane.revalidate();
        scrollPane.repaint();
    }

    private JPanel createNotificationRow(Notification entry, long nowMillis, int rowWidth) {
        boolean isUnread = entry.isUnread();

        JPanel row = new JPanel();
        row.setLayout(new BoxLayout(row, BoxLayout.Y_AXIS));
        row.setOpaque(isUnread);
        if (isUnread) {
            row.setBackground(UNREAD_BG);
        } else {
            row.setBackground(READ_BG);
        }
        row.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, ROW_BORDER),
            BorderFactory.createEmptyBorder(10, 25, 10, 14)
        ));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel messageLabel = new JLabel(entry.getMessage());
        messageLabel.setFont(boldFont.deriveFont(Font.PLAIN, 16f));
        messageLabel.setForeground(CRIMSON);
        messageLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel timeLabel = new JLabel(entry.formatTimestampWithRelative(nowMillis));
        timeLabel.setFont(regularFont.deriveFont(Font.PLAIN, 12.5f));
        timeLabel.setForeground(SUBTITLE_COLOR);
        timeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        row.add(messageLabel);
        row.add(Box.createVerticalStrut(3));
        row.add(timeLabel);

        row.setMinimumSize(new Dimension(rowWidth, ROW_HEIGHT));
        row.setPreferredSize(new Dimension(rowWidth, ROW_HEIGHT));
        row.setMaximumSize(new Dimension(rowWidth, ROW_HEIGHT));

        return row;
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

    private static class BackgroundPanel extends JPanel {
        private static final long serialVersionUID = 1L;
        private final Image backgroundImage;

        BackgroundPanel(String imagePath) {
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