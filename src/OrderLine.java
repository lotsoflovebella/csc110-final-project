import java.util.ArrayList;

// One drink choice inside an order. Its unit price and minutes are copied in when the line
// is created and never change, so later menu price changes don't affect this order.
public class OrderLine {
    private String drinkName;
    private String sizeName;
    private ArrayList<String> addOnNames;
    private int quantity;
    private int unitPrice;
    private int minutes;

    public OrderLine(String drinkName, String sizeName, ArrayList<String> addOnNames,
                     int quantity, int unitPrice, int minutes) {
        this.drinkName = drinkName;
        this.sizeName = sizeName;
        this.addOnNames = addOnNames;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.minutes = minutes;
    }

    public int getLinePrice() {
        return unitPrice * quantity;
    }

    public String getDrinkName() {
        return drinkName;
    }

    public String getSizeName() {
        return sizeName;
    }

    public ArrayList<String> getAddOnNames() {
        return addOnNames;
    }

    public int getQuantity() {
        return quantity;
    }

    public int getUnitPrice() {
        return unitPrice;
    }

    public int getMinutes() {
        return minutes;
    }

    // Only Order calls this, after checking the order isn't locked and quantity >= 1.
    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String toString() {
        String text = quantity + " × " + sizeName + " " + drinkName;
        for (String addOn : addOnNames) {
            text = text + " + " + addOn;
        }
        return text + ": " + getLinePrice() + " ✦";
    }
}
