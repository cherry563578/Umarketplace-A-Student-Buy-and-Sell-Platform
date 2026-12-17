package umarketplace.controller;

import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import umarketplace.model.Items;
import umarketplace.model.ItemsFileStore;
import umarketplace.model.NotificationStore;
import umarketplace.view.HomePageItemsPanel;
import umarketplace.view.HomepageView;
import umarketplace.view.NotificationView;
import umarketplace.view.UserView;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import umarketplace.util.Algorithms;
import umarketplace.util.ExecutionTimer;
import umarketplace.view.ItemView;
import umarketplace.model.User;
import umarketplace.model.UsersFileStore;

public class HomepageController {
    private final HomepageView view;
    private final ItemsFileStore store;
    private final NotificationStore notificationStore;
    private final UsersFileStore userStore;
    private final User currentUser;

    private List<Items> allListings = new ArrayList<>();
    private List<Items> filteredListings = new ArrayList<>();

    private String selectedCategory = "ALL";
    private String selectedPriceBracket = "ALL";
    private String searchQuery = "";
    private int currentPage = 1;

    // Results of the latest timed run
    private long lastSearchNanos;
    private long lastFilterNanos;
    private int lastSearchCount;
    
    // HashMap: category name -> count of listings (O(1) lookup)
    private final Map<String, Integer> categoryCountIndex = new HashMap<>();
    // Set: unique item IDs (to avoid duplicates)
    private final Set<String> knownIds = new HashSet<>();

    public HomepageController(HomepageView view, ItemsFileStore store) {
        this(view, store, new NotificationStore("data/notifications.txt"), null, null);
    }

    public HomepageController(HomepageView view, ItemsFileStore store, NotificationStore notificationStore) {
        this(view, store, notificationStore, null, null);
    }

    public HomepageController(HomepageView view,
                              ItemsFileStore store,
                              UsersFileStore userStore,
                              User currentUser) {
        this(view, store, new NotificationStore("data/notifications.txt"), userStore, currentUser);
    }

    public HomepageController(HomepageView view,
                              ItemsFileStore store,
                              NotificationStore notificationStore,
                              UsersFileStore userStore,
                              User currentUser) {
        this.view = view;
        this.store = store;
        this.notificationStore = (notificationStore != null)
            ? notificationStore
            : new NotificationStore("data/notifications.txt");
        this.userStore = userStore;
        this.currentUser = currentUser;

        this.allListings = this.store.loadOrSeedListings();
        this.filteredListings = new ArrayList<>(this.allListings);
        rebuildIndexes();
        attachListeners();
        refreshView();
    }

