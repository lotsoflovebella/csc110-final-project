// One drink on the menu. Drinks are never deleted or renamed, so the name works as its id.
// Cafe checks every new value before calling the setters.
public class MenuItem {
    private String name;
    private int basePrice;
    private boolean available;
    private boolean caffeineFree;

    public MenuItem(String name, int basePrice, boolean caffeineFree) {
        this.name = name;
        this.basePrice = basePrice;
        this.caffeineFree = caffeineFree;
        this.available = true;
    }

    public String getName() {
        return name;
    }

    public int getBasePrice() {
        return basePrice;
    }

    public boolean isAvailable() {
        return available;
    }

    public boolean isCaffeineFree() {
        return caffeineFree;
    }

    public void setBasePrice(int basePrice) {
        this.basePrice = basePrice;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public String toString() {
        if (available) {
            return name + " (" + basePrice + " ✦)";
        }
        return name + " (unavailable)";
    }
}
