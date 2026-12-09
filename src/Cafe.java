import java.util.ArrayList;

// The manager: owns every list (menu, sizes, add-ons, orders) and checks every rule.
// The UI only calls Cafe methods. A returned "" means success; any other String is an error to show.
public class Cafe {
    public static final String EXTRA_SHOT = "Extra Shot";

    private ArrayList<MenuItem> menu;
    private ArrayList<Size> sizes;
    private ArrayList<AddOn> addOns;
    private ArrayList<Order> orders;
    private int nextOrderNumber;

    public Cafe() {
        menu = new ArrayList<MenuItem>();
        sizes = new ArrayList<Size>();
        addOns = new ArrayList<AddOn>();
        orders = new ArrayList<Order>();
        nextOrderNumber = 1;
    }

    // The menu from the project plan, used when there is no save file yet.
    public void setUpStarterMenu() {
        addMenuItem("Matcha Latte", 5, false);
        addMenuItem("Brown Sugar Earl Grey Espresso", 6, false);
        addMenuItem("Gingerbread Chai Latte", 5, false);
        addMenuItem("Peppermint Hot Cocoa", 4, true);
        addSize("Small", 25, 0);
        addSize("Medium", 50, 2);
        addSize("Large", 90, 4);
        addAddOn("Oat Milk", 1);
        addAddOn(EXTRA_SHOT, 1);
        addAddOn("Whipped Cream", 1);
        addAddOn("Cinnamon Dust", 1);
    }

    // ---------- Menu (F1) ----------

    public String addMenuItem(String name, int basePrice, boolean caffeineFree) {
        String problem = checkNewName(name);
        if (!problem.equals("")) {
            return problem;
        }
        if (findMenuItem(name) != null) {
            return "There is already a drink called " + name + ".";
        }
        if (basePrice < 1) {
            return "A drink must cost at least 1 ✦.";
        }
        menu.add(new MenuItem(name, basePrice, caffeineFree));
        return "";
    }

    public String setItemPrice(String name, int price) {
        MenuItem item = findMenuItem(name);
        if (item == null) {
            return "There is no drink called " + name + ".";
        }
        if (price < 1) {
            return "A drink must cost at least 1 ✦.";
        }
        item.setBasePrice(price);
        return "";
    }

    public String setItemAvailable(String name, boolean available) {
        MenuItem item = findMenuItem(name);
        if (item == null) {
            return "There is no drink called " + name + ".";
        }
        item.setAvailable(available);
        return "";
    }

    public void addSize(String name, int minutes, int extraPrice) {
        sizes.add(new Size(name, minutes, extraPrice));
    }

    public String setSizeExtra(String sizeName, int extraPrice) {
        Size size = findSize(sizeName);
        if (size == null) {
            return "There is no size called " + sizeName + ".";
        }
        if (extraPrice < 0) {
            return "A size's extra price can't be negative.";
        }
        size.setExtraPrice(extraPrice);
        return "";
    }

    public String addAddOn(String name, int price) {
        String problem = checkNewName(name);
        if (!problem.equals("")) {
            return problem;
        }
        if (findAddOn(name) != null) {
            return "There is already an add-on called " + name + ".";
        }
        if (price < 0) {
            return "An add-on's price can't be negative.";
        }
        addOns.add(new AddOn(name, price));
        return "";
    }

    public String setAddOnPrice(String name, int price) {
        AddOn addOn = findAddOn(name);
        if (addOn == null) {
            return "There is no add-on called " + name + ".";
        }
        if (price < 0) {
            return "An add-on's price can't be negative.";
        }
        addOn.setPrice(price);
        return "";
    }

    // Names can't be blank, and can't contain | or , because the save file uses those as separators.
    private String checkNewName(String name) {
        if (name == null || name.trim().equals("")) {
            return "Please type a name.";
        }
        if (name.contains("|") || name.contains(",")) {
            return "Names can't contain | or ,";
        }
        return "";
    }

    // ---------- Searching (linear search: returns null if not found) ----------
    // Drink and add-on names ignore capitals, so "matcha latte" finds (and blocks a copy of) "Matcha Latte".

    public MenuItem findMenuItem(String name) {
        for (MenuItem item : menu) {
            if (item.getName().equalsIgnoreCase(name)) {
                return item;
            }
        }
        return null;
    }

    public Size findSize(String name) {
        for (Size size : sizes) {
            if (size.getName().equals(name)) {
                return size;
            }
        }
        return null;
    }

    public AddOn findAddOn(String name) {
        for (AddOn addOn : addOns) {
            if (addOn.getName().equalsIgnoreCase(name)) {
                return addOn;
            }
        }
        return null;
    }

    // ---------- Orders (F2-F5) ----------

    public Order startNewOrder() {
        Order order = new Order(nextOrderNumber);
        nextOrderNumber++;
        orders.add(order);
        return order;
    }

