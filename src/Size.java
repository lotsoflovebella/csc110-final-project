// One drink size. It sets the focus time (minutes) and the extra price in stars.
public class Size {
    private String name;
    private int minutes;
    private int extraPrice;

    public Size(String name, int minutes, int extraPrice) {
        this.name = name;
        this.minutes = minutes;
        this.extraPrice = extraPrice;
    }

    public String getName() {
        return name;
    }

    public int getMinutes() {
        return minutes;
    }

    public int getExtraPrice() {
        return extraPrice;
    }

    public void setExtraPrice(int extraPrice) {
        this.extraPrice = extraPrice;
    }

    public String toString() {
        return name + " (" + minutes + " min, +" + extraPrice + " ✦)";
    }
}