    private void attachListeners() {
        view.searchButton.addActionListener(e -> submitSearch());
        view.searchField.addActionListener(e -> submitSearch());
        view.homeButton.addActionListener(e -> resetFilters());
        view.notifButton.addActionListener(e -> openNotificationView());
        view.profileButton.addActionListener(e -> openUserView());
        view.helpButton.addActionListener(e ->
            JOptionPane.showMessageDialog(view, "Search items, pick a category or price filter, and click the phone icon to contact sellers offline.", "Help", JOptionPane.INFORMATION_MESSAGE)
        );

        view.booksButton.addActionListener(e -> toggleCategory("Books"));
        view.uniformsButton.addActionListener(e -> toggleCategory("Uniforms"));
        view.schoolSuppliesButton.addActionListener(e -> toggleCategory("School Supplies"));
        view.electronicsButton.addActionListener(e -> toggleCategory("Electronics"));
        view.othersButton.addActionListener(e -> toggleCategory("Others"));

        view.priceFilterButton.addActionListener(e -> choosePriceBracket());

        view.prevPageButton.addActionListener(e -> {
            if (currentPage > 1) { currentPage--; refreshView(); }
        });

        view.nextPageButton.addActionListener(e -> {
            int totalPages = getTotalPages();
            if (currentPage < totalPages) { currentPage++; refreshView(); }
        });

        for (int i = 0; i < view.pageButtons.size(); i++) {
            final int targetPage = i + 1;
            view.pageButtons.get(i).addActionListener(e -> {
                if (targetPage <= getTotalPages()) {
                    currentPage = targetPage;
                    refreshView();
                }
            });
        }

        for (int i = 0; i < view.listingCards.size(); i++) {
            final int slotIndex = i;
            HomePageItemsPanel card = view.listingCards.get(i);

            card.contactButton.addActionListener(e -> {
                Items item = getListingAtSlot(slotIndex);
                if (item != null) {
                    String fbName     = safeValue(item.getSellerFacebookName());
                    String email      = safeValue(item.getSellerStudentEmail());
                    String contactNum = safeValue(item.getSellerContactNumber());

                    JOptionPane.showMessageDialog(
                        view,
                        "Facebook name: " + fbName + "\n"
                            + "Student email: " + email + "\n"
                            + "Contact number: " + contactNum,
                        "Seller Information",
                        JOptionPane.INFORMATION_MESSAGE
                    );
                }
            });

            Runnable openDetail = () -> {
                Items item = getListingAtSlot(slotIndex);
                if (item != null) {
                    ItemView detailFrame = new ItemView(item);

                    Runnable returnToHome = () -> {
                        detailFrame.dispose();
                        reloadFromStore();
                        view.setVisible(true);
                        view.toFront();
                    };

                    detailFrame.homeButton.addActionListener(ev -> returnToHome.run());
                    detailFrame.backButton.addActionListener(ev -> returnToHome.run());

                    detailFrame.notifButton.addActionListener(ev -> {
                        detailFrame.dispose();
                        openNotificationView();
                    });

                    detailFrame.profileButton.addActionListener(ev -> {
                        detailFrame.dispose();
                        openUserView();
                    });

                    detailFrame.helpButton.addActionListener(ev ->
                    JOptionPane.showMessageDialog(
                        detailFrame,
                        "Check the item's price, status, condition, and description on the left.\n"
                        + "Reach out to the seller offline using their Facebook name, student email, or contact number on the right,\n"
                        + "or click the back button (<) to return to the homepage.",
                        "Help",
                        JOptionPane.INFORMATION_MESSAGE
                    		)
                    	);

                    view.setVisible(false);
                    detailFrame.setVisible(true);
                }
            };

            card.onCardClick(openDetail);
            card.onTitleClick(openDetail);
            card.onPriceClick(openDetail);
        }
    }

    private void openNotificationView() {
        notificationStore.load();
        NotificationView notifView = new NotificationView();
        new NotificationController(
            notifView,
            notificationStore,
            currentUser,
            () -> {
                reloadFromStore();
                view.setVisible(true);
                view.toFront();
            },
            this::openUserView
        );
        view.setVisible(false);
        notifView.setVisible(true);
    }

    private void openUserView() {
        UserView userView = new UserView();
        new UserController(
            userView,
            store,
            userStore,
            currentUser,
            notificationStore,
            () -> {
                reloadFromStore();
                view.setVisible(true);
                view.toFront();
            },
            this::reloadFromStore
        );
        view.setVisible(false);
        userView.setVisible(true);
    }
    
    private void rebuildIndexes() {
        categoryCountIndex.clear();
        knownIds.clear();
        for (Items item : allListings) {
            String cat = safeValue(item.getCategory());
            categoryCountIndex.put(cat, categoryCountIndex.getOrDefault(cat, 0) + 1);
            if (item.getId() != null) knownIds.add(item.getId().trim());
        }
    }

    public int getCategoryCount(String category) {
        return categoryCountIndex.getOrDefault(safeValue(category), 0);
    }

    private void reloadFromStore() {
        this.allListings = this.store.loadOrSeedListings();
        rebuildIndexes();      // rebuild HashMap + Set
        applyFilters();
    }

    private String safeValue(String value) {
        return (value == null || value.trim().isEmpty()) ? "N/A" : value.trim();
    }

    private void applySearch() {
        searchQuery = view.searchField.getText().trim().toLowerCase();
        applyFilters();
    }

    // Runs only on the Search button or Enter, so typing is not interrupted by pop-ups
    private void submitSearch() {
        applySearch();
        String target = searchQuery.isEmpty()
            ? "all listings"
            : "<b><u>" + ExecutionTimer.escape(searchQuery) + "</u></b>";
        ExecutionTimer.show(view, "Linear Search",
            resultRange(lastSearchCount) + " for " + target + ".", lastSearchNanos);
    }

