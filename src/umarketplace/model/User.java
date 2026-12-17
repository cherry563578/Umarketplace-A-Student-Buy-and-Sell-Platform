package umarketplace.model;

import java.util.Objects;

public class User {
    private String studentId;
    private String fullName;
    private String department;
    private String course;
    private String email;
    private String phone;
    private String facebookName;
    private String password;

    public User(String studentId, String fullName, String department, String course,
                String email, String phone, String facebookName, String password) {
        this.studentId = safe(studentId);
        this.fullName = safe(fullName);
        this.department = safe(department);
        this.course = safe(course);
        this.email = safe(email).toLowerCase();
        this.phone = safe(phone);
        this.facebookName = safe(facebookName);
        this.password = safe(password);
    }

    public static boolean isValidUmindanaoEmail(String email) {
        if (email == null) return false;
        String normalized = email.trim().toLowerCase();
        return normalized.matches("^[A-Za-z0-9._%+-]+@umindanao\\.edu\\.ph$");
    }

    public String getStudentId() { return studentId; }
    public String getFullName() { return fullName; }
    public String getDepartment() { return department; }
    public String getCourse() { return course; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getFacebookName() { return facebookName; }
    public String getPassword() { return password; }

    public void setStudentId(String studentId) { this.studentId = safe(studentId); }
    public void setFullName(String fullName) { this.fullName = safe(fullName); }
    public void setDepartment(String department) { this.department = safe(department); }
    public void setCourse(String course) { this.course = safe(course); }
    public void setEmail(String email) { this.email = safe(email).toLowerCase(); }
    public void setPhone(String phone) { this.phone = safe(phone); }
    public void setFacebookName(String facebookName) { this.facebookName = safe(facebookName); }
    public void setPassword(String password) { this.password = safe(password); }

    public String toFileLine() {
        return escape(studentId) + "|"
             + escape(fullName) + "|"
             + escape(department) + "|"
             + escape(course) + "|"
             + escape(email) + "|"
             + escape(phone) + "|"
             + escape(facebookName) + "|"
             + escape(password);
    }

    public static User fromFileLine(String line) {
        if (line == null || line.trim().isEmpty()) return null;
        String[] parts = line.split("\\|", -1);
        if (parts.length < 8) return null;
        return new User(
            unescape(parts[0]),
            unescape(parts[1]),
            unescape(parts[2]),
            unescape(parts[3]),
            unescape(parts[4]),
            unescape(parts[5]),
            unescape(parts[6]),
            unescape(parts[7])
        );
    }

    private static String safe(String val) {
        return val == null ? "" : val.trim();
    }

    private static String escape(String value) {
        return value == null ? "" : value.replace("\\", "\\\\").replace("|", "\\|").replace("\n", " ");
    }

    private static String unescape(String value) {
        return value.replace("\\|", "|").replace("\\\\", "\\");
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof User)) return false;
        User user = (User) o;
        return email.equalsIgnoreCase(user.email) || (!studentId.isEmpty() && studentId.equalsIgnoreCase(user.studentId));
    }

    @Override
    public int hashCode() {
        return Objects.hash(email.toLowerCase(), studentId.toLowerCase());
    }
}