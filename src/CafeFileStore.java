import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Scanner;

// Saves the whole Cafe to two text files (menu.txt and orders.txt) and rebuilds it from them.
// One record per line, fields separated by "|". No rules live here; it only reads and writes.
public class CafeFileStore {
    private static final String MENU_FILE = "menu.txt";
    private static final String ORDERS_FILE = "orders.txt";

    // Writes both files into the folder. Returns "" if it worked, otherwise an error message.
    public static String save(Cafe cafe, String folder) {
        // BEYOND CSC110: File is a path on disk; mkdirs creates the folder if it isn't there yet.
        new File(folder).mkdirs();
        // BEYOND CSC110: try/catch. If writing fails (say, the disk is full), Java jumps to catch
        // instead of crashing, and we turn the problem into a message.
        try {
            writeMenu(cafe, new File(folder, MENU_FILE));
            writeOrders(cafe, new File(folder, ORDERS_FILE));
            return "";
        } catch (IOException e) {
            return "Couldn't save the café: " + e.getMessage();
        }
    }

    // BEYOND CSC110: PrintWriter works like System.out, but println goes into a file.
    // "throws IOException" means: if writing fails, let save's catch deal with it.
    private static void writeMenu(Cafe cafe, File file) throws IOException {
        PrintWriter out = new PrintWriter(file, "UTF-8");
        for (MenuItem item : cafe.getMenu()) {
            out.println("DRINK|" + item.getName() + "|" + item.getBasePrice() + "|"
                    + item.isAvailable() + "|" + item.isCaffeineFree());
        }
        for (Size size : cafe.getSizes()) {
            out.println("SIZE|" + size.getName() + "|" + size.getMinutes() + "|" + size.getExtraPrice());
        }
        for (AddOn addOn : cafe.getAddOns()) {
            out.println("ADDON|" + addOn.getName() + "|" + addOn.getPrice());
        }
        out.close();
    }

    private static void writeOrders(Cafe cafe, File file) throws IOException {
        PrintWriter out = new PrintWriter(file, "UTF-8");
        for (Order order : cafe.getOrders()) {
            out.println("ORDER|" + order.getNumber() + "|" + order.getStatus());
            for (OrderLine line : order.getLines()) {
                out.println("LINE|" + order.getNumber() + "|" + line.getDrinkName() + "|"
                        + line.getSizeName() + "|" + joinAddOns(line.getAddOnNames()) + "|"
                        + line.getQuantity() + "|" + line.getUnitPrice() + "|" + line.getMinutes());
            }
        }
        out.close();
    }

    // ["Oat Milk", "Whipped Cream"] becomes "Oat Milk,Whipped Cream"; an empty list becomes "none".
    private static String joinAddOns(ArrayList<String> names) {
        if (names.size() == 0) {
            return "none";
        }
        String joined = names.get(0);
        for (int i = 1; i < names.size(); i++) {
            joined = joined + "," + names.get(i);
        }
        return joined;
    }

    // Rebuilds a Cafe from the folder. With no menu file (first run), it uses the starter menu.
    public static Cafe load(String folder) {
        Cafe cafe = new Cafe();
        File menuFile = new File(folder, MENU_FILE);
        File ordersFile = new File(folder, ORDERS_FILE);
        if (!menuFile.exists()) {
            cafe.setUpStarterMenu();
            return cafe;
        }
        try {
            readMenu(cafe, menuFile);
            if (ordersFile.exists()) {
                readOrders(cafe, ordersFile);
            }
        } catch (IOException | RuntimeException e) {
            // BEYOND CSC110: catches a missing file (IOException) or a badly typed line,
            // like a word where a number should be (RuntimeException). Whatever loaded so far is kept.
            System.out.println("Couldn't read every saved line: " + e.getMessage());
        }
        return cafe;
    }

    // BEYOND CSC110: a Scanner can read a file instead of the keyboard, line by line.
    private static void readMenu(Cafe cafe, File file) throws IOException {
        Scanner in = new Scanner(file, "UTF-8");
        while (in.hasNextLine()) {
            // BEYOND CSC110: split takes a pattern where "|" is special, so "\\|" means a plain "|".
            String[] parts = in.nextLine().split("\\|");
            if (parts[0].equals("DRINK")) {
                cafe.addMenuItem(parts[1], Integer.parseInt(parts[2]), Boolean.parseBoolean(parts[4]));
                cafe.setItemAvailable(parts[1], Boolean.parseBoolean(parts[3]));
            } else if (parts[0].equals("SIZE")) {
                cafe.addSize(parts[1], Integer.parseInt(parts[2]), Integer.parseInt(parts[3]));
            } else if (parts[0].equals("ADDON")) {
                cafe.addAddOn(parts[1], Integer.parseInt(parts[2]));
            }
        }
        in.close();
    }

    // Lines must be added while an order is still BUILDING (submitted orders are locked),
    // so the saved statuses are remembered in a parallel list and put back at the end.
    private static void readOrders(Cafe cafe, File file) throws IOException {
        ArrayList<Order> loaded = new ArrayList<Order>();
        ArrayList<String> savedStatuses = new ArrayList<String>();
        Scanner in = new Scanner(file, "UTF-8");
        while (in.hasNextLine()) {
            String[] parts = in.nextLine().split("\\|");
            if (parts[0].equals("ORDER")) {
                Order order = new Order(Integer.parseInt(parts[1]));
                cafe.addLoadedOrder(order);
                loaded.add(order);
                savedStatuses.add(parts[2]);
            } else if (parts[0].equals("LINE")) {
                Order order = cafe.findOrder(Integer.parseInt(parts[1]));
                order.addLine(makeLine(parts));
            }
        }
        in.close();
        for (int i = 0; i < loaded.size(); i++) {
            loaded.get(i).restoreStatus(savedStatuses.get(i));
        }
    }

    // LINE|orderNumber|drink|size|addOns|qty|unitPrice|minutes  ->  an OrderLine with its frozen price.
    private static OrderLine makeLine(String[] parts) {
        ArrayList<String> addOnNames = new ArrayList<String>();
        if (!parts[4].equals("none")) {
            String[] names = parts[4].split(",");
            for (String name : names) {
                addOnNames.add(name);
            }
        }
        return new OrderLine(parts[2], parts[3], addOnNames, Integer.parseInt(parts[5]),
                Integer.parseInt(parts[6]), Integer.parseInt(parts[7]));
    }
}
