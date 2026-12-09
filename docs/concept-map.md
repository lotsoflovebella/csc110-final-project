# Concept Map
Each CSC110 concept, the best place it shows up in my code, and what it does there. Mark your top 3 with ⭐ for the slides.

## CSC110 concepts in my code
| Concept | Where (File:line → method) | How it's used here |
|---|---|---|
| Classes & objects | `Order.java:5` → `class Order` | One `Order` object is one customer's order (a study session) with its own lines, status and timer. |
| Constructors + `this` | `MenuItem.java:9` → `MenuItem(...)` | Copies the name, price and caffeine-free flag into the fields, and starts every new drink as available. |
| Encapsulation (`private` + getters/setters) | `MenuItem.java:5` → `basePrice`, changed by `Cafe.java:54` → `setItemPrice()` | The price is `private`; only `Cafe` changes it through `setBasePrice()`, and only after checking it is at least 1. |
| Objects holding other objects | `Order.java:13` → `ArrayList<OrderLine> lines` | An `Order` holds its `OrderLine`s, and `Cafe` (`Cafe.java:8–11`) holds the lists of drinks, sizes, add-ons and orders. |
| `toString` | `Order.java:187` → `toString()` | Builds the queue text like "☕ Order #3 (preparing, 1:05 left): 12 ✦". |
| Methods with parameters & return values | `Cafe.java:177` → `addLine(order, drinkName, sizeName, addOnNames, quantity)` | Returns `""` for success or an error message, and splits its checks into helper methods. |
| `if / else` validation + boolean logic | `Cafe.java:119` → `checkNewName()` | Uses `\|\|` to reject blank names and names containing `\|` or `,` (they would break the save file). |
| `!` and status rules | `Order.java:111` → `tick()` | `if (!status.equals(PREPARING) \|\| paused)` stops the timer unless the order is brewing and not paused. |
| for-each loop + accumulator | `Order.java:69` → `getTotal()` | Adds up every line's price into `total`. |
| Finding a maximum | `Order.java:89` → `getFocusMinutes()` | Loops over the lines and keeps the longest brew time. |
| Counted `for` loop | `CafeFileStore.java:129` → `load()` | `for (int i = 0; i < loaded.size(); i++)` walks two lists side by side by index. |
| `while` loop | `CafeFileStore.java:95` → `load()` | Reads the save file line by line while there are lines left. |
| `ArrayList` add / get / remove / size / contains | `Order.java:37` → `removeLine()`, `:46` → `changeQuantity()`, `Cafe.java:213` → `checkAddOns()` | `remove(index)` and `get(index)` edit lines; `seen.contains()` blocks the same add-on twice. |
| Linear search | `Cafe.java:132` → `findMenuItem()` | Loops through the menu and returns the drink whose name matches (ignoring capitals), or `null`. |
| Filtering into a new list | `Cafe.java:277` → `getOrdersWithStatus()` | Builds a new list with only the orders that have a given status (used by the queue filter and stats). |
| Arrays (1D) | `CafeFileStore.java:97` → `load()` | `split("\\|")` turns one saved line into a `String[]` of fields. |
| `String` methods | `Cafe.java:134` → `findMenuItem()`, `Cafe.java:120` → `checkNewName()` | `equalsIgnoreCase`, `trim`, `contains`, `equals`. |
| Calculations (`*`, `/`, `%`) | `OrderLine.java:23` → `getLinePrice()`, `Order.java:191` → `toString()` | Price × quantity; seconds turned into minutes with `/ 60` and `% 60`. |
| Constants for statuses | `Order.java:6–9` | `BUILDING`, `SUBMITTED`, `PREPARING`, `READY` as `String` constants. |
| Testing with JUnit | `test/CafeTest.java:30` → `linePriceIsBasePlusSizePlusAddOnsTimesQuantity()` | `assertEquals` checks that (5 + 2 + 1) × 2 = 16 and the order total is 20. |

**Beyond CSC110 (Claude wrote these; I can describe what they do):** Swing windows, panels and tabs (`CafeWindow`, `OrderPanel`, `MenuPanel`, `QueuePanel`, `StatsPanel`, `ReceiptDialog`), lambdas as button listeners, a Swing `Timer` ticking once a second (`QueuePanel.java:61`), saving/loading text files with `PrintWriter` and `Scanner` (`CafeFileStore`), `try/catch` for bad files and bad number input, and `extends` (inheritance) for the Swing classes and the rounded buttons/theme.

## My top 3 ⭐ and why they matter (in my words)
1. ⭐ **Encapsulation** (`Cafe`'s private `ArrayList`s): the lists are private, so other classes have to go through `Cafe`'s methods, and nothing gets added without being checked first.
2. ⭐ **Finding a maximum** (`Order.getFocusMinutes()`): it's better to give the user only three fixed amounts of time for studying. If they added a bunch of drinks, the times added together could turn out to be 6 hours. If we only used the first drink, it could be a 25-minute one when the user wanted 90 minutes. Finding the longest time keeps things cleaner.
3. ⭐ **Constants for statuses** (`Order.BUILDING`, `SUBMITTED`, `PREPARING`, `READY`): in coding, it's almost always better not to hardcode values that are used in many places. Saving them once as constants saves time and prevents mistakes, like a typo, that could lead to incorrect orders.
