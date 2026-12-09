# Class Design (Data Design)
<!-- Written with /class-design on Dec 7. Keep this TRUE as the code changes: Claude reads it before every feature. -->

## Big picture
`Cafe` is the manager: it owns every `ArrayList` (drinks, sizes, add-ons, orders) and checks every rule.
Each `Order` holds a list of `OrderLine`s, and each line copies its price when it is added, so later menu changes never affect it.
The Swing UI only calls `Cafe` methods. If a method returns a non-empty `String`, the UI shows it as the error message (see D3).
`CafeFileStore` saves and loads the whole `Cafe` as `|` text files in `data/`.

## Class diagram
```mermaid
classDiagram
    Cafe "1" --> "*" MenuItem : menu
    Cafe "1" --> "*" Size : sizes
    Cafe "1" --> "*" AddOn : addOns
    Cafe "1" --> "*" Order : orders
    Order "1" --> "*" OrderLine : lines
    CafeFileStore ..> Cafe : saves / loads
    CafeWindow ..> Cafe : calls methods

    class MenuItem {
        -String name
        -int basePrice
        -boolean available
        -boolean caffeineFree
    }
    class Size {
        -String name
        -int minutes
        -int extraPrice
    }
    class AddOn {
        -String name
        -int price
    }
    class OrderLine {
        -String drinkName
        -String sizeName
        -ArrayList~String~ addOnNames
        -int quantity
        -int unitPrice
        -int minutes
        +getLinePrice() int
    }
    class Order {
        -int number
        -String status
        -ArrayList~OrderLine~ lines
        -int secondsLeft
        +getTotal() int
        +submit() String
        +tick()
        +togglePause() String
    }
    class Cafe {
        -ArrayList~MenuItem~ menu
        -ArrayList~Size~ sizes
        -ArrayList~AddOn~ addOns
        -ArrayList~Order~ orders
        -int nextOrderNumber
        +addLine(...) String
        +submitOrder(Order) String
        +findOrder(int) Order
    }
    class CafeFileStore {
        +save(Cafe, String folder)
        +load(String folder) Cafe
    }
```

## Classes
Every price is a whole number of stars, stored as an `int` (see D3).

### `MenuItem`: model
**Responsibility:** One drink on the menu. Drinks are never deleted or renamed; the name is its id.

| Fields (all private) | Type | Meaning |
|---|---|---|
| name | String | e.g. "Matcha Latte" (never changes) |
| basePrice | int | price in stars before size and add-ons |
| available | boolean | false = can't be ordered right now |
| caffeineFree | boolean | true = Extra Shot not allowed |

| Method | Purpose |
|---|---|
| `MenuItem(String name, int basePrice, boolean caffeineFree)` | starts available |
| getters, `setBasePrice(int)`, `setAvailable(boolean)` | `Cafe` checks values before calling |
| `toString()` | "Matcha Latte (5 ✦)" or "… (unavailable)" for lists |

**CSC110 concepts shown:** private fields, constructor, getters/setters, `boolean`, `toString`.

### `Size`: model
**Responsibility:** One drink size. It sets the focus time and the extra price.

| Fields (all private) | Type | Meaning |
|---|---|---|
| name | String | "Small", "Medium", "Large" |
| minutes | int | focus time: 25 / 50 / 90 (never changes) |
| extraPrice | int | stars added: 0 / 2 / 4 (editable) |

| Method | Purpose |
|---|---|
| `Size(String name, int minutes, int extraPrice)` | |
| getters, `setExtraPrice(int)` | |

**CSC110 concepts shown:** class as a small data holder, constructor, getters/setters.

### `AddOn`: model
**Responsibility:** One paid add-on, such as Oat Milk. Add-ons don't change the timer.

| Fields (all private) | Type | Meaning |
|---|---|---|
| name | String | e.g. "Extra Shot" |
| price | int | stars added per drink |

| Method | Purpose |
|---|---|
| `AddOn(String name, int price)` | |
| getters, `setPrice(int)` | |

**CSC110 concepts shown:** constructor, getters/setters.

### `OrderLine`: model
**Responsibility:** One drink choice inside an order. Its price and minutes are copied when the line is created and never change.

| Fields (all private) | Type | Meaning |
|---|---|---|
| drinkName | String | links to a `MenuItem` by name |
| sizeName | String | links to a `Size` by name |
| addOnNames | ArrayList\<String\> | chosen add-ons (may be empty) |
| quantity | int | how many (≥ 1) |
| unitPrice | int | frozen: base + size extra + add-ons |
| minutes | int | frozen: the size's focus minutes |

| Method | Purpose |
|---|---|
| `OrderLine(drinkName, sizeName, addOnNames, quantity, unitPrice, minutes)` | `Cafe` works out the price and minutes |
| `getLinePrice()` | `unitPrice * quantity` |
| getters, `setQuantity(int)` | `Order` checks the order isn't locked first |
| `toString()` | "2 × Medium Matcha Latte + Oat Milk: 16 ✦" (receipt line) |

