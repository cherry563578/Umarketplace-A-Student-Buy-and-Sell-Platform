# UMarketplace
**is a student buy and sell platform designed for students of University of Mindanao. It provides a centralized marketplace where students can buy and sell their items such as, school supplies, uniforms, books, and other useful items within the university. The system aims to make school materials more affordable while allowing students to sell their (but not limited to) used or unused belongings to other students.**

# Main Features
**Login Page**
‣ Login or register an account

**Home Page**

‣ Item categories - Organizes listing (e.g., Books, Uniforms, School Supplies, Electronics, Others

‣ Price categories - Organizes listing based on price (e.g., All, under PHP 299, PHP 300 - 499 etc.)

‣ Browse + Search and Filter - Allows students to view all active listings and filter items by category and price.

‣ View item listing details where the item condition and description including the seller information can be found.
> No in-app payment, cart or checkout. Transactions happen offline. 

**Notifications Page**
‣ View all actions made and their timestamps

**User Page**

‣ View and Edit user profile information

‣ Add, Edit and Delete item lisitings

‣ Automatic sorting of item listings by status (reserved then available and sold)

# DSA (model > ItemsFileStore)
1. Dynamic Array `ArrayList<Items>`
2. HashMap `Map<String, Items> and Map<String, List<Items>>`
3. Set `HashSet<String>`

# Algorithms 
1. Linear Search `controller` → `HomePageController` → `applyfilters()`
   ‣ O(N)
2. Filtering Algorithm `HomePageController` → `applyfilters()`
   ‣ O(n)
3. Merge Sort `util` → `Algorithms → mergeSort()`
   ‣ O(N log N)

# Team Members and Roles
   Cherry Love Del A. Booc - Front end and back end programmer

   Yuki Hannah C. Mercado - Documentation

   Ark Daniel G. Alegarbes - Documentation

# How To Run:
1. Download or clone the **UMarketplace** repository from GitHub (`<> Code` → `Download ZIP`, then extract).

2. Make sure **Java Development Kit (JDK) 21** (or compatible Java SE) is installed. No external third-party libraries are required (uses built-in Java Swing).

3. Open the extracted project folder in your preferred IDE:
   - **Eclipse:** Go to `File` → `Open Projects from File System...` and select the extracted folder (ensure `src` is configured as the source folder).
   - **IntelliJ IDEA / VS Code:** Open the extracted root folder directly.

4. Locate **`src/umarketplace/Main.java`** and run it as a **Java Application**.

> **NOTE:** The images inside the project root are seeded sample data.
