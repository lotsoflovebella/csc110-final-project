// One paid add-on, like Oat Milk. Add-ons add stars to the price but don't change the timer.
public class AddOn {
    private String name;
    private int price;

    public AddOn(String name, int price) {
        this.name = name;
        this.price = price;
    }

    public String getName() {
        return name;
    }

    public int getPrice() {
        return price;
    }

    public void setPrice(int price) {
        this.price = price;
    }

    public String toString() {
        return name + " (+" + price + " ✦)";
    }
}