**CSC110 concepts shown:** `ArrayList<String>`, calculation method, `toString`, objects linked by name.

### `Order`: model
**Responsibility:** One customer order (a study session): its lines, its status, and its timer.
It controls its own status changes so that nobody can skip a step.

| Fields (all private) | Type | Meaning |
|---|---|---|
| number | int | unique order number, e.g. 7 |
| status | String | one of the constants below |
| lines | ArrayList\<OrderLine\> | the drinks |
| secondsLeft | int | timer countdown while preparing |

Constants: `public static final String BUILDING = "building", SUBMITTED = "submitted", PREPARING = "preparing", READY = "ready";`

| Method | Purpose |
|---|---|
| `Order(int number)` | starts as BUILDING with no lines |
| `isLocked()` | true unless status is BUILDING |
| `addLine(OrderLine)`, `removeLine(int index)`, `changeQuantity(int index, int qty)`: String | edit before submit; error if locked or quantity ≤ 0 |
| `getTotal()` | sum of line prices (for-each loop) |
| `getFocusMinutes()` | longest `minutes` among the lines (one timer per order) |
| `submit()`: String | BUILDING → SUBMITTED; error if empty or already submitted |
| `startBrewing(int seconds)`: String | SUBMITTED → PREPARING, sets `secondsLeft` |
| `tick()` | while PREPARING and not paused: `secondsLeft--`; at 0 → READY |
| `togglePause()`: String, `isPaused()` | study break: only a PREPARING order can pause or resume (D8) |
| `checkReceipt()`: String | `""` if READY, otherwise a message (receipt only for complete orders) |
| `getReceiptText()` | header, one `OrderLine.toString()` per line (for-each), total, focus minutes |
| `restoreStatus(String status)` | used only when loading; PREPARING comes back as SUBMITTED |
| getters, `toString()` | toString shows time left while preparing: "Order #3 (preparing, 1:05 left): 12 ✦" |

**CSC110 concepts shown:** `String` constants, `if/else` state rules, `ArrayList` of objects, for-each loop for total and max.

### `Cafe`: manager
**Responsibility:** Owns all the lists and enforces every menu and order rule. This is the only class the UI talks to.

| Fields (all private) | Type | Meaning |
|---|---|---|
| menu | ArrayList\<MenuItem\> | all drinks, including unavailable ones |
| sizes | ArrayList\<Size\> | Small, Medium, Large |
| addOns | ArrayList\<AddOn\> | all add-ons |
| orders | ArrayList\<Order\> | every order ever made |
| nextOrderNumber | int | starts at 1 |

Constant: `public static final String EXTRA_SHOT = "Extra Shot";`

