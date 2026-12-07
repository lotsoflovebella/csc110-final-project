import java.util.ArrayList;

// One customer order (a study session): its lines and its status.
// It controls its own status changes so no step can be skipped. Once submitted it is locked.
public class Order {
    public static final String BUILDING = "building";
    public static final String SUBMITTED = "submitted";

    private int number;
    private String status;
    private ArrayList<OrderLine> lines;

    public Order(int number) {
        this.number = number;
        this.status = BUILDING;
        this.lines = new ArrayList<OrderLine>();
    }

    public boolean isLocked() {
        return !status.equals(BUILDING);
    }

    public String addLine(OrderLine line) {
        if (isLocked()) {
            return "Order #" + number + " is already submitted and can't be changed.";
        }
        lines.add(line);
        return "";
    }

    public String removeLine(int index) {
        String problem = checkEditable(index);
        if (!problem.equals("")) {
            return problem;
        }
        lines.remove(index);
        return "";
    }

    public String changeQuantity(int index, int quantity) {
        String problem = checkEditable(index);
        if (!problem.equals("")) {
            return problem;
        }
        if (quantity < 1) {
            return "Quantity must be at least 1.";
        }
        lines.get(index).setQuantity(quantity);
        return "";
    }

    // Shared check for editing an existing line: the order must be unlocked and the line must exist.
    private String checkEditable(int index) {
        if (isLocked()) {
            return "Order #" + number + " is already submitted and can't be changed.";
        }
        if (index < 0 || index >= lines.size()) {
            return "Please pick a line first.";
        }
        return "";
    }

    public int getTotal() {
        int total = 0;
        for (OrderLine line : lines) {
            total = total + line.getLinePrice();
        }
        return total;
    }

    public String submit() {
        if (isLocked()) {
            return "Order #" + number + " was already submitted.";
        }
        if (lines.size() == 0) {
            return "Add at least one drink before submitting.";
        }
        status = SUBMITTED;
        return "";
    }

    public int getNumber() {
        return number;
    }

    public String getStatus() {
        return status;
    }

    public ArrayList<OrderLine> getLines() {
        return lines;
    }

    public String toString() {
        return "Order #" + number + " (" + status + "): " + getTotal() + " ✦";
    }
}
