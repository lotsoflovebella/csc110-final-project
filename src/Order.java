import java.util.ArrayList;

// One customer order (a study session): its lines, its status, and its brew timer.
// It controls its own status changes so no step can be skipped. Once submitted it is locked.
public class Order {
    public static final String BUILDING = "building";
    public static final String SUBMITTED = "submitted";
    public static final String PREPARING = "preparing";
    public static final String READY = "ready";

    private int number;
    private String status;
    private ArrayList<OrderLine> lines;
    private int secondsLeft;
    private boolean paused; // a study break: the order stays PREPARING but the timer stops

    public Order(int number) {
        this.number = number;
        this.status = BUILDING;
        this.lines = new ArrayList<OrderLine>();
        this.secondsLeft = 0;
        this.paused = false;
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

    // One timer per order: it runs as long as the longest drink (the max of the lines' minutes).
    public int getFocusMinutes() {
        int longest = 0;
        for (OrderLine line : lines) {
            if (line.getMinutes() > longest) {
                longest = line.getMinutes();
            }
        }
        return longest;
    }

    // SUBMITTED -> PREPARING. Cafe works out how many seconds the timer should run.
    public String startBrewing(int seconds) {
        if (!status.equals(SUBMITTED)) {
            return "Only a submitted order can start brewing (order #" + number + " is " + status + ").";
        }
        status = PREPARING;
        secondsLeft = seconds;
        paused = false;
        return "";
    }

    // Called once a second. Only a PREPARING order that isn't paused counts down; at 0 it becomes READY.
    public void tick() {
        if (!status.equals(PREPARING) || paused) {
            return;
        }
        secondsLeft--;
        if (secondsLeft <= 0) {
            secondsLeft = 0;
            status = READY;
        }
    }

    // Used only when loading a saved order. A timer can't survive the app closing,
    // so a PREPARING order comes back as SUBMITTED and must be started again.
    public void restoreStatus(String savedStatus) {
        if (savedStatus.equals(PREPARING)) {
            status = SUBMITTED;
        } else {
            status = savedStatus;
        }
        secondsLeft = 0;
        paused = false;
    }

    // Pauses a brewing order, or resumes it if it is already paused. "" means OK.
    // Only a PREPARING order has a running timer, so only it can pause.
    public String togglePause() {
        if (!status.equals(PREPARING)) {
            return "Only a brewing order can be paused (order #" + number + " is " + status + ").";
        }
        paused = !paused;
        return "";
    }

    // A receipt is only given once the order is complete (READY). "" means OK.
    public String checkReceipt() {
        if (!status.equals(READY)) {
            return "Order #" + number + " is " + status + ". The receipt is ready when the drinks are.";
        }
        return "";
    }

    // The receipt as several lines of text: header, one row per drink, then the total.
    public String getReceiptText() {
        String text = "Fablemere Café\n";
        text = text + "Order #" + number + " (" + status + ")\n";
        text = text + "------------------------------\n";
        for (OrderLine line : lines) {
            text = text + line.toString() + "\n";
        }
        text = text + "------------------------------\n";
        text = text + "Total: " + getTotal() + " ✦\n";
        text = text + "Focus time: " + getFocusMinutes() + " minutes\n";
        return text;
    }

    public int getSecondsLeft() {
        return secondsLeft;
    }

    public boolean isPaused() {
        return paused;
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

    // Shown in the queue list, e.g. "☕ Order #3 (preparing, 1:05 left): 12 ✦" (", paused" on a break).
    public String toString() {
        String state = status;
        if (status.equals(PREPARING)) {
            int minutes = secondsLeft / 60;
            int seconds = secondsLeft % 60;
            String twoDigitSeconds = "" + seconds;
            if (seconds < 10) {
                twoDigitSeconds = "0" + seconds;
            }
            state = status + ", " + minutes + ":" + twoDigitSeconds + " left";
            if (paused) {
                state = state + ", paused";
            }
        }
        return "☕ Order #" + number + " (" + state + "): " + getTotal() + " ✦";
    }
}