| Method | Purpose |
|---|---|
| `Cafe()` | empty lists |
| `setUpStarterMenu()` | the 4 drinks, 3 sizes and 4 add-ons from the plan (used when there's no save file) |
| `addMenuItem(name, basePrice, caffeineFree)`: String | rejects a blank or duplicate name, a name containing `\|` or `,`, or a price < 1 |
| `setItemPrice(name, price)`, `setItemAvailable(name, boolean)`: String | edit a drink |
| `addSize(name, minutes, extra)` | used by the starter menu and the loader |
| `setSizeExtra(sizeName, extra)`: String | rejects < 0 |
| `addAddOn(name, price)`, `setAddOnPrice(name, price)`: String | same name/price checks |
| `findMenuItem(name)`, `findSize(name)`, `findAddOn(name)` | loop, returns the object or `null` |
| `startNewOrder()`: Order | new BUILDING order with `nextOrderNumber++` |
| `addLine(Order, drinkName, sizeName, ArrayList<String> addOnNames, int qty)`: String | checks every rule, works out the price, builds the `OrderLine` |
| `submitOrder(Order)`: String | checks every drink is still available, then `order.submit()` |
| `startBrewing(Order, boolean demoMode)`: String | seconds = focus minutes × 60 (or × 1 in demo mode) |
| `tickAll()` | calls `tick()` on every PREPARING order (the UI timer calls this once a second) |
| `togglePause(Order)`: String | double-click in the Queue; the rule is in `Order.togglePause` |
| `findOrder(int number)`: Order | `null` if none |
| `getOrdersWithStatus(String status)`: ArrayList\<Order\> | queue filter |
| `getFinishedCount()`, `getFinishedStars()` | study stats: READY orders only, each counted once |
| `addLoadedOrder(Order)` | used by the loader; keeps `nextOrderNumber` above the highest number |
| getters for the lists | for the UI to show |

**CSC110 concepts shown:** `ArrayList`s of objects, linear search, validation with `if/else`, accumulator loops, methods returning `String` messages.

### `CafeFileStore`: file store
**Responsibility:** Saves the `Cafe` to text files and rebuilds it from them. No rules here; it only reads and writes.

| Method | Purpose |
|---|---|
| `save(Cafe cafe, String folder)`: String | writes `menu.txt` and `orders.txt`; `""` or an error message // BEYOND CSC110: file writing, try/catch |
| `load(String folder)`: Cafe | reads the files; if `menu.txt` is missing, returns a `Cafe` with the starter menu. Lines are added before `restoreStatus` (a submitted order is locked) // BEYOND CSC110: file reading, try/catch |

**CSC110 concepts shown:** `String.split`, `Integer.parseInt`, loops over lines. Beyond CSC110: file I/O, try/catch.

### UI classes (Swing, all `// BEYOND CSC110:`)
| Class | Responsibility |
|---|---|
| `Main` | loads the `Cafe` from `data/` with `CafeFileStore` and opens `CafeWindow` (D9) |
| `CafeWindow` (`extends JFrame`) | the window with tabs; saves to `data/` when closing (a warning pops up if saving fails) |
| `MenuPanel` | edit drinks, prices, availability, sizes, add-ons |
| `OrderPanel` | build the current order: pick drink, size, add-ons, qty; edit/remove lines; submit. The order is created on the first Add line; an unsubmitted (building) order is picked up again after reopening |
| `QueuePanel` | order list, filter by status, find by number, Start brewing, demo-mode checkbox, `javax.swing.Timer` calling `cafe.tickAll()` |
| `ReceiptDialog` | pop-up opened by the Queue tab's View receipt button; shows `order.getReceiptText()` |
| `StatsPanel` | finished sessions and total stars |
| `CafeTheme` | the café colors and fonts (D6); `install()` once in `Main`, plus `makeTitle` and `styleMessage` helpers |
| `RoundedButton` (`extends JButton`) | a button drawn with rounded corners in the café colors (D6); used for every button |

## Where the rules live
| Rule | Class.method |
|---|---|
| Receipt only for a READY order | `Order.checkReceipt` |
| Quantity must be ≥ 1 | `Cafe.addLine`, `Order.changeQuantity` |
| Can't order an unavailable drink | `Cafe.addLine` (and again in `Cafe.submitOrder`) |
| No Extra Shot on a caffeine-free drink | `Cafe.addLine` |
| No add-on twice on one drink | `Cafe.addLine` |
| Line price = (base + size extra + add-ons) × qty | `Cafe.addLine` (unit price) + `OrderLine.getLinePrice` |
| Order total = sum of lines | `Order.getTotal` |
| Prices frozen once a line is added | `OrderLine` (no price setter) |
| Can't edit or resubmit a submitted order | `Order.isLocked`, `Order.submit` |
| Can't submit an empty order | `Order.submit` |
| building → submitted → preparing → ready, no skipping | `Order.submit`, `Order.startBrewing`, `Order.tick` |
| One timer per order = longest size | `Order.getFocusMinutes` |
| Demo mode: 1 min = 1 s | `Cafe.startBrewing` |
| Only a preparing order can pause; a paused timer doesn't count down | `Order.togglePause`, `Order.tick` |
| Preparing at close → submitted on reopen | `Order.restoreStatus` |
| Drinks never deleted, names unique | `Cafe.addMenuItem` (there is no remove method) |
| Prices: drinks ≥ 1, size extras and add-ons ≥ 0 | `Cafe.addMenuItem`, `setItemPrice`, `setSizeExtra`, `addAddOn`, `setAddOnPrice` |
| Stats count only READY orders, each once | `Cafe.getFinishedCount`, `Cafe.getFinishedStars` |

## Save file format
Two files in `data/`. Fields are separated by `|`, and each line starts with its record type.
Add-on names in a line are separated by `,`, and `none` means no add-ons. Names can't contain `|` or `,` (checked in `Cafe`).

`data/menu.txt`: `DRINK|name|basePrice|available|caffeineFree`, `SIZE|name|minutes|extraPrice`, `ADDON|name|price`
```
DRINK|Matcha Latte|5|true|false
DRINK|Peppermint Hot Cocoa|4|true|true
SIZE|Medium|50|2
ADDON|Oat Milk|1
```

`data/orders.txt`: `ORDER|number|status`, then `LINE|orderNumber|drink|size|addOns|qty|unitPrice|minutes`
```
ORDER|1|ready
LINE|1|Matcha Latte|Medium|Oat Milk|2|8|50
ORDER|2|submitted
LINE|2|Gingerbread Chai Latte|Small|Cinnamon Dust,Whipped Cream|1|7|25
```
A sample copy of both files ships in `data/` so the instructor can test right away.

## Tests planned (model rules only)
`CafeTest`: line price math, each rejection (qty 0, unavailable, Extra Shot on cocoa, duplicate add-on), price frozen after a menu change.
`OrderTest`: empty submit rejected, locked after submit, status steps + `tick` to ready, longest-size timer, `restoreStatus`.
`CafeFileStoreTest`: save then load gives the same menu, orders, prices and statuses.