    private String resultRange(int total) {
        int first = total == 0 ? 0 : 1;
        int last = Math.min(total, HomepageView.ITEMS_PER_PAGE);
        return "Results <b>" + first + " - " + last + "</b> of <b>" + total + "</b>";
    }

    private void toggleCategory(String category) {
        selectedCategory = selectedCategory.equalsIgnoreCase(category) ? "ALL" : category;
        applyFilters();
        String shown = selectedCategory.equals("ALL")
            ? "all categories"
            : "category <b>" + selectedCategory + "</b>";
        ExecutionTimer.show(view, "Category Filter",
            resultRange(filteredListings.size()) + " in " + shown + ".", lastFilterNanos);
    }

    private void choosePriceBracket() {
        String[] options = {
            "All",
            "Under PHP 299",
            "PHP 300 - PHP 499",
            "PHP 500 - PHP 999",
            "PHP 1,000 - PHP 1,999",
            "PHP 2,000+"
        };

        view.togglePriceFilterMenu(options, choice -> {
            selectedPriceBracket = choice.equals("All") ? "ALL" : choice;
            applyFilters();
            ExecutionTimer.show(view, "Price Filter",
                resultRange(filteredListings.size()) + " in price range <b>" + choice + "</b>.",
                lastFilterNanos);
        });
    }

    private void resetFilters() {
        selectedCategory = "ALL";
        selectedPriceBracket = "ALL";
        searchQuery = "";
        view.searchField.setText("");
        applyFilters();
    }

    private void applyFilters() { //FILTERING ALGO
        // 1) LINEAR SEARCH by title/description
        long searchStart = System.nanoTime();
        List<Items> searched = Algorithms.linearSearchByTitle(
            allListings, Items::getTitle, searchQuery);
        lastSearchNanos = System.nanoTime() - searchStart;
        lastSearchCount = searched.size();

        // 2) FILTERING algorithm (category + price bracket)
        long filterStart = System.nanoTime();
        filteredListings = new ArrayList<>();
        for (Items item : searched) {
            boolean matchesCategory = selectedCategory.equals("ALL")
                || selectedCategory.equalsIgnoreCase(safeValue(item.getCategory()));
            if (matchesCategory && matchesPriceBracket(item.getPrice(), selectedPriceBracket)) {
                filteredListings.add(item);
            }
        }
        lastFilterNanos = System.nanoTime() - filterStart;
        view.setActiveCategory(selectedCategory);
        currentPage = 1;
        refreshView();
    }

    private boolean matchesPriceBracket(double price, String bracket) {
        switch (bracket) {
            case "Under PHP 299":          return price < 300;
            case "PHP 300 - PHP 499":      return price >= 300 && price < 500;
            case "PHP 500 - PHP 999":      return price >= 500 && price < 1000;
            case "PHP 1,000 - PHP 1,999":  return price >= 1000 && price < 2000;
            case "PHP 2,000+":             return price >= 2000;
            default:                       return true;
        }
    }

    private int getTotalPages() {
        if (filteredListings.isEmpty()) return 1;
        return (int) Math.ceil((double) filteredListings.size() / HomepageView.ITEMS_PER_PAGE);
    }

    private List<Items> getPageSlice() {
        int totalPages = getTotalPages();
        if (currentPage > totalPages) currentPage = totalPages;
        int start = (currentPage - 1) * HomepageView.ITEMS_PER_PAGE;
        int end = Math.min(start + HomepageView.ITEMS_PER_PAGE, filteredListings.size());
        if (start >= filteredListings.size()) return new ArrayList<>();
        return filteredListings.subList(start, end);
    }

    private Items getListingAtSlot(int slotIndex) {
        List<Items> slice = getPageSlice();
        if (slotIndex >= 0 && slotIndex < slice.size()) return slice.get(slotIndex);
        return null;
    }

    private void refreshView() {
        view.renderListings(getPageSlice(), currentPage, getTotalPages());
    }
}