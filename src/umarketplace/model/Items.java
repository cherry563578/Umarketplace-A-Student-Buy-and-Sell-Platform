package umarketplace.model;

public class Items {
    private String id;
    private String category;
    private String title;
    private String status;
    private double price;
    private String imagePath;
    private String sellerFacebookName;
    private String sellerStudentEmail;
    private String sellerContactNumber;
    private String condition;
    private String description;

    public Items(String id, String category, String title, String status,
                 double price, String imagePath, String sellerFacebookName,
                 String sellerStudentEmail, String sellerContactNumber,
                 String condition, String description) {
        this.id = id;
        this.category = category;
        this.title = title;
        this.status = status;
        this.price = price;
        this.imagePath = imagePath;
        this.sellerFacebookName = sellerFacebookName;
        this.sellerStudentEmail = sellerStudentEmail;
        this.sellerContactNumber = sellerContactNumber;
        this.condition = condition;
        this.description = description;
    }

    public String getId() { return id; }
    public String getCategory() { return category; }
    public String getTitle() { return title; }
    public String getStatus() { return status; }
    public double getPrice() { return price; }
    public String getImagePath() { return imagePath; }
    public String getSellerFacebookName() { return sellerFacebookName; }
    public String getSellerStudentEmail() { return sellerStudentEmail; }
    public String getSellerContactNumber() { return sellerContactNumber; }
    public String getCondition() { return condition; }
    public String getDescription() { return description; }

    public void setCategory(String category) { this.category = category; }
    public void setTitle(String title) { this.title = title; }
    public void setStatus(String status) { this.status = status; }
    public void setPrice(double price) { this.price = price; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
    public void setCondition(String condition) { this.condition = condition; }
    public void setDescription(String description) { this.description = description; }

    public String toFileLine() {
        return escape(id) + "|"
             + escape(category) + "|"
             + escape(title) + "|"
             + escape(status) + "|"
             + price + "|"
             + escape(imagePath) + "|"
             + escape(sellerFacebookName) + "|"
             + escape(sellerStudentEmail) + "|"
             + escape(sellerContactNumber) + "|"
             + escape(condition) + "|"
             + escape(description);
    }

    public static Items fromFileLine(String line) {
        String[] parts = line.split("\\|", -1);
        if (parts.length < 11) return null;
        try {
            double parsedPrice = Double.parseDouble(parts[4].trim());
            return new Items(
                unescape(parts[0]),
                unescape(parts[1]),
                unescape(parts[2]),
                unescape(parts[3]),
                parsedPrice,
                unescape(parts[5]),
                unescape(parts[6]),
                unescape(parts[7]),
                unescape(parts[8]),
                unescape(parts[9]),
                unescape(parts[10])
            );
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private static String escape(String value) {
        return value == null ? "" : value.replace("\\", "\\\\").replace("|", "\\|").replace("\n", " ");
    }

    private static String unescape(String value) {
        return value.replace("\\|", "|").replace("\\\\", "\\");
    }
}