    // Used by the loader. Keeps nextOrderNumber above every loaded number so no number repeats.
    public void addLoadedOrder(Order order) {
        orders.add(order);
        if (order.getNumber() >= nextOrderNumber) {
            nextOrderNumber = order.getNumber() + 1;
        }
    }

    // Checks every rule, works out the frozen unit price, then adds the line to the order.
    public String addLine(Order order, String drinkName, String sizeName,
                          ArrayList<String> addOnNames, int quantity) {
        if (quantity < 1) {
            return "Quantity must be at least 1.";
        }
        String problem = checkDrinkAndSize(drinkName, sizeName);
        if (problem.equals("")) {
            problem = checkAddOns(findMenuItem(drinkName), addOnNames);
        }
        if (!problem.equals("")) {
            return problem;
        }
        Size size = findSize(sizeName);
        int unitPrice = findMenuItem(drinkName).getBasePrice() + size.getExtraPrice();
        ArrayList<String> chosen = new ArrayList<String>();
        for (String addOnName : addOnNames) {
            unitPrice = unitPrice + findAddOn(addOnName).getPrice();
            chosen.add(addOnName);
        }
        return order.addLine(new OrderLine(drinkName, sizeName, chosen, quantity, unitPrice, size.getMinutes()));
    }

    private String checkDrinkAndSize(String drinkName, String sizeName) {
        MenuItem item = findMenuItem(drinkName);
        if (item == null) {
            return "Please choose a drink.";
        }
        if (!item.isAvailable()) {
            return drinkName + " is not available right now.";
        }
        if (findSize(sizeName) == null) {
            return "Please choose a size.";
        }
        return "";
    }

    private String checkAddOns(MenuItem item, ArrayList<String> addOnNames) {
        ArrayList<String> seen = new ArrayList<String>();
        for (String addOnName : addOnNames) {
            if (findAddOn(addOnName) == null) {
                return "There is no add-on called " + addOnName + ".";
            }
            if (seen.contains(addOnName)) {
                return addOnName + " can only be added once per drink.";
            }
            if (addOnName.equals(EXTRA_SHOT) && item.isCaffeineFree()) {
                return "Extra Shot can't go on " + item.getName() + " (it's caffeine-free).";
            }
            seen.add(addOnName);
        }
        return "";
    }

    // Re-checks availability in case a drink was marked unavailable while the order was being built.
    public String submitOrder(Order order) {
        for (OrderLine line : order.getLines()) {
            MenuItem item = findMenuItem(line.getDrinkName());
            if (item == null || !item.isAvailable()) {
                return line.getDrinkName() + " is not available any more. Remove it before submitting.";
            }
        }
        return order.submit();
    }

    // ---------- Queue and brew timer (F6) ----------

    // Focus minutes become seconds: x 60 normally, or x 1 in demo mode (so 1 minute lasts 1 second).
    public String startBrewing(Order order, boolean demoMode) {
        int seconds = order.getFocusMinutes() * 60;
        if (demoMode) {
            seconds = order.getFocusMinutes();
        }
        return order.startBrewing(seconds);
    }

    // A study break: pauses a brewing order, or resumes it. The rule lives in Order.togglePause().
    public String togglePause(Order order) {
        return order.togglePause();
    }

    // The UI's timer calls this once a second. Order.tick() ignores orders that aren't PREPARING.
    public void tickAll() {
        for (Order order : orders) {
            order.tick();
        }
    }

    // ---------- Find and filter (F7) ----------

    // Linear search by order number: returns null if there is no such order.
    public Order findOrder(int number) {
        for (Order order : orders) {
            if (order.getNumber() == number) {
                return order;
            }
        }
        return null;
    }

    // Builds a new list holding only the orders whose status matches (e.g. Order.READY).
    public ArrayList<Order> getOrdersWithStatus(String status) {
        ArrayList<Order> matches = new ArrayList<Order>();
        for (Order order : orders) {
            if (order.getStatus().equals(status)) {
                matches.add(order);
            }
        }
        return matches;
    }

    // ---------- Study stats / sales summary (F9) ----------

    // How many orders are finished. Only READY orders count, and each order is in the list once,
    // so it can never be counted twice.
    public int getFinishedCount() {
        return getOrdersWithStatus(Order.READY).size();
    }

    // Total stars earned: adds up the total of every READY order (an accumulator loop).
    public int getFinishedStars() {
        int stars = 0;
        for (Order order : getOrdersWithStatus(Order.READY)) {
            stars = stars + order.getTotal();
        }
        return stars;
    }

    // ---------- Getters for the UI ----------

    public ArrayList<MenuItem> getMenu() {
        return menu;
    }

    public ArrayList<Size> getSizes() {
        return sizes;
    }

    public ArrayList<AddOn> getAddOns() {
        return addOns;
    }

    public ArrayList<Order> getOrders() {
        return orders;
    }
}
