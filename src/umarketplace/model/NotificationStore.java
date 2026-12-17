package umarketplace.model;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class NotificationStore {

    private final Path filePath;
    private final List<Notification> entries = new ArrayList<>();

    public NotificationStore(String filePathStr) {
        this.filePath = Paths.get(filePathStr);
        load();
    }

    public synchronized void load() {
        entries.clear();
        try {
            if (!Files.exists(filePath)) {
                return;
            }
            try (BufferedReader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
                String line;
                while ((line = reader.readLine()) != null) {
                    Notification entry = Notification.fromFileLine(line);
                    if (entry != null) {
                        entries.add(entry);
                    }
                }
            }
            entries.sort(Comparator.comparingLong(Notification::getTimestampMillis).reversed());
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    public synchronized void save() {
        try {
            if (filePath.getParent() != null) {
                Files.createDirectories(filePath.getParent());
            }
            try (BufferedWriter writer = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8)) {
                for (Notification entry : entries) {
                    writer.write(entry.toFileLine());
                    writer.newLine();
                }
            }
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    public synchronized void addNotification(String message) {
        addNotification("", message);
    }

    public synchronized void addNotification(String ownerEmail, String message) {
        long nowPhMillis = System.currentTimeMillis();
        String normEmail = ownerEmail == null ? "" : ownerEmail.trim().toLowerCase();
        Notification entry = new Notification(nowPhMillis, normEmail, message, true);
        entries.add(0, entry);
        entries.sort(Comparator.comparingLong(Notification::getTimestampMillis).reversed());
        save();
    }

    public synchronized List<Notification> getAll() {
        return Collections.unmodifiableList(new ArrayList<>(entries));
    }

    public synchronized List<Notification> getForUser(String ownerEmail) {
        String normEmail = ownerEmail == null ? "" : ownerEmail.trim().toLowerCase();
        if (normEmail.isEmpty()) {
            return getAll();
        }
        List<Notification> result = new ArrayList<>();
        for (Notification entry : entries) {
            if (normEmail.equalsIgnoreCase(entry.getOwnerEmail())) {
                result.add(entry);
            }
        }
        return Collections.unmodifiableList(result);
    }

    public synchronized int getUnreadCount() {
        int count = 0;
        for (Notification entry : entries) {
            if (entry.isUnread()) {
                count++;
            }
        }
        return count;
    }

    public synchronized int getUnreadCount(String ownerEmail) {
        String normEmail = ownerEmail == null ? "" : ownerEmail.trim().toLowerCase();
        if (normEmail.isEmpty()) {
            return getUnreadCount();
        }
        int count = 0;
        for (Notification entry : entries) {
            if (entry.isUnread() && normEmail.equalsIgnoreCase(entry.getOwnerEmail())) {
                count++;
            }
        }
        return count;
    }

    public synchronized void markAllAsRead() {
        boolean changed = false;
        for (Notification entry : entries) {
            if (entry.isUnread()) {
                entry.setUnread(false);
                changed = true;
            }
        }
        if (changed) {
            save();
        }
    }

    public synchronized void markAllAsRead(String ownerEmail) {
        String normEmail = ownerEmail == null ? "" : ownerEmail.trim().toLowerCase();
        if (normEmail.isEmpty()) {
            markAllAsRead();
            return;
        }
        boolean changed = false;
        for (Notification entry : entries) {
            if (entry.isUnread() && normEmail.equalsIgnoreCase(entry.getOwnerEmail())) {
                entry.setUnread(false);
                changed = true;
            }
        }
        if (changed) {
            save();
        }
    }
}