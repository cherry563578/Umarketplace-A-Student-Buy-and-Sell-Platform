package umarketplace.model;

import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class Notification {

    public static final ZoneId PHILIPPINE_ZONE = ZoneId.of("Asia/Manila");
    private static final DateTimeFormatter PH_FORMATTER =
        DateTimeFormatter.ofPattern("EEE, MMM d, h:mm a", Locale.ENGLISH);

    private final long timestampMillis;
    private final String ownerEmail;
    private final String message;
    private boolean unread;

    public Notification(long timestampMillis, String message, boolean unread) {
        this(timestampMillis, "", message, unread);
    }

    public Notification(long timestampMillis, String ownerEmail, String message, boolean unread) {
        this.timestampMillis = timestampMillis;
        this.ownerEmail = ownerEmail == null ? "" : ownerEmail.trim().toLowerCase();
        this.message = message;
        this.unread = unread;
    }

    public long getTimestampMillis() {
        return timestampMillis;
    }

    public String getOwnerEmail() {
        return ownerEmail;
    }

    public String getMessage() {
        return message;
    }

    public boolean isUnread() {
        return unread;
    }

    public void setUnread(boolean unread) {
        this.unread = unread;
    }

    public String formatPhilippineTime() {
        ZonedDateTime phTime = Instant.ofEpochMilli(timestampMillis).atZone(PHILIPPINE_ZONE);
        return phTime.format(PH_FORMATTER);
    }

    public String formatRelativeTime(long nowMillis) {
        long diffMillis = Math.max(0L, nowMillis - timestampMillis);
        Duration d = Duration.ofMillis(diffMillis);

        long minutes = d.toMinutes();
        if (minutes < 1) {
            return "just now";
        }
        if (minutes == 1) {
            return "1 minute ago";
        }
        if (minutes < 60) {
            return minutes + " minutes ago";
        }

        long hours = d.toHours();
        if (hours == 1) {
            return "1 hour ago";
        }
        if (hours < 24) {
            return hours + " hours ago";
        }

        long days = d.toDays();
        if (days == 1) {
            return "1 day ago";
        }
        return days + " days ago";
    }

    public String formatTimestampWithRelative(long nowMillis) {
        return formatPhilippineTime() + " (" + formatRelativeTime(nowMillis) + ")";
    }

    public String toFileLine() {
        return timestampMillis + "|" + (unread ? "1" : "0") + "|" + escape(ownerEmail) + "|" + escape(message);
    }

    public static Notification fromFileLine(String line) {
        if (line == null || line.trim().isEmpty()) {
            return null;
        }
        String[] parts = line.split("\\|", 4);
        if (parts.length < 3) {
            return null;
        }
        try {
            long ts = Long.parseLong(parts[0].trim());
            boolean isUnread = "1".equals(parts[1].trim()) || "true".equalsIgnoreCase(parts[1].trim());
            if (parts.length == 3) {
                return new Notification(ts, "", unescape(parts[2]), isUnread);
            }
            String owner = unescape(parts[2]).trim().toLowerCase();
            String msg = unescape(parts[3]);
            return new Notification(ts, owner, msg, isUnread);
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private static String escape(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("\\", "\\\\").replace("|", "\\|").replace("\n", " ").replace("\r", " ");
    }

    private static String unescape(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("\\|", "|").replace("\\\\", "\\");
    }
